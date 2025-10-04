package net.endofcosmos.sword.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EndOfCosmos.MODID, value = Dist.CLIENT)
public class BackgroundRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("endofcosmos", "textures/background2.png");

    private static int glTextureId = -1;

    public static void onRenderGui() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;

            if (glTextureId == -1) {
                mc.getTextureManager().bindForSetup(TEXTURE);
                glTextureId = mc.getTextureManager().getTexture(TEXTURE).getId();
            }

            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();

            int imgWidth = 2833;
            int imgHeight = 1594;

            float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
            int drawW = (int) (imgWidth * scale);
            int drawH = (int) (imgHeight * scale);
            int left = (screenWidth - drawW) / 2;
            int top = (screenHeight - drawH) / 2;

            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShaderTexture(0, TEXTURE);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

            Tesselator tess = Tesselator.getInstance();
            BufferBuilder buf = tess.getBuilder();
            buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            buf.vertex(left, top + drawH, 0).uv(0, 1).endVertex();
            buf.vertex(left + drawW, top + drawH, 0).uv(1, 1).endVertex();
            buf.vertex(left + drawW, top, 0).uv(1, 0).endVertex();
            buf.vertex(left, top, 0).uv(0, 0).endVertex();
            tess.end();

            RenderSystem.disableBlend();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}