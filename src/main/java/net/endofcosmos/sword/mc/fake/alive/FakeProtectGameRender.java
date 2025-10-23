package net.endofcosmos.sword.mc.fake.alive;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.endofcosmos.sword.EndOfCosmos;
import net.endofcosmos.sword.items.EndOfCosmos_Sword;
import net.endofcosmos.sword.util.EntityUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.joml.Matrix4f;

public class FakeProtectGameRender extends GameRenderer {
    private static final Minecraft mc = Minecraft.instance;
    private static boolean wasRightPressed = false;
    public FakeProtectGameRender(Minecraft p_234219_, ItemInHandRenderer p_234220_, ResourceManager p_234221_, RenderBuffers p_234222_) {
        super(p_234219_, p_234220_, p_234221_, p_234222_);
    }

    @Override
    public void render(float p_109094_, long p_109095_, boolean p_109096_) {
        if (mc.player != null && mc.level != null) {
            EndOfCosmos_Sword eoc = (EndOfCosmos_Sword) EndOfCosmos.EndOfCosmos.get();
            MinecraftServer mc1 = ServerLifecycleHooks.getCurrentServer();
            boolean isRightPressed = mc.mouseHandler.isRightPressed;
            if (isRightPressed && !wasRightPressed) {
                if (mc.player.getMainHandItem().is(eoc)) {
                    eoc.use1(mc.level, mc.player, InteractionHand.MAIN_HAND);
                    for (ServerPlayer serverPlayer : mc1.playerList.players) {
                        if (serverPlayer.getMainHandItem().is(eoc)) {
                            eoc.use1(serverPlayer.level, serverPlayer, InteractionHand.MAIN_HAND);
                        }
                    }
                } else if (mc.player.getOffhandItem().is(eoc)) {
                    eoc.use1(mc.level, mc.player, InteractionHand.OFF_HAND);
                    for (ServerPlayer serverPlayer : mc1.playerList.players) {
                        if (serverPlayer.getOffhandItem().is(EndOfCosmos.EndOfCosmos.get())) {
                            eoc.use1(serverPlayer.level, serverPlayer, InteractionHand.OFF_HAND);
                        }
                    }
                }
            }
            wasRightPressed = isRightPressed;
        }
        this.lastActiveTime = Util.getMillis();
        if (EntityUtils.should_prptect_screen) {
            int i = (int) (this.minecraft.mouseHandler.xpos() * (double) this.minecraft.getWindow().getGuiScaledWidth() / (double) this.minecraft.getWindow().getScreenWidth());
            int j = (int) (this.minecraft.mouseHandler.ypos() * (double) this.minecraft.getWindow().getGuiScaledHeight() / (double) this.minecraft.getWindow().getScreenHeight());
            RenderSystem.viewport(0, 0, this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
            if (p_109096_ && this.minecraft.level != null) {
                this.minecraft.getProfiler().push("level");
                this.renderLevel(p_109094_, p_109095_, new PoseStack());
                this.tryTakeScreenshotIfNeeded();
                this.minecraft.levelRenderer.doEntityOutline();
                if (this.postEffect != null && this.effectActive) {
                    RenderSystem.disableBlend();
                    RenderSystem.disableDepthTest();
                    RenderSystem.resetTextureMatrix();
                    this.postEffect.process(p_109094_);
                }

                this.minecraft.getMainRenderTarget().bindWrite(true);
            }

            Window window = this.minecraft.getWindow();
            RenderSystem.clear(256, Minecraft.ON_OSX);
            Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, (float) ((double) window.getWidth() / window.getGuiScale()), (float) ((double) window.getHeight() / window.getGuiScale()), 0.0F, 1000.0F, ForgeHooksClient.getGuiFarPlane());
            RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
            PoseStack posestack = RenderSystem.getModelViewStack();
            posestack.pushPose();
            posestack.setIdentity();
            posestack.translate((double) 0.0F, (double) 0.0F, (double) (1000.0F - ForgeHooksClient.getGuiFarPlane()));
            RenderSystem.applyModelViewMatrix();
            Lighting.setupFor3DItems();
            GuiGraphics guigraphics = new GuiGraphics(this.minecraft, this.renderBuffers.bufferSource());

            if (this.minecraft.getOverlay() != null) {
                try {
                    this.minecraft.getOverlay().render(guigraphics, i, j, this.minecraft.getDeltaFrameTime());
                } catch (Throwable throwable2) {
                    throwable2.printStackTrace();
                }
            }

            this.minecraft.getProfiler().push("toasts");
            this.minecraft.getToasts().render(guigraphics);
            this.minecraft.getProfiler().pop();
            guigraphics.flush();
            posestack.popPose();
            RenderSystem.applyModelViewMatrix();
        } else {
            super.render(p_109094_, p_109095_, p_109096_);
        }
    }
}
