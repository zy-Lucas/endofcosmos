package net.endofcosmos.sword.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static com.mojang.math.Axis.*;

public class RenderUtils {
    public static void renderItemRings(PoseStack poseStack, MultiBufferSource buffer, float angle, Axis axis, int r, int g, int b, double x, double y, double z) {
        VertexConsumer line = buffer.getBuffer(RenderType.LINES);

        poseStack.pushPose();
        poseStack.translate(x, y, z);

        if (axis == YP) {
            poseStack.mulPose(XP.rotation((float) Math.toRadians(angle)));
            renderCircleWire(poseStack.last().pose(), line, YP, r, g, b);
        } else if (axis == XP) {
            poseStack.mulPose(XP.rotationDegrees(90));
            poseStack.mulPose(YP.rotation((float) Math.toRadians(angle)));
            renderCircleWire(poseStack.last().pose(), line, XP, r, g, b);
        } else {
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.mulPose(ZP.rotationDegrees(angle));
            renderCircleWire(poseStack.last().pose(), line, ZP, r, g, b);
        }

        poseStack.popPose();
    }

    public static void renderCircleWire(Matrix4f mat, VertexConsumer vc, Axis axis, int r, int g, int b) {
        int segments = 10000;
        float radius = 0.5F;
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;

        for (int i = 0; i < segments; i++) {
            float angle1 = i * 2 * (float) Math.PI / segments;
            float angle2 = (i + 1) * 2 * (float) Math.PI / segments;

            float x1 = radius * Mth.cos(angle1);
            float y1 = radius * Mth.sin(angle1);
            float x2 = radius * Mth.cos(angle2);
            float y2 = radius * Mth.sin(angle2);

            if (axis == YP) {
                vc.vertex(mat, x1, 0, y1).color(rf, gf, bf, 1f).normal(1, 0, 0).endVertex();
                vc.vertex(mat, x2, 0, y2).color(rf, gf, bf, 1f).normal(0, 1, 0).endVertex();
            } else if (axis == XP) {
                vc.vertex(mat, 0, x1, y1).color(rf, gf, bf, 1f).normal(1, 0, 0).endVertex();
                vc.vertex(mat, 0, x2, y2).color(rf, gf, bf, 1f).normal(0, 1, 0).endVertex();
            } else if (axis == ZP) {
                vc.vertex(mat, x1, y1, 0).color(rf, gf, bf, 1f).normal(0, 0, 1).endVertex();
                vc.vertex(mat, x2, y2, 0).color(rf, gf, bf, 1f).normal(0, 0, 1).endVertex();
            }
        }
    }

    public static void renderWireCube(PoseStack poseStack, MultiBufferSource bufferIn, float halfSize, float angleDeg, Axis axis, int r, int g, int b, double x, double y, double z) {
        AABB box = new AABB(-halfSize, -halfSize, -halfSize, halfSize,  halfSize,  halfSize);
        VertexConsumer consumer = bufferIn.getBuffer(RenderType.LINES);

//        poseStack.last().pose().identity();
//        poseStack.last().normal().identity();

        poseStack.pushPose();
        poseStack.translate(x, y, z);

        if (axis == Axis.YP) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.mulPose(Axis.YP.rotationDegrees(angleDeg));
        } else if (axis == Axis.XP) {
            poseStack.mulPose(Axis.XP.rotationDegrees(angleDeg));
        } else {
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.mulPose(ZP.rotationDegrees(angleDeg));
        }

        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;

        renderLineBox(poseStack, consumer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, rf, gf, bf, 0.8f, rf, gf, bf);

        poseStack.popPose();
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer consumer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float redMin, float greenMin, float blueMin, float alpha, float redMax, float greenMax, float blueMax) {
        Matrix4f matrix4f = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        float f = (float)minX;
        float f1 = (float)minY;
        float f2 = (float)minZ;
        float f3 = (float)maxX;
        float f4 = (float)maxY;
        float f5 = (float)maxZ;
        consumer.vertex(matrix4f, f, f1, f2).color(redMin, greenMax, blueMax, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f2).color(redMin, greenMax, blueMax, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f1, f2).color(redMax, greenMin, blueMax, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f2).color(redMax, greenMin, blueMax, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f1, f2).color(redMax, greenMax, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, f1, f5).color(redMax, greenMax, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f1, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, f1, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        consumer.vertex(matrix4f, f, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f1, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f2).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f3, f4, f5).color(redMin, greenMin, blueMin, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
    }
}
