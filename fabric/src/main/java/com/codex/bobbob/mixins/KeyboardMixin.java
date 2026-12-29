package com.codex.bobbob.mixins;

import com.codex.bobbob.SettingsScreen;
import com.codex.bobbob.GuiAccess;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void mobbob$settings(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (!SettingsScreen.isPress(action, event) || event.key() != InputConstants.KEY_K
                || (event.modifiers() & (InputConstants.MOD_CONTROL | InputConstants.MOD_ALT
                | InputConstants.MOD_SHIFT | InputConstants.MOD_SUPER)) != 0) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && window == client.getWindow().handle() && GuiAccess.open(client)) {
            ci.cancel();
        }
    }
}
