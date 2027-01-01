package com.github.ae2neichain.server;

import static org.junit.Assert.assertThrows;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.Test;

public class TerminalChainCrafterTest {

    @Test
    public void rejectsMalformedRecipes() {
        final NBTTagCompound tag = new NBTTagCompound();
        assertThrows(TerminalChainCrafter.CraftException.class, () -> TerminalChainCrafter.parseRecipe(null));
        assertThrows(TerminalChainCrafter.CraftException.class, () -> TerminalChainCrafter.parseRecipe(tag));
        tag.setString("#0", "invalid");
        assertThrows(TerminalChainCrafter.CraftException.class, () -> TerminalChainCrafter.parseRecipe(tag));
        final NBTTagList list = new NBTTagList();
        list.appendTag(new NBTTagCompound());
        tag.setTag("#0", list);
        assertThrows(TerminalChainCrafter.CraftException.class, () -> TerminalChainCrafter.parseRecipe(tag));
    }

    @Test
    public void rejectsOversizedSlotBeforeLoadingItems() {
        final NBTTagCompound tag = new NBTTagCompound();
        final NBTTagList list = new NBTTagList();
        for (int i = 0; i < 65; i++) {
            final NBTTagCompound item = new NBTTagCompound();
            item.setShort("id", (short) 1);
            list.appendTag(item);
        }
        tag.setTag("#8", list);
        assertThrows(TerminalChainCrafter.CraftException.class, () -> TerminalChainCrafter.parseRecipe(tag));
    }
}
