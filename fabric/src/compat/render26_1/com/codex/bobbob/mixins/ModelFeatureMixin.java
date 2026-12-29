package com.codex.bobbob.mixins;

import com.codex.bobbob.Choreography;
import com.codex.bobbob.ModelDraw;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.client.renderer.SubmitNodeStorage.ModelSubmit;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelFeatureRenderer.class)
abstract class ModelFeatureMixin {
    // A single pose can be drawn again for outlines and crumbling. Apply it only once.
    @Inject(method = "renderModel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void mobbob$pose(CallbackInfo ci, @Local(argsOnly = true) ModelSubmit<?> submit,
                             @Share("lift") LocalFloatRef lift) {
        lift.set(Choreography.apply(submit.model(), submit.state()));
    }

    @WrapOperation(method = "renderModel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void mobbob$render(Model<?> model, PoseStack poses, VertexConsumer vertices, int light, int overlay,
                               int tint, Operation<Void> draw, @Local(argsOnly = true) ModelSubmit<?> submit,
                               @Share("lift") LocalFloatRef lift) {
        float point = lift.get();
        ModelDraw.render(model, submit.state(), point, poses, vertices, light, overlay, tint, draw);
    }
}
