package com.codex.bobbob.mixins;

import com.codex.bobbob.Dancer;
import com.codex.bobbob.Motion;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
abstract class StateMixin implements Dancer {
    @Unique private Motion mobbob$motion;
    @Unique private float mobbob$intensity;
    @Unique private boolean mobbob$canPoint;

    @Override public void mobbob$set(Motion motion, float amount, boolean free) {
        mobbob$motion = motion;
        mobbob$intensity = amount;
        mobbob$canPoint = free;
    }

    @Override public Motion mobbob$frame() { return mobbob$motion; }
    @Override public float mobbob$amount() { return mobbob$intensity; }
    @Override public boolean mobbob$free() { return mobbob$canPoint; }
}
