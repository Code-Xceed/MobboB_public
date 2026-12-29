package com.codex.bobbob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;

/** Articulate a vanilla player arm using the original skin, sleeve and armor texture coordinates. */
public final class PointingArm {
    private static final Map<ModelPart, Mesh> MESHES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final float ELBOW = 4f;
    private static final class Mesh {
        Cube arm, sleeve;
        boolean valid = true;

        Mesh(ModelPart part) {
            part.visit(new PoseStack(), (pose, path, index, cube) -> {
                if (index != 0 || cube.minY != -2 || cube.maxY != 10 || cube.minZ != -2 || cube.maxZ != 2
                        || (cube.minX != -3 && cube.minX != -2) || cube.maxX != 1 || cube.polygons.length != 6) {
                    valid = false;
                } else if (path.isEmpty()) arm = cube;
                else if (path.equals("/right_sleeve")) sleeve = cube;
                else valid = false;
            });
            valid &= arm != null;
        }
    }

    static boolean supports(ModelPart arm) {
        return MESHES.computeIfAbsent(arm, Mesh::new).valid;
    }

    public static void draw(HumanoidModel<?> model, Motion motion, float lift, PoseStack poses,
                            VertexConsumer out, int light, int overlay, int tint) {
        ModelPart arm = model.rightArm;
        Mesh mesh = MESHES.get(arm);
        float bend = (1.30f - .069f * motion.wrist()) * lift;
        float seam = (float)Math.tan(bend * .5f);
        poses.pushPose();
        try {
            model.root().translateAndRotate(poses);
            arm.translateAndRotate(poses);
            PoseStack.Pose upper = poses.last().copy();
            poses.translate(0, ELBOW/16, 0);
            PoseApi.rotate(poses, Axis.XP, -bend);
            poses.translate(0, -ELBOW/16, 0);
            PoseStack.Pose forearm = poses.last();
            Vector3f scratch = new Vector3f();
            split(mesh.arm, upper, forearm, seam, out, scratch, light, overlay, tint);
            if (model instanceof PlayerModel player) {
                if (mesh.sleeve != null && player.rightSleeve.visible && !player.rightSleeve.skipDraw)
                    split(mesh.sleeve, upper, forearm, seam, out, scratch, light, overlay, tint);
                fingers(motion, lift, bend - arm.xRot, mesh.arm.minX == -2, poses, out, light, overlay, tint);
            }
        } finally {
            poses.popPose();
        }
    }

    // Both halves meet on the angle bisector. The outside edge lengthens as the inside folds.
    // Keep matching UVs along this edge so stripes on the skin continue around the elbow.
    private static void split(Cube cube, PoseStack.Pose upper, PoseStack.Pose lower, float seam,
                              VertexConsumer out, Vector3f tmp, int light, int overlay, int tint) {
        for (var face : cube.polygons) {
            Vertex[] vertices = face.vertices();
            boolean cap = face.normal().y() != 0;
            for (int half = 0; half < (cap ? 1 : 2); half++) {
                boolean top = cap ? vertices[0].y() < ELBOW : half == 0;
                var pose = top ? upper : lower;
                pose.transformNormal(face.normal(), tmp);
                float nx = tmp.x, ny = tmp.y, nz = tmp.z;
                for (int i = 0; i < 4; i++) {
                    Vertex v = vertices[i];
                    float y = v.y(), uv = v.v();
                    if ((y < ELBOW) != top) {
                        y = ELBOW + v.z() * (top ? seam : -seam);
                        uv = (uv + vertices[(i+2) & 3].v()) * .5f;
                    }
                    pose.pose().transformPosition(v.worldX(), y/16, v.worldZ(), tmp);
                    out.addVertex(tmp.x, tmp.y, tmp.z, tint, v.u(), uv, overlay, light, nx, ny, nz);
                }
            }
        }
    }

    // Sample the bottom rows of the right hand on both skin layouts.
    private static Cube digit(float width, float length) {
        return new Cube(44, 28, -width/2, -length, -width/2, width, length + .12f, width,
                0, 0, 0, false, 64, 64, EnumSet.allOf(Direction.class));
    }

    private static final Cube BASE = digit(1.06f, 1.85f);
    private static final Cube TIP = digit(.96f, 1.60f);
    private static final Cube THUMB = digit(1.06f, 1.5f);

    private static final Cube KNUCKLE = new Cube(44, 28, -.42f, -.45f, -.64f, .84f, .9f, 1.28f,
            0, 0, 0, false, 64, 64, EnumSet.allOf(Direction.class));

    private static void fingers(Motion m, float lift, float pitch, boolean slim, PoseStack poses,
                                VertexConsumer out, int light, int overlay, int tint) {
        // Tuck the fingers into the fist while lowering it. Their lengths never change.
        float open = Math.clamp((lift - .32f) / .55f, 0f, 1f);
        if (open == 0) return;
        open = open * open * (3 - 2 * open);
        float curl = 1 - open;
        float x = slim ? .02f : -.20f;
        // Three folded fingers across the end of the fist, tucked behind the thumb.
        for (int i = 0; i < 3; i++) {
            poses.pushPose();
            poses.translate((x - (i + 1) * (slim ? .53f : .79f))/16,
                    (10.15f - .075f * i - .85f * curl)/16, (-.80f + .09f * i)/16);
            if (slim) poses.scale(.69f, 1, 1);
            KNUCKLE.compile(poses.last(), out, light, overlay, tint);
            poses.popPose();
        }
        poses.pushPose();
        try {
            poses.translate((.77f - 1.52f * curl)/16, 9.53f/16, -.72f/16);
            PoseApi.rotate(poses, Axis.XP, pitch);
            PoseApi.rotate(poses, Axis.ZP, 1.17f + .10f * m.wrist());
            THUMB.compile(poses.last(), out, light, overlay, tint);
        } finally { poses.popPose(); }

        poses.translate(x/16, (9.73f - 2.25f * curl)/16, (-1.90f + 1.57f * curl)/16);
        PoseApi.rotate(poses, Axis.XP, pitch + .075f - 1.15f * curl);
        PoseApi.rotate(poses, Axis.ZP, (.30f + .32f * m.wrist()) * open);
        BASE.compile(poses.last(), out, light, overlay, tint);
        poses.translate(0, -1.76f/16, 0);
        PoseApi.rotate(poses, Axis.ZP, .055f + .115f * m.wag());
        PoseApi.rotate(poses, Axis.XP, .08f + .06f * m.wag() - .75f * curl);
        TIP.compile(poses.last(), out, light, overlay, tint);
    }
}
