package com.codex.bobbob;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;

public final class ModelDraw {
    public static void render(Model<?> model, Object state, float point, PoseStack poses, VertexConsumer vertices,
                              int light, int overlay, int tint, Operation<Void> draw) {
        if (point <= 0 || !(model instanceof HumanoidModel<?> human) || !human.rightArm.visible
                || human.rightArm.skipDraw || !model.root().visible) {
            draw.call(model, poses, vertices, light, overlay, tint);
            return;
        }
        // Suppress just this arm for this draw. Never leave the shared model hidden.
        human.rightArm.visible = false;
        try {
            draw.call(model, poses, vertices, light, overlay, tint);
        } finally {
            human.rightArm.visible = true;
        }
        PointingArm.draw(human, ((Dancer)state).mobbob$frame(), point, poses, vertices, light, overlay, tint);
    }
}
