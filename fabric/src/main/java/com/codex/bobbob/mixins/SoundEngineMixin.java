package com.codex.bobbob.mixins;

import com.codex.bobbob.HamburgerSound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Map;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Inject(method = "play", at = @At("RETURN"))
    private void mobbob$attach(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> ci) {
        if (sound instanceof HamburgerSound track) track.attach(instanceToChannel.get(track));
    }
}
