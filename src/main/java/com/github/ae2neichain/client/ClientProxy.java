package com.github.ae2neichain.client;

import java.util.concurrent.CompletableFuture;

import net.minecraftforge.common.MinecraftForge;

import com.github.ae2neichain.CommonProxy;
import com.github.ae2neichain.ModConfig;
import com.github.ae2neichain.NeiCompat;
import com.github.ae2neichain.debug.DebugLog;
import com.github.ae2neichain.debug.TestScenario;
import com.github.ae2neichain.network.PacketChainCraftResult;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        ClientState.mainThread = Thread.currentThread();
    }

    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new OverlayHandlerInstaller());
        MinecraftForge.EVENT_BUS.register(NeeOrderTest.INSTANCE);
        FMLCommonHandler.instance().bus().register(NeeOrderTest.INSTANCE);
        FMLCommonHandler.instance().bus().register(this);
        FMLCommonHandler.instance().bus().register(ChainTestRunner.INSTANCE);
        FMLCommonHandler.instance().bus().register(AutoTest.INSTANCE);
        FMLCommonHandler.instance().bus().register(ChainSession.INSTANCE);
        FMLCommonHandler.instance().bus().register(MeInventory.INSTANCE);
        NeiCompat.checkInventoryHook();
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ClientState.serverSupported = false;
        ClientState.RESULTS.values().forEach(f -> f.cancel(false));
        ClientState.RESULTS.clear();
        ChainSession.INSTANCE.reset();
    }

    @Override
    public void onServerHello() {
        ClientState.serverSupported = true;
        DebugLog.log("服务端已安装 ae2neichain，启用 ME 合成终端合成链");
    }

    @Override
    public void onCraftResult(PacketChainCraftResult msg) {
        ChainSession.INSTANCE.onReply(msg);
        final CompletableFuture<PacketChainCraftResult> future = ClientState.RESULTS.get(msg.requestId);
        if (future != null) future.complete(msg);
    }

    @Override
    public void onRunChainTest(String scenario) {
        if (!ModConfig.debug) return;
        ChainTestRunner.INSTANCE.arm(TestScenario.valueOf(scenario));
    }
}
