package net.endofcosmos.sword.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.io.IOException;

import static net.endofcosmos.sword.EndOfCosmos.MODID;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber
public class SkyBoxRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MODID, "textures/sky.png");

    private static long animationStartTime = -1;
    private static final float ANIMATION_DURATION = 6000.0f;
    private static boolean animationEnabled = true;

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            try {
                renderSkybox(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void renderSkybox(RenderLevelStageEvent event) throws IOException {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || Minecraft.getInstance().player.getInventory().items.stream()
                .noneMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.EndOfCosmos.get()))) {
            restartAnimation();
            return;
        }
        Minecraft.getInstance().options.cloudStatus.set(CloudStatus.OFF);

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        RenderType skyboxRenderType = RenderType.create(
                "animated_skybox",
                DefaultVertexFormat.POSITION_TEX,
                VertexFormat.Mode.TRIANGLES,
                256,
                false,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderType.POSITION_TEX_SHADER)
                        .setTextureState(new RenderType.TextureStateShard(TEXTURE, false, false))
                        .setCullState(RenderType.NO_CULL)
                        .setDepthTestState(RenderType.NO_DEPTH_TEST)
                        .setWriteMaskState(RenderType.COLOR_WRITE)
                        .createCompositeState(false)
        );
        VertexConsumer buffer = bufferSource.getBuffer(skyboxRenderType);
        poseStack.pushPose();

        float progress = getAnimationProgress();
        renderAnimatedSphereSkybox(poseStack, buffer, progress);

        poseStack.popPose();
        bufferSource.endBatch();
    }

    private static float getAnimationProgress() {
        if (!animationEnabled) {
            return 1.0f;
        }
        long currentTime = System.currentTimeMillis();
        if (animationStartTime == -1) {
            animationStartTime = currentTime;
            return 0.0f;
        }
        float elapsed = currentTime - animationStartTime;
        float progress = elapsed / ANIMATION_DURATION;
        progress = Math.min(1.0f, Math.max(0.0f, progress));
        // 应用平滑缓动效果 (ease-out)
        return (float) (1.0 - Math.pow(1.0 - progress, 3.0));
    }

    private static void renderAnimatedSphereSkybox(PoseStack poseStack, VertexConsumer buffer, float progress) {
        float radius = 64.0f;
        int segments = 32;
        int rings = 16;
        Matrix4f matrix = poseStack.last().pose();
        float maxTheta = (float) (progress * Math.PI); // 0 = 顶部, π = 底部
        for (int ring = 0; ring < rings; ring++) {
            for (int segment = 0; segment < segments; segment++) {
                float theta1 = (float) (ring * Math.PI / rings);
                float theta2 = (float) ((ring + 1) * Math.PI / rings);
                float phi1 = (float) (segment * 2 * Math.PI / segments);
                float phi2 = (float) ((segment + 1) * 2 * Math.PI / segments);
                if (theta1 > maxTheta) {
                    continue;
                }
                if (theta2 > maxTheta) {
                    theta2 = maxTheta;
                }
                // 计算四个顶点的位置和UV
                float[] vertex1 = getVertexAndUV(theta1, phi1, radius);
                float[] vertex2 = getVertexAndUV(theta1, phi2, radius);
                float[] vertex3 = getVertexAndUV(theta2, phi2, radius);
                float[] vertex4 = getVertexAndUV(theta2, phi1, radius);
                buffer.vertex(matrix, vertex1[0], vertex1[1], vertex1[2])
                        .uv(vertex1[3], vertex1[4])
                        .endVertex();
                buffer.vertex(matrix, vertex2[0], vertex2[1], vertex2[2])
                        .uv(vertex2[3], vertex2[4])
                        .endVertex();
                buffer.vertex(matrix, vertex3[0], vertex3[1], vertex3[2])
                        .uv(vertex3[3], vertex3[4])
                        .endVertex();
                buffer.vertex(matrix, vertex1[0], vertex1[1], vertex1[2])
                        .uv(vertex1[3], vertex1[4])
                        .endVertex();
                buffer.vertex(matrix, vertex3[0], vertex3[1], vertex3[2])
                        .uv(vertex3[3], vertex3[4])
                        .endVertex();
                buffer.vertex(matrix, vertex4[0], vertex4[1], vertex4[2])
                        .uv(vertex4[3], vertex4[4])
                        .endVertex();
            }
        }
    }

    private static float[] getVertexAndUV(float theta, float phi, float radius) {
        // 球坐标转笛卡尔坐标
        float x = (float) (radius * Math.sin(theta) * Math.cos(phi));
        float y = (float) (radius * Math.cos(theta));
        float z = (float) (radius * Math.sin(theta) * Math.sin(phi));
        // 等矩形投影的UV坐标
        // phi: 0 到 2π 映射到 U: 0 到 1
        // theta: 0 到 π 映射到 V: 0 到 1
        float u = (float) (phi / (2 * Math.PI));
        float v = (float) (theta / Math.PI);
        // 确保UV在0-1范围内
        if (u < 0) u += 1.0f;
        if (u > 1) u -= 1.0f;
        return new float[]{x, y, z, u, v};
    }

    public static void restartAnimation() {
        animationStartTime = -1;
    }

    public static void setAnimationEnabled(boolean enabled) {
        animationEnabled = enabled;
        if (!enabled) {
            animationStartTime = -1;
        }
    }
}