package com.codex.bobbob.mixins;

import com.codex.bobbob.MobboB;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void mobbob$frame(boolean render, CallbackInfo ci) { MobboB.frame((Minecraft)(Object)this); }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mobbob$tick(CallbackInfo ci) { MobboB.tick((Minecraft)(Object)this); }

    @Inject(method = "close", at = @At("HEAD"))
    private void mobbob$close(CallbackInfo ci) { MobboB.stop((Minecraft)(Object)this); }
}
