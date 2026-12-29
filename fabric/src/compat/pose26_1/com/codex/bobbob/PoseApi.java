package com.codex.bobbob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;

final class PoseApi {
    static boolean swinging(LivingEntity entity) {
        return entity.swinging;
    }

    static boolean attacking(HumanoidRenderState state) {
        return state.attackTime > 0;
    }

    static void rotate(PoseStack poses, Axis axis, float angle) {
        poses.mulPose(axis.rotation(angle));
    }
}
