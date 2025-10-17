package net.endofcosmos.sword.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

public class CosmicArmorModel<T extends LivingEntity> extends HumanoidModel<T> {

    public static final ResourceLocation MASK_INV = EndOfCosmos.rl("models/infinity_armor_mask_inv");

    private final Minecraft mc = Minecraft.getInstance();
    private final HumanoidModel<T> vanillaModel;

    public CosmicArmorModel(ModelPart root) {
        super(root);
        this.vanillaModel = new HumanoidModel<>(createMesh(new CubeDeformation(0), 0).getRoot().bake(64, 64));
    }

    private static RenderType maskType(ResourceLocation tex) {
        return RenderType.create("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(() -> EOCShaders.cosmicShader))
                .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                .setLightmapState(RenderType.LIGHTMAP)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .setCullState(RenderType.NO_CULL)
                .createCompositeState(true));
    }

    public static Material material(ResourceLocation tex) {
        return new Material(InventoryMenu.BLOCK_ATLAS, tex);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack pose, @NotNull VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        copyBipedAngles(this, vanillaModel);
        super.renderToBuffer(pose, buffer, light, overlay, r, g, b, a);
    }

    private static void copyPartAngles(ModelPart from, ModelPart to) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
    }

    private static <T extends LivingEntity> void copyBipedAngles(HumanoidModel<T> from, HumanoidModel<T> to) {
        copyPartAngles(from.head, to.head);
        copyPartAngles(from.hat, to.hat);
        copyPartAngles(from.body, to.body);
        copyPartAngles(from.leftArm, to.leftArm);
        copyPartAngles(from.rightArm, to.rightArm);
        copyPartAngles(from.leftLeg, to.leftLeg);
        copyPartAngles(from.rightLeg, to.rightLeg);
    }

    public static class CosmicArmorLayer<T extends Zombie, M extends ZombieModel<T>> extends RenderLayer<T, M> {

        public CosmicArmorLayer(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        @Override
        public void render(@NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, @NotNull T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            EOCShaders.cosmicOpacity.set(2f);
            if (EOCShaders.inventoryRender) {
                EOCShaders.cosmicExternalScale.set(25f);
            } else {
                EOCShaders.cosmicExternalScale.set(1f);
                EOCShaders.cosmicYaw.set((float) Math.toRadians(entity.getYRot()));
                EOCShaders.cosmicPitch.set((float) -Math.toRadians(entity.getXRot()));
            }

            final Minecraft mc = Minecraft.getInstance();
            float yaw = 0.0f;
            float pitch = 0.0f;
            float scale = 1f;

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
                TextureAtlasSprite sprite = mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply( new ResourceLocation(EndOfCosmos.MODID, "misc/cosmic_" + i));
                uvs[i * 4]     = sprite.getU0() + uOffset;
                uvs[i * 4 + 1] = sprite.getV0() + vOffset;
                uvs[i * 4 + 2] = sprite.getU1() + uOffset;
                uvs[i * 4 + 3] = sprite.getV1() + vOffset;
            }

            if (EOCShaders.cosmicUVs != null) {
                EOCShaders.cosmicUVs.set(uvs);
            }

            VertexConsumer vc = material(MASK_INV).buffer(buffer, CosmicArmorModel::maskType);

            M model = this.getParentModel();
            model.body.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            model.leftArm.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            model.rightArm.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            model.leftLeg.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            model.rightLeg.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            model.head.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);

            pose.pushPose();
            pose.scale(0.3F, 0.3F, 0.3F);
            model.hat.render(pose, vc, light, 0x00F000F0, 1, 1, 1, 1);
            pose.popPose();
        }
    }
}