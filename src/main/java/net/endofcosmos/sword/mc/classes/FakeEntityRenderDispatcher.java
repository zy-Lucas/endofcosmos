package net.endofcosmos.sword.mc.classes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.endofcosmos.sword.mc.event.RainbowText;
import net.endofcosmos.sword.util.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static com.mojang.math.Axis.*;

public class FakeEntityRenderDispatcher extends EntityRenderDispatcher {

    public FakeEntityRenderDispatcher(Minecraft mc, TextureManager tm, ItemRenderer ir, BlockRenderDispatcher br, Font f, Options op, EntityModelSet ms) {
        super(mc, tm, ir, br, f, op, ms);
    }

    @Override
    public <E extends Entity> void render(@NotNull E entity, double x, double y, double z, float yRot, float partialTick, PoseStack pose, @NotNull MultiBufferSource buffers, int packedLight) {
        EntityRenderer<? super E> renderer = getRenderer(entity);

        Vec3 off = renderer.getRenderOffset(entity, partialTick);
        double rx = x + off.x(), ry = y + off.y(), rz = z + off.z();

        pose.pushPose();
        pose.translate(rx, ry, rz);

        try {
            renderNameTag(entity, renderer, pose, buffers, packedLight, partialTick);
            if (renderer instanceof LivingEntityRenderer<?, ?>) {
                renderLiving((LivingEntity) entity, (LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>) renderer, pose, buffers, packedLight, partialTick);
                if (renderer instanceof PlayerRenderer playerRenderer) {
                    renderPlayer((AbstractClientPlayer) entity, playerRenderer);
                }
            } else if (renderer instanceof ItemEntityRenderer && entity instanceof FakeItemEntity fakeItem) {
                if (!fakeItem.getName().getString().equals("『寰宇终焉』")) {
                    renderFakeItem(fakeItem, (ItemEntityRenderer) renderer, pose, buffers, packedLight, partialTick);
                } else {
                    renderFakeItem2(fakeItem, (ItemEntityRenderer) renderer, pose, buffers, packedLight, partialTick);
                }
            }

            postRender(entity, renderer, pose, buffers, partialTick, off);
        } finally {
            pose.popPose();
        }
    }

    private <E extends Entity> void renderNameTag(E entity, EntityRenderer<? super E> renderer, PoseStack pose, MultiBufferSource buffers, int packedLight, float partialTick) {
        if (!(entity instanceof ItemEntity)) {
            RenderNameTagEvent event = new RenderNameTagEvent(entity, entity.getDisplayName(), renderer, pose, buffers, packedLight, partialTick);
            event.setResult(Event.Result.ALLOW);
            event.setContent(Component.literal(RainbowText.makeColour(entity.getName().getString())));
            MinecraftForge.EVENT_BUS.post(event);

            if (event.getResult() != Event.Result.DENY && (event.getResult() == Event.Result.ALLOW || renderer.shouldShowName(entity))) {
                renderer.renderNameTag(entity, event.getContent(), pose, buffers, packedLight);
            }
        }
    }

    private void renderLiving(LivingEntity living, LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> renderer, PoseStack pose, MultiBufferSource buffers, int packedLight, float partialTick) {
        pose.pushPose();
        try {
            if (!(living instanceof Player)) {
                living.yHeadRot = 0;
                living.yHeadRotO = 0;
            }
            prepareModel(living, renderer, partialTick);

            float bodyRot = Mth.rotLerp(partialTick, living.yBodyRotO, living.yBodyRot);
            float headRot = Mth.rotLerp(partialTick, living.yHeadRotO, living.yHeadRot);
            float headPitch = Mth.lerp(partialTick, living.xRotO, living.getXRot());
            float swim = renderer.getAttackAnim(living, partialTick);
            float bob = renderer.getBob(living, partialTick);
            float netHeadYaw = headRot - bodyRot;

            if (living.isPassenger() && living.getVehicle() instanceof LivingEntity vehicle) {
                bodyRot = Mth.rotLerp(partialTick, vehicle.yBodyRotO, vehicle.yBodyRot);
                netHeadYaw = headRot - bodyRot;
                float clamped = Mth.clamp(Mth.wrapDegrees(netHeadYaw), -85, 85);
                if (clamped * clamped > 2500f) bodyRot += clamped * 0.2f;
                netHeadYaw = headRot - bodyRot;
            }

            if (living.hasPose(Pose.SLEEPING)) {
                Direction bed = living.getBedOrientation();
                if (bed != null) {
                    float eye = living.getEyeHeight(Pose.STANDING) - 0.1f;
                    pose.translate(-bed.getStepX() * eye, 0, -bed.getStepZ() * eye);
                }
            }

            renderer.setupRotations(living, pose, bob, bodyRot, partialTick);
            pose.scale(-1, -1, 1);
            renderer.scale(living, pose, partialTick);
            pose.translate(0, -1.501f, 0);

            float walkSpeed = 0, walkPos = 0;
            if (!living.isPassenger() || !(living.getVehicle() != null && living.getVehicle().shouldRiderSit())) {
                walkSpeed = living.walkAnimation.speed(partialTick);
                walkPos = living.walkAnimation.position(partialTick);
                if (living.isBaby()) walkPos *= 3;
                walkSpeed = Math.min(walkSpeed, 1);
            }

            renderer.model.prepareMobModel(living, walkPos, walkSpeed, partialTick);
            renderer.model.setupAnim(living, walkPos, walkSpeed, bob, netHeadYaw, headPitch);

            Minecraft mc = Minecraft.getInstance();
            boolean visible = renderer.isBodyVisible(living);
            boolean invisibleAlpha = !visible && !living.isInvisibleTo(mc.player);
            boolean glowing = mc.shouldEntityAppearGlowing(living);

            RenderType type = renderer.getRenderType(living, visible, invisibleAlpha, glowing);
            if (type != null) {
                VertexConsumer vc = buffers.getBuffer(type);
                int overlay = renderer.getOverlayCoords(living, renderer.getWhiteOverlayProgress(living, partialTick));
                renderer.model.renderToBuffer(pose, vc, packedLight, overlay, 1, 1, 1, invisibleAlpha ? 0.15f : 1);
            }

            if (!living.isSpectator()) {
                for (RenderLayer<LivingEntity, EntityModel<LivingEntity>> layer : renderer.layers) {
                    layer.render(pose, buffers, packedLight, living, walkPos, walkSpeed, partialTick, bob, netHeadYaw, headPitch);
                }
            }

            if (living instanceof Player) {
                float angle = (System.currentTimeMillis() % 360000L) / 1000F * 90F;
                RenderUtils.renderWireCube(pose, buffers, 1.5f, angle, Axis.YP, 184, 134, 11, 0, 0.6, 0);
                RenderUtils.renderWireCube(pose, buffers, 1.5f, angle, Axis.XP, 184, 134, 11, 0, 0.6, 0);
                RenderUtils.renderWireCube(pose, buffers, 1.5f, angle, Axis.ZP, 184, 134, 11, 0, 0.6, 0);
            }
        } finally {
            pose.popPose();
        }

        if (living.displayFireAnimation()) renderFlame(pose, buffers, living);
    }

    private void renderPlayer(AbstractClientPlayer player, PlayerRenderer renderer) {
        renderer.setModelProperties(player);
    }

    private void prepareModel(LivingEntity living, LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> renderer, float partialTick) {
        renderer.model.attackTime = renderer.getAttackAnim(living, partialTick);
        renderer.model.riding = living.isPassenger() && living.getVehicle() != null && living.getVehicle().shouldRiderSit();
        renderer.model.young = living.isBaby();
    }

    private void renderFakeItem(FakeItemEntity item, ItemEntityRenderer renderer, PoseStack pose, MultiBufferSource buffers, int packedLight, float partialTick) {
        item.tickFakeAge(partialTick);

        pose.pushPose();
        try {
            ItemStack stack = item.getItem();
            int seed = stack.isEmpty() ? 187 : Item.getId(stack.getItem()) + stack.getDamageValue();
            renderer.random.setSeed(seed);

            BakedModel model = renderer.itemRenderer.getModel(stack, item.level(), null, item.getId());
            boolean gui3d = model.isGui3d();
            int amount = renderer.getRenderAmount(stack);

            float bob = renderer.shouldBob() ? Mth.sin((item.getAge() + partialTick) / 10f + item.bobOffs) * 0.1f + 0.1f : 0;
            float groundScale = model.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y();
            pose.translate(0, bob + 0.25f * groundScale, 0);

            float spin = item.getSpin(partialTick);
            pose.mulPose(YP.rotation(spin));

            if (!gui3d) {
                float dx = -0f * (amount - 1) * 0.5f;
                float dz = -0.09375f * (amount - 1) * 0.5f;
                pose.translate(dx, 0, dz);
            }

            for (int i = 0; i < amount; i++) {
                pose.pushPose();
                if (i > 0) {
                    if (gui3d) {
                        float sx = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        float sy = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        float sz = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        if (renderer.shouldSpreadItems()) pose.translate(sx, sy, sz);
                    } else {
                        float sx = (renderer.random.nextFloat() * 2 - 1) * 0.15f * 0.5f;
                        float sy = (renderer.random.nextFloat() * 2 - 1) * 0.15f * 0.5f;
                        if (renderer.shouldSpreadItems()) pose.translate(sx, sy, 0);
                    }
                }

                renderer.itemRenderer.render(stack, ItemDisplayContext.GROUND, false, pose, buffers, packedLight, OverlayTexture.NO_OVERLAY, model);
                float angle = (System.currentTimeMillis() % 360000L) / 1000F * 75F;
                RenderUtils.renderItemRings(pose, buffers, angle, Axis.YP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderItemRings(pose, buffers, angle, Axis.XP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderWireCube(pose, buffers, 0.5f, angle, Axis.YP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderWireCube(pose, buffers, 0.5f, angle, Axis.XP, 184, 134, 11, 0, 0.1, 0);

                pose.popPose();
                if (!gui3d) pose.translate(0, 0, 0.09375);
            }
        } finally {
            pose.popPose();
        }
    }

    private void renderFakeItem2(FakeItemEntity item, ItemEntityRenderer renderer, PoseStack pose, MultiBufferSource buffers, int packedLight, float partialTick) {
        pose.pushPose();
        pose.translate(0F, 0.5F, 0F);
        pose.scale(1.4F, 1.4F, 1.4F);
        pose.mulPose(XP.rotationDegrees(180F));
        pose.mulPose(ZP.rotationDegrees(25F));
        try {
            ItemStack stack = item.getItem();
            int seed = stack.isEmpty() ? 187 : Item.getId(stack.getItem()) + stack.getDamageValue();
            renderer.random.setSeed(seed);

            BakedModel model = renderer.itemRenderer.getModel(stack, item.level(), null, item.getId());
            boolean gui3d = model.isGui3d();
            int amount = renderer.getRenderAmount(stack);

            if (!gui3d) {
                float dx = -0f * (amount - 1) * 0.5f;
                float dz = -0.09375f * (amount - 1) * 0.5f;
                pose.translate(dx, 0, dz);
            }

            for (int i = 0; i < amount; i++) {
                pose.pushPose();
                if (i > 0) {
                    if (gui3d) {
                        float sx = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        float sy = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        float sz = (renderer.random.nextFloat() * 2 - 1) * 0.15f;
                        if (renderer.shouldSpreadItems()) pose.translate(sx, sy, sz);
                    } else {
                        float sx = (renderer.random.nextFloat() * 2 - 1) * 0.15f * 0.5f;
                        float sy = (renderer.random.nextFloat() * 2 - 1) * 0.15f * 0.5f;
                        if (renderer.shouldSpreadItems()) pose.translate(sx, sy, 0);
                    }
                }

                renderer.itemRenderer.render(stack, ItemDisplayContext.GROUND, false, pose, buffers, packedLight, OverlayTexture.NO_OVERLAY, model);
                float angle = (System.currentTimeMillis() % 360000L) / 1000F * 75F;
                pose.mulPose(ZP.rotationDegrees(-25F));
//                pose.translate(-0.07, 0 ,0); // 注意前面已经*1.4
                RenderUtils.renderItemRings(pose, buffers, angle, Axis.YP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderItemRings(pose, buffers, angle, Axis.XP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderItemRings(pose, buffers, angle, Axis.ZP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderWireCube(pose, buffers, 0.5f, angle, Axis.YP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderWireCube(pose, buffers, 0.5f, angle, Axis.XP, 184, 134, 11, 0, 0.1, 0);
                RenderUtils.renderWireCube(pose, buffers, 0.5f, angle, Axis.ZP, 184, 134, 11, 0, 0.1, 0);

                pose.popPose();
                if (!gui3d) pose.translate(0, 0, 0.09375);
            }
        } finally {
            pose.popPose();
        }
    }

    private <E extends Entity> void postRender(E entity, EntityRenderer<? super E> renderer, PoseStack pose, MultiBufferSource buffers, float partialTick, Vec3 off) {
        if (entity.displayFireAnimation())
            renderFlame(pose, buffers, entity);

        pose.translate(-off.x(), -off.y(), -off.z());

        if (this.options.entityShadows().get() && this.shouldRenderShadow && renderer.shadowRadius > 0 && !entity.isInvisible()) {
            double dist = distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            float strength = (float) ((1f - dist / 256f) * renderer.shadowStrength);
            if (strength > 0) {
                renderShadow(pose, buffers, entity, strength, partialTick, this.level, Math.min(renderer.shadowRadius, 32));
            }
        }

        if (this.renderHitBoxes && !entity.isInvisible() && !Minecraft.getInstance().showOnlyReducedInfo()) {
            renderHitbox(pose, buffers.getBuffer(RenderType.lines()), entity, partialTick);
        }

        if (buffers instanceof MultiBufferSource.BufferSource src && src.lastState.isPresent()) {
            src.lastState.get().end(src.getBuilderRaw(src.lastState.get()), RenderSystem.getVertexSorting());
        }
    }
}