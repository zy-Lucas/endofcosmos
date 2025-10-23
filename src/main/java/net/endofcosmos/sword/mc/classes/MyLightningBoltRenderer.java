package net.endofcosmos.sword.mc.classes;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import net.minecraft.world.entity.LightningBolt;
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
