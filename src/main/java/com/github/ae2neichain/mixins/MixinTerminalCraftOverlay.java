package com.github.ae2neichain.mixins;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.github.ae2neichain.client.ClientState;
import com.github.ae2neichain.client.MeInventory;

@Pseudo
@Mixin(targets = "com.asdflj.ae2thing.nei.terminal.TerminalCraftOverlay", remap = false)
public class MixinTerminalCraftOverlay {

    // AE2Thing 使用同一判定包装 NEI handler 和追加 ME 库存，避免重复接管。
    @Inject(method = "isSupportedTerminal", at = @At("HEAD"), cancellable = true, require = 0)
    private static void ae2neichain$useServerChain(GuiContainer gui, CallbackInfoReturnable<Boolean> cir) {
        if (ClientState.serverSupported && MeInventory.isCraftingTerminal(gui)) cir.setReturnValue(false);
    }
}
