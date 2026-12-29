package com.codex.bobbob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.*;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** A shared render transform for each dancer, followed by local offsets after vanilla setupAnim. */
public final class Choreography {
    private static final Map<Model<?>, Parts> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Parts {
        final ModelPart head, body, folded, right, left, rightWing, leftWing;
        final boolean equine, humanoid;
        Parts(Model<?> model) {
            var find = model.root().createPartLookup();
            ModelPart neck = find.apply("head_parts");
            equine = neck != null;
            head = equine ? neck : model instanceof HeadedModel h ? h.getHead() : find.apply("head");
            body = find.apply("body");
            folded = find.apply("arms");
            right = find.apply("right_arm");
            left = find.apply("left_arm");
            rightWing = find.apply("right_wing");
            leftWing = find.apply("left_wing");
            humanoid = model instanceof HumanoidModel<?>;
        }
    }

    private static float strength(LivingEntityRenderState s, Dancer d) {
        if (s.deathTime > 0 || s.isUpsideDown || s.isFullyFrozen) return 0;
        float a = d.mobbob$amount() * (s.isBaby ? .68f : 1f)
                * (1 - .38f * Math.clamp(s.walkAnimationSpeed, 0f, 1f));
        if (s instanceof SheepRenderState sheep) a *= 1 - sheep.headEatPositionScale;
        if (s instanceof EquineRenderState horse)
            a *= 1 - Math.max(horse.standAnimation, Math.max(horse.eatAnimation, horse.feedingAnimation));
        if (s instanceof VillagerRenderState v && v.isUnhappy) a *= .3f;
        if (s instanceof IronGolemRenderState golem && (golem.offerFlowerTick > 0 || golem.attackTicksRemaining > 0))
            a *= .25f;
        return a;
    }

    public static void bounce(LivingEntityRenderState state, PoseStack poses) {
        if (!(state instanceof Dancer d) || d.mobbob$frame() == null) return;
        float amount = strength(state, d);
        if (amount <= 0) return;
        // Reduce the effect on wide, low animals and during a slime's own landing animation.
        if (state.boundingBoxWidth > state.boundingBoxHeight) amount *= .7f;
        if (state instanceof SlimeRenderState slime)
            amount *= 1 - .85f * Math.min(1, Math.abs(slime.squish));
        float height = d.mobbob$frame().heightScale(amount);
        float width = (float)(1 / Math.sqrt(height));
        poses.scale(width, height, width);
    }

    public static float apply(Model<?> model, Object state) {
        if (!(state instanceof Dancer d) || d.mobbob$frame() == null
                || !(state instanceof LivingEntityRenderState s) || !(model instanceof EntityModel<?>)) return 0;
        float a = strength(s, d);
        if (a <= 0) return 0;
        Parts p = CACHE.computeIfAbsent(model, Parts::new);
        Motion m = d.mobbob$frame();

        boolean upright = p.humanoid || p.folded != null || s instanceof IronGolemRenderState;
        float gesture = m.wrist() * m.point();
        float turn = -.28f * m.glance() - .065f * m.sway();
        float roll = .052f * m.sway() * a;
        float dip = (.14f * m.shoulder() + .23f * m.lean()) * a;
        float bend = (.085f * m.lean() + .031f * m.shoulder()) * a;
        if (p.head != null) {
            float h = a * (p.equine ? .44f : upright ? 1 : .78f);
            float room = 1 - .68f * Math.min(1, Math.abs(p.head.xRot));
            p.head.xRot += (.17f * m.nod() + .10f * m.lean()) * h * room;
            p.head.yRot += turn * h;
            p.head.zRot += (.20f * m.tilt() + (upright ? 0 : .053f * gesture)) * h;
            p.head.y += (.15f * m.nod() + .10f * m.lean()) * h;
        }

        if (!upright) {
            // Keep hooves and paws planted. Headless models get a smaller whole-body rock.
            if (p.body != null && p.body != p.head) {
                p.body.zRot += roll * .55f;
                p.body.xRot += bend * .38f;
                p.body.y += dip * .36f;
            }
            if (p.head == null) {
                model.root().yRot += turn * a * .48f;
                float rock = .043f * m.nod() * a;
                model.root().x += rock * (24 - model.root().y);
                model.root().zRot += rock;
            }
            if (p.rightWing != null && p.leftWing != null && !(s instanceof HumanoidRenderState)) {
                p.rightWing.zRot += (.14f * gesture + .08f * m.shoulder()) * a;
                p.leftWing.zRot -= .075f * m.shoulder() * a;
            }
            return 0;
        }

        // Rotate about the waist. Apply the same displacement to shoulders and neck.
        float twist = (.045f * m.sway() - .035f * gesture - .06f * m.glance()) * a;
        if (p.body != null) {
            shift(p.body, roll, bend, dip, 12);
            p.body.zRot += roll;
            p.body.xRot += bend;
            p.body.yRot += twist;
        }
        shift(p.head, roll, bend, dip, 12);
        shift(p.folded, roll, bend, dip, 9);
        shift(p.right, roll, bend, dip - 5 * roll, 10);
        shift(p.left, roll, bend, dip + 5 * roll, 10);
        if (p.right != null) p.right.z -= p.right.x * twist;
        if (p.left != null) p.left.z -= p.left.x * twist;
        if (p.folded != null && d.mobbob$free()) {
            p.folded.yRot += twist;
            p.folded.xRot -= (.16f * m.point() + .08f * gesture) * a;
            p.folded.zRot += .115f * gesture * a;
        }
        if (s instanceof IronGolemRenderState g && p.right != null && p.left != null
                && g.offerFlowerTick == 0 && g.attackTicksRemaining == 0) {
            p.right.xRot -= (.68f * m.point() + .16f * gesture) * a;
            p.left.zRot -= roll;
        }
        if (!p.humanoid || !d.mobbob$free() || p.right == null || p.left == null
                || !(s instanceof HumanoidRenderState human) || PoseApi.attacking(human)
                || human.rightArmPose != HumanoidModel.ArmPose.EMPTY || human.leftArmPose != HumanoidModel.ArmPose.EMPTY
                || (s instanceof EndermanRenderState enderman && !enderman.carriedBlock.isEmpty())
                || (s instanceof ZombieRenderState zombie && zombie.isAggressive)) return 0;
        float lift = Math.min(1, a) * m.point();
        boolean bent = s instanceof AvatarRenderState && model instanceof HumanoidModel<?> rig
                && rig.rightArm == p.right && PointingArm.supports(p.right);
        if (bent) {
            // Keep the elbow low. Walking has less effect on a deliberate pointing gesture.
            lift = Math.min(1, d.mobbob$amount()) * m.point() * (1 - .10f * Math.clamp(s.walkAnimationSpeed, 0f, 1f));
        }
        if (s instanceof EndermanRenderState) lift *= .48f;
        float pitch = bent ? -.96f + .032f * m.shoulder() + .035f * gesture
                           : -1.76f + .06f * m.shoulder() + .06f * gesture;
        p.right.xRot += lift * (pitch - p.right.xRot);
        p.right.yRot += lift * (-.12f - .087f * gesture - p.right.yRot);
        p.right.zRot += lift * (.15f - .05f * gesture - p.right.zRot);
        p.left.zRot -= (.077f * m.sway() + .09f * m.lean()) * a;
        return bent ? lift : 0;
    }

    private static void shift(ModelPart part, float roll, float bend, float dip, int height) {
        if (part == null) return;
        part.x += height * roll;
        part.y += dip;
        part.z -= height * bend;
    }
}
