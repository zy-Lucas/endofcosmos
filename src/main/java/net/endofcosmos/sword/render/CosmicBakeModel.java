package net.endofcosmos.sword.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.endofcosmos.sword.EndOfCosmos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CosmicBakeModel extends WrappedItemModel {
    private final List<ResourceLocation> maskSprite;

    public CosmicBakeModel(final BakedModel wrapped, final List<ResourceLocation> maskSprite) {
        super(wrapped);
        this.maskSprite = maskSprite;
    }

    @Override
    public void renderItem(ItemStack stack, ItemDisplayContext transformType, PoseStack pStack, MultiBufferSource source, int light, int overlay) {
        if (stack.getItem() == EndOfCosmos.EndOfCosmos.get()) {
            this.parentState = TransformUtils.DEFAULT_TOOL;
        } else {
            this.parentState = TransformUtils.DEFAULT_ITEM;
        }

        this.renderWrapped(stack, pStack, source, light, overlay, true);

        if (source instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch();
        }

        final Minecraft mc = Minecraft.getInstance();
        float yaw = 0.0f;
        float pitch = 0.0f;
        float scale = 1f;

        if (EOCShaders.inventoryRender || transformType == ItemDisplayContext.GUI) {
            scale = 100.0F;
        } else {
            yaw = (float) (mc.player.getYRot() * Math.PI / 180.0);
            pitch = -(float) (mc.player.getXRot() * Math.PI / 180.0);
        }

        float time = (System.currentTimeMillis() - EOCShaders.renderTime) / 1000.0F;

        float uOffset = time * 0.05F % 1.0F;
        float vOffset = time * 0.03F % 1.0F;

        float opacity = (float) (0.7F + 0.3F * MathUtils.sin(time * 2.5F));

        EOCShaders.cosmicTime.set(time);
        EOCShaders.cosmicYaw.set(yaw);
        EOCShaders.cosmicPitch.set(pitch);
        EOCShaders.cosmicExternalScale.set(scale);
        EOCShaders.cosmicOpacity.set(opacity);

        float[] uvs = new float[40];

        for (int i = 0; i < 10; ++i) {
            TextureAtlasSprite sprite = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(new ResourceLocation(EndOfCosmos.MODID, "misc/cosmic_" + i));
            uvs[i * 4]     = sprite.getU0() + uOffset;
            uvs[i * 4 + 1] = sprite.getV0() + vOffset;
            uvs[i * 4 + 2] = sprite.getU1() + uOffset;
            uvs[i * 4 + 3] = sprite.getV1() + vOffset;
        }

        if (EOCShaders.cosmicUVs != null) {
            EOCShaders.cosmicUVs.set(uvs);
        }

        final VertexConsumer cons = source.getBuffer(EOCShaders.COSMIC_RENDER_TYPE);
        List<TextureAtlasSprite> maskSprites = new ArrayList<>();
        for (ResourceLocation res : maskSprite) {
            maskSprites.add(mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(res));
        }

        mc.getItemRenderer().renderQuadList(pStack, cons, bakeItem(maskSprites), stack, light, overlay);
    }

    @Override
    public @Nullable PerspectiveModelState getModelState() {
        return (PerspectiveModelState) this.parentState;
    }

    @Override
    public boolean isCosmic() {
        return true;
    }
}