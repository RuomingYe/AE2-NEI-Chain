package com.github.ae2neichain.server;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.oredict.OreDictionary;

import com.github.ae2neichain.ModConfig;
import com.github.ae2neichain.debug.DebugLog;
import com.github.ae2neichain.network.ChainNetwork;
import com.github.ae2neichain.network.PacketChainCraft;
import com.github.ae2neichain.network.PacketChainCraftResult;

import appeng.api.config.Actionable;
import appeng.api.config.SecurityPermissions;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.networking.security.ISecurityGrid;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.container.ContainerNull;
import appeng.container.slot.SlotCraftingTerm;
import appeng.container.slot.SlotPatternTerm;
import appeng.helpers.IContainerCraftingPacket;
import appeng.util.Platform;
import appeng.util.item.AEItemStack;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * 服务端：在玩家打开的 AE2 合成终端（含 WCT）中执行合成链的一步。
 * <p>
 * 网络线程只入队；ServerTick START 阶段在主线程合成，END 阶段（AE2 已在世界 tick 中把库存变化同步给客户端之后）再发回执，
 * 客户端仍可能稍后才收到库存变化。
 */
public final class TerminalChainCrafter {

    public static final TerminalChainCrafter INSTANCE = new TerminalChainCrafter();

    /** 最近的合成记录，供调试 report 命令使用。 */
    public static final Deque<String> RECENT = new ArrayDeque<>();

    private static final int MAX_REQUESTS_PER_TICK = 8;
    private static Method craftItemMethod;

    private final ConcurrentLinkedQueue<Job> queue = new ConcurrentLinkedQueue<>();
    private final List<Job> replies = new ArrayList<>();

    private TerminalChainCrafter() {}

    private static final class Job {

        final EntityPlayerMP player;
        final PacketChainCraft msg;
        int crafted;
        int toPlayer;
        int dropped;
        String error = "";

        Job(EntityPlayerMP player, PacketChainCraft msg) {
            this.player = player;
            this.msg = msg;
        }
    }

    public void enqueue(EntityPlayerMP player, PacketChainCraft msg) {
        if (player != null && msg != null) queue.add(new Job(player, msg));
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            for (int i = 0; i < MAX_REQUESTS_PER_TICK; i++) {
                final Job job = queue.poll();
                if (job == null) break;
                if (!connected(job.player)) continue;
                final long start = System.nanoTime();
                try {
                    process(job);
                } catch (CraftException e) {
                    job.error = e.getMessage();
                } catch (Throwable t) {
                    job.error = "internal: " + t;
                    DebugLog.error("合成链请求处理异常", t);
                }
                final String line = String.format(
                        "craft req=%d player=%s times=%d crafted=%d toPlayer=%d error=%s cost=%.1fms",
                        job.msg.requestId,
                        job.player.getCommandSenderName(),
                        job.msg.times,
                        job.crafted,
                        job.toPlayer,
                        job.error.isEmpty() ? "-" : job.error,
                        (System.nanoTime() - start) / 1e6);
                if (ModConfig.debug || !job.error.isEmpty()) DebugLog.log(line);
                synchronized (RECENT) {
                    RECENT.addLast(line);
                    while (RECENT.size() > 50) RECENT.removeFirst();
                }
                replies.add(job);
            }
        } else {
            try {
                for (Job job : replies) {
                    try {
                        if (connected(job.player)) {
                            ChainNetwork.sendTo(new PacketChainCraftResult(job.msg.requestId, job.crafted,
                                    job.error, job.toPlayer, job.dropped), job.player);
                        }
                    } catch (RuntimeException e) {
                        DebugLog.error("合成回执发送失败", e);
                    }
                }
            } finally {
                replies.clear();
            }
        }
    }

    private static boolean connected(EntityPlayerMP player) {
        return player.isEntityAlive() && player.playerNetServerHandler != null
                && player.playerNetServerHandler.netManager.isChannelOpen();
    }

    static final class CraftException extends Exception {

        CraftException(String message) {
            super(message);
        }
    }

    private void process(Job job) throws Exception {
        final EntityPlayerMP player = job.player;
        final PacketChainCraft msg = job.msg;
        if (msg.times <= 0) throw new CraftException("invalid count");
        final Container con = player.openContainer;
        if (!(con instanceof IContainerCraftingPacket)) throw new CraftException("not a crafting terminal");
        final IContainerCraftingPacket cct = (IContainerCraftingPacket) con;
        if (!cct.useRealItems()) throw new CraftException("terminal does not use real items");

        final SlotCraftingTerm output = findOutputSlot(con);
        if (output == null) throw new CraftException("no crafting output slot");

        final IGridNode node = cct.getNetworkNode();
        final IGrid grid = node == null ? null : node.getGrid();
        if (grid == null) throw new CraftException("no grid");

        final IStorageGrid storageGrid = grid.getCache(IStorageGrid.class);
        final IEnergyGrid energy = grid.getCache(IEnergyGrid.class);
        final ISecurityGrid security = grid.getCache(ISecurityGrid.class);
        if (storageGrid == null || energy == null) throw new CraftException("grid not ready");
        if (security != null && (!security.hasPermission(player, SecurityPermissions.EXTRACT)
                || !security.hasPermission(player, SecurityPermissions.INJECT))) {
            throw new CraftException("no permission");
        }

        final IMEMonitor<IAEItemStack> storage = storageGrid.getItemInventory();
        final BaseActionSource src = cct.getActionSource();
        final IInventory matrix = cct.getInventoryByName("crafting");
        if (matrix == null || matrix.getSizeInventory() < 9) throw new CraftException("no crafting matrix");

        final int times = Math.min(msg.times, ModConfig.maxCraftsPerRequest);
        final ItemStack[][] perms = parseRecipe(msg.recipe);

        // 先在临时合成格验证配方，失败时保留玩家原来的布局。
        final InventoryCrafting testInv = new InventoryCrafting(new ContainerNull(), 3, 3);
        for (int x = 0; x < 9; x++) {
            if (perms[x] != null) testInv.setInventorySlotContents(x, perms[x][0]);
        }
        final IRecipe recipe = Platform.findMatchingRecipe(testInv, player.worldObj);
        if (recipe == null) throw new CraftException("no matching recipe");
        final ItemStack expected = recipe.getCraftingResult(testInv);
        if (expected == null) throw new CraftException("recipe has no result");

        try {
            returnMatrix(player, matrix, storage, energy, src);
            con.onCraftMatrixChanged(matrix);
            final Grid3x3 filler = new Grid3x3(player, matrix, storage, energy, src, recipe, expected, testInv, perms);
            // 产物等借来的工具归位后再发放，否则会占掉工具腾出的槽位
            final List<ItemStack> outputs = new ArrayList<>();
            try {
                if (!filler.fillEmpty()) throw new CraftException("missing ingredients");
                con.onCraftMatrixChanged(matrix);

                final ItemStack result = output.getStack();
                if (result == null || !Platform.isSameItemPrecise(result, expected)) {
                    throw new CraftException("result mismatch");
                }

                // 4. 复用 AE2 终端自身的合成逻辑（会自动从 ME 补料、处理容器物品）。
                // 与 AE2 Shift 合成一样外层循环：craftItem 每次补料后可能提前返回。
                final int perCraft = Math.max(1, result.stackSize);
                int craftedTimes = 0;
                while (craftedTimes < times) {
                    ItemStack current = output.getStack();
                    if (current == null || !Platform.isSameItemPrecise(current, expected)) {
                        // 工具中途用坏等原因导致空格：补上备用的再继续
                        if (!filler.fillEmpty()) break;
                        con.onCraftMatrixChanged(matrix);
                        current = output.getStack();
                        if (current == null || !Platform.isSameItemPrecise(current, expected)) break;
                    }
                    final ItemStack request = result.copy();
                    request.stackSize = perCraft * (times - craftedTimes);
                    final ItemStack crafted = (ItemStack) craftItem()
                            .invoke(output, player, request, storage, filler.all);
                    if (crafted == null || crafted.stackSize <= 0) break;
                    craftedTimes += Math.max(1, crafted.stackSize / perCraft);
                    job.crafted = craftedTimes;
                    outputs.add(crafted);
                }
                if (msg.times > times) job.error = "request capped at " + times;
                else if (craftedTimes < times) job.error = "missing ingredients";
            } finally {
                // 5. 无论成败：清空合成格（工具还回背包，其余存回 ME），再发放产物
                filler.clear();
                for (ItemStack crafted : outputs) {
                    if (msg.toPlayer) job.toPlayer += giveToPlayer(player, crafted);
                    if (crafted.stackSize > 0) storeOrGive(player, crafted, storage, energy, src, job);
                }
                con.onCraftMatrixChanged(matrix);
            }
        } finally {
            con.detectAndSendChanges();
        }
    }

    /** 尽量放进玩家背包，返回放入数量；stack.stackSize 变为剩余数量。 */
    private static int giveToPlayer(EntityPlayerMP player, ItemStack stack) {
        final int before = stack.stackSize;
        addToInventory(player, stack);
        return before - Math.max(0, stack.stackSize);
    }

    /** 放进背包，放不下的留在 stack 里。原版在创造模式下会把放不下的部分直接销毁，这里避开。 */
    private static void addToInventory(EntityPlayerMP player, ItemStack stack) {
        final boolean creative = player.capabilities.isCreativeMode;
        player.capabilities.isCreativeMode = false;
        try {
            player.inventory.addItemStackToInventory(stack);
        } finally {
            player.capabilities.isCreativeMode = creative;
        }
    }

    private static SlotCraftingTerm findOutputSlot(Container con) {
        for (Object o : con.inventorySlots) {
            if (o instanceof SlotCraftingTerm && !(o instanceof SlotPatternTerm)) return (SlotCraftingTerm) o;
        }
        return null;
    }

    private static Method craftItem() throws NoSuchMethodException {
        if (craftItemMethod == null) {
            Method m = SlotCraftingTerm.class.getDeclaredMethod(
                    "craftItem",
                    net.minecraft.entity.player.EntityPlayer.class,
                    ItemStack.class,
                    IMEMonitor.class,
                    IItemList.class);
            m.setAccessible(true);
            craftItemMethod = m;
        }
        return craftItemMethod;
    }

    static ItemStack[][] parseRecipe(NBTTagCompound tag) throws CraftException {
        if (tag == null) throw new CraftException("invalid recipe");
        final ItemStack[][] perms = new ItemStack[9][];
        boolean any = false;
        for (int x = 0; x < 9; x++) {
            final String key = "#" + x;
            if (!tag.hasKey(key)) continue;
            if (!tag.hasKey(key, 9)) throw new CraftException("invalid recipe");
            final NBTTagList list = tag.getTagList(key, 10);
            final int count = list.tagCount();
            if (count == 0 || count > 64) throw new CraftException("invalid recipe");
            perms[x] = new ItemStack[count];
            for (int i = 0; i < count; i++) {
                final NBTTagCompound data = list.getCompoundTagAt(i);
                if (!data.hasKey("id", 99)) throw new CraftException("invalid recipe");
                final ItemStack stack = ItemStack.loadItemStackFromNBT(data);
                if (stack == null) throw new CraftException("invalid recipe");
                stack.stackSize = 1;
                perms[x][i] = stack;
            }
            any = true;
        }
        if (!any) throw new CraftException("invalid recipe");
        return perms;
    }

    private static ItemStack extractExact(ItemStack[] candidates, IMEMonitor<IAEItemStack> storage,
            IEnergyGrid energy, BaseActionSource src) {
        for (ItemStack candidate : candidates) {
            final IAEItemStack req = AEItemStack.create(candidate);
            if (req == null) continue;
            req.setStackSize(1);
            final IAEItemStack out = Platform.poweredExtraction(energy, storage, req, src);
            if (out != null) return out.getItemStack();
        }
        return null;
    }

    /** 一次请求内的合成格填料器，记住哪些格子里是从背包借来的工具。 */
    private static final class Grid3x3 {

        private final EntityPlayerMP player;
        private final IInventory matrix;
        private final IMEMonitor<IAEItemStack> storage;
        private final IEnergyGrid energy;
        private final BaseActionSource src;
        private final IRecipe recipe;
        private final ItemStack expected;
        private final InventoryCrafting testInv;
        private final ItemStack[][] perms;
        final IItemList<IAEItemStack> all;
        /** 合成格里工具原来所在的背包槽位，-1 表示该格不是背包工具。 */
        private final int[] home = { -1, -1, -1, -1, -1, -1, -1, -1, -1 };

        Grid3x3(EntityPlayerMP player, IInventory matrix, IMEMonitor<IAEItemStack> storage, IEnergyGrid energy,
                BaseActionSource src, IRecipe recipe, ItemStack expected, InventoryCrafting testInv,
                ItemStack[][] perms) {
            this.player = player;
            this.matrix = matrix;
            this.storage = storage;
            this.energy = energy;
            this.src = src;
            this.recipe = recipe;
            this.expected = expected;
            this.testInv = testInv;
            this.perms = perms;
            this.all = storage.getStorageList();
        }

        /** 填满配方需要但目前为空的格子；有任何一格取不到材料则返回 false。 */
        boolean fillEmpty() {
            for (int x = 0; x < 9; x++) {
                if (perms[x] == null || matrix.getStackInSlot(x) != null) continue;
                ItemStack got = Platform.extractItemsByRecipe(
                        energy,
                        src,
                        storage,
                        player.worldObj,
                        recipe,
                        expected,
                        testInv,
                        perms[x][0],
                        x,
                        all,
                        Actionable.MODULATE,
                        null);
                if (got == null) got = extractExact(perms[x], storage, energy, src);
                home[x] = -1;
                if (got == null) got = extractFromPlayer(x);
                if (got == null) return false;
                matrix.setInventorySlotContents(x, got);
            }
            return true;
        }

        private ItemStack extractFromPlayer(int x) {
            final ItemStack[] inv = player.inventory.mainInventory;
            for (ItemStack candidate : perms[x]) {
                for (int i = 0; i < inv.length; i++) {
                    final ItemStack s = inv[i];
                    if (s == null || !OreDictionary.itemMatches(candidate, s, false)) continue;
                    // 工具的材质、耐久记在 NBT 里，只要配方认它就行；其它物品仍要求 NBT 一致
                    final boolean tool = s.getItem().hasContainerItem(s);
                    if (!ItemStack.areItemStackTagsEqual(candidate, s) && !(tool && recipeAccepts(x, s))) continue;
                    if (tool) home[x] = i;
                    return player.inventory.decrStackSize(i, 1);
                }
            }
            return null;
        }

        private boolean recipeAccepts(int x, ItemStack stack) {
            final ItemStack template = testInv.getStackInSlot(x);
            final ItemStack probe = stack.copy();
            probe.stackSize = 1;
            testInv.setInventorySlotContents(x, probe);
            try {
                if (!recipe.matches(testInv, player.worldObj)) return false;
                final ItemStack result = recipe.getCraftingResult(testInv);
                return result != null && Platform.isSameItemPrecise(result, expected);
            } finally {
                testInv.setInventorySlotContents(x, template);
            }
        }

        /** 清空合成格：背包工具放回原槽位（被占则放别处），其余存回 ME。 */
        void clear() {
            // 先归还工具，免得其它残留（ME 满时会落进背包）占掉原槽位
            for (int x = 0; x < home.length; x++) {
                final ItemStack s = matrix.getStackInSlot(x);
                if (s == null || home[x] < 0) continue;
                matrix.setInventorySlotContents(x, null);
                if (player.inventory.mainInventory[home[x]] == null) {
                    player.inventory.setInventorySlotContents(home[x], s);
                } else {
                    addToInventory(player, s);
                    if (s.stackSize > 0) storeOrGive(player, s, storage, energy, src, null);
                }
                home[x] = -1;
            }
            returnMatrix(player, matrix, storage, energy, src);
        }
    }

    private static void returnMatrix(EntityPlayerMP player, IInventory matrix, IMEMonitor<IAEItemStack> storage,
            IEnergyGrid energy, BaseActionSource src) {
        for (int x = 0; x < matrix.getSizeInventory(); x++) {
            final ItemStack s = matrix.getStackInSlot(x);
            if (s != null) {
                matrix.setInventorySlotContents(x, null);
                storeOrGive(player, s, storage, energy, src, null);
            }
        }
    }

    /** 优先存回 ME，存不下放背包，再不行掉落在玩家脚下。 */
    private static void storeOrGive(EntityPlayerMP player, ItemStack stack, IMEMonitor<IAEItemStack> storage,
            IEnergyGrid energy, BaseActionSource src, Job product) {
        ItemStack left = stack;
        final IAEItemStack ae = AEItemStack.create(stack);
        if (ae != null) {
            final IAEItemStack notInserted = Platform.poweredInsert(energy, storage, ae, src);
            left = notInserted == null ? null : notInserted.getItemStack();
        }
        if (left == null || left.stackSize <= 0) return;
        final int given = giveToPlayer(player, left);
        if (product != null) product.toPlayer += given;
        if (left.stackSize > 0) {
            if (product != null) product.dropped += left.stackSize;
            player.dropPlayerItemWithRandomChoice(left, false);
        }
    }
}
