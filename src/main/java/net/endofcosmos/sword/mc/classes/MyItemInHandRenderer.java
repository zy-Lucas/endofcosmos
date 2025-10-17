package net.endofcosmos.sword.mc.classes;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class MyItemInHandRenderer extends ItemInHandRenderer {
    public MyItemInHandRenderer(Minecraft p_234241_, EntityRenderDispatcher p_234242_, ItemRenderer p_234243_) {
        super(p_234241_, p_234242_, p_234243_);
    }

    @Override
    public void renderArmWithItem(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equippedProgress, PoseStack matrices, MultiBufferSource buffer, int combinedLight) {
        if (!player.isScoping()) {
            boolean flag = hand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidarm = flag ? player.getMainArm() : player.getMainArm().getOpposite();
            matrices.pushPose();
            if (stack.isEmpty()) {
                if (flag && !player.isInvisible()) {
                    this.renderPlayerArm(matrices, buffer, combinedLight, equippedProgress, swingProgress, humanoidarm);
                }
            } else if (stack.is(Items.FILLED_MAP)) {
                if (flag && this.offHandItem.isEmpty()) {
                    this.renderTwoHandedMap(matrices, buffer, combinedLight, pitch, equippedProgress, swingProgress);
                } else {
                    this.renderOneHandedMap(matrices, buffer, combinedLight, equippedProgress, humanoidarm, swingProgress, stack);
                }
            } else if (stack.getItem() instanceof CrossbowItem) {
                boolean flag1 = CrossbowItem.isCharged(stack);
                boolean flag2 = humanoidarm == HumanoidArm.RIGHT;
                int i = flag2 ? 1 : -1;
                if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
                    this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                    matrices.translate((float)i * -0.4785682F, -0.094387F, 0.05731531F);
                    matrices.mulPose(Axis.XP.rotationDegrees(-11.935F));
                    matrices.mulPose(Axis.YP.rotationDegrees((float)i * 65.3F));
                    matrices.mulPose(Axis.ZP.rotationDegrees((float)i * -9.785F));
                    float f9 = (float)stack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                    float f13 = f9 / (float)CrossbowItem.getChargeDuration(stack);
                    if (f13 > 1.0F) {
                        f13 = 1.0F;
                    }

                    if (f13 > 0.1F) {
                        float f16 = Mth.sin((f9 - 0.1F) * 1.3F);
                        float f3 = f13 - 0.1F;
                        float f4 = f16 * f3;
                        matrices.translate(f4 * 0.0F, f4 * 0.004F, f4 * 0.0F);
                    }

                    matrices.translate(f13 * 0.0F, f13 * 0.0F, f13 * 0.04F);
                    matrices.scale(1.0F, 1.0F, 1.0F + f13 * 0.2F);
                    matrices.mulPose(Axis.YN.rotationDegrees((float)i * 45.0F));
                } else {
                    float f = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float)Math.PI);
                    float f1 = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * ((float)Math.PI * 2F));
                    float f2 = -0.2F * Mth.sin(swingProgress * (float)Math.PI);
                    matrices.translate((float)i * f, f1, f2);
                    this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                    this.applyItemArmAttackTransform(matrices, humanoidarm, swingProgress);
                    if (flag1 && swingProgress < 0.001F && flag) {
                        matrices.translate((float)i * -0.641864F, 0.0F, 0.0F);
                        matrices.mulPose(Axis.YP.rotationDegrees((float)i * 10.0F));
                    }
                }

                this.renderItem(player, stack, flag2 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !flag2, matrices, buffer, combinedLight);
            } else {
                boolean flag3 = humanoidarm == HumanoidArm.RIGHT;
                if (!IClientItemExtensions.of(stack).applyForgeHandTransform(matrices, this.minecraft.player, humanoidarm, stack, partialTicks, equippedProgress, swingProgress)) {
                    if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
                        int k = flag3 ? 1 : -1;
                        switch (stack.getItem().getUseAnimation(stack)) {
                            case NONE:
                                this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                                break;
                            case EAT:
                            case DRINK:
                                this.applyEatTransform(matrices, partialTicks, humanoidarm, stack);
                                this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                                break;
                            case BLOCK:
                                boolean flag2 = (hand == InteractionHand.MAIN_HAND);
                                HumanoidArm arm = flag2 ? player.getMainArm() : player.getMainArm().getOpposite();
                                this.applyItemArmTransform(matrices, arm, equippedProgress);
                                int horizontal = arm == HumanoidArm.RIGHT ? 1 : -1;
                                matrices.translate(horizontal * -0.14142136F, 0.08F, 0.14142136F);
                                matrices.mulPose(Axis.XP.rotationDegrees(-102.25F));
                                matrices.mulPose(Axis.YP.rotationDegrees(horizontal * 13.365F));
                                matrices.mulPose(Axis.ZP.rotationDegrees(horizontal * 78.05F));
                                break;
                            case BOW:
                                this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                                matrices.translate((float)k * -0.2785682F, 0.18344387F, 0.15731531F);
                                matrices.mulPose(Axis.XP.rotationDegrees(-13.935F));
                                matrices.mulPose(Axis.YP.rotationDegrees((float)k * 35.3F));
                                matrices.mulPose(Axis.ZP.rotationDegrees((float)k * -9.785F));
                                float f8 = (float)stack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                                float f12 = f8 / 20.0F;
                                f12 = (f12 * f12 + f12 * 2.0F) / 3.0F;
                                if (f12 > 1.0F) {
                                    f12 = 1.0F;
                                }

                                if (f12 > 0.1F) {
                                    float f15 = Mth.sin((f8 - 0.1F) * 1.3F);
                                    float f18 = f12 - 0.1F;
                                    float f20 = f15 * f18;
                                    matrices.translate(f20 * 0.0F, f20 * 0.004F, f20 * 0.0F);
                                }

                                matrices.translate(f12 * 0.0F, f12 * 0.0F, f12 * 0.04F);
                                matrices.scale(1.0F, 1.0F, 1.0F + f12 * 0.2F);
                                matrices.mulPose(Axis.YN.rotationDegrees((float)k * 45.0F));
                                break;
                            case SPEAR:
                                this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                                matrices.translate((float)k * -0.5F, 0.7F, 0.1F);
                                matrices.mulPose(Axis.XP.rotationDegrees(-55.0F));
                                matrices.mulPose(Axis.YP.rotationDegrees((float)k * 35.3F));
                                matrices.mulPose(Axis.ZP.rotationDegrees((float)k * -9.785F));
                                float f7 = (float)stack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                                float f11 = f7 / 10.0F;
                                if (f11 > 1.0F) {
                                    f11 = 1.0F;
                                }

                                if (f11 > 0.1F) {
                                    float f14 = Mth.sin((f7 - 0.1F) * 1.3F);
                                    float f17 = f11 - 0.1F;
                                    float f19 = f14 * f17;
                                    matrices.translate(f19 * 0.0F, f19 * 0.004F, f19 * 0.0F);
                                }

                                matrices.translate(0.0F, 0.0F, f11 * 0.2F);
                                matrices.scale(1.0F, 1.0F, 1.0F + f11 * 0.2F);
                                matrices.mulPose(Axis.YN.rotationDegrees((float)k * 45.0F));
                                break;
                            case BRUSH:
                                this.applyBrushTransform(matrices, partialTicks, humanoidarm, stack, equippedProgress);
                        }
                    } else if (player.isAutoSpinAttack()) {
                        this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                        int j = flag3 ? 1 : -1;
                        matrices.translate((float)j * -0.4F, 0.8F, 0.3F);
                        matrices.mulPose(Axis.YP.rotationDegrees((float)j * 65.0F));
                        matrices.mulPose(Axis.ZP.rotationDegrees((float)j * -85.0F));
                    } else {
                        float f5 = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float)Math.PI);
                        float f6 = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * ((float)Math.PI * 2F));
                        float f10 = -0.2F * Mth.sin(swingProgress * (float)Math.PI);
                        int l = flag3 ? 1 : -1;
                        matrices.translate((float)l * f5, f6, f10);
                        this.applyItemArmTransform(matrices, humanoidarm, equippedProgress);
                        this.applyItemArmAttackTransform(matrices, humanoidarm, swingProgress);
                    }
                }

                this.renderItem(player, stack, flag3 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !flag3, matrices, buffer, combinedLight);
            }

            matrices.popPose();
        }

    }
}
