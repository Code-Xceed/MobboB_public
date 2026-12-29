package com.codex.bobbob.mixins;

import com.codex.bobbob.Choreography;
import com.codex.bobbob.ModelDraw;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelFeatureRenderer.class)
abstract class ModelFeatureMixin {
    @WrapOperation(method = "prepareModel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void mobbob$render(Model<?> model, PoseStack poses, VertexConsumer vertices, int light, int overlay,
                               int tint, Operation<Void> draw, @Local(argsOnly = true) ModelFeatureRenderer.Submit<?> submit) {
        float point = Choreography.apply(model, submit.state());
        ModelDraw.render(model, submit.state(), point, poses, vertices, light, overlay, tint, draw);
    }
}
