package net.endofcosmos.sword.mc.classes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.endofcosmos.sword.EndOfCosmos;
import net.endofcosmos.sword.render.CosmicArmorModel;
import net.endofcosmos.sword.render.EOCShaders;
import net.endofcosmos.sword.render.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

public class MyLightningBoltRenderer extends LightningBoltRenderer {
    public MyLightningBoltRenderer(EntityRendererProvider.Context p_174286_) {
        super(p_174286_);
    }

    @Override
    public void render(@NotNull LightningBolt entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int packedLight) {
        super.render(entity, yaw, partialTick, pose, buffer, packedLight);

    }
}
