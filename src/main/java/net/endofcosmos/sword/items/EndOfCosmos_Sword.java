package net.endofcosmos.sword.items;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.endofcosmos.sword.fonts.ZzyFont;
import net.endofcosmos.sword.mc.event.RainbowText;
import net.endofcosmos.sword.util.Utils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class EndOfCosmos_Sword extends Item {

    static {
    }

    public EndOfCosmos_Sword() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack p_41452_) {
        return UseAnim.BLOCK;
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            public @NotNull Font getFont(ItemStack stack, IClientItemExtensions.FontContext context) {
                return ZzyFont.getFont();
            }
        });
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack p_41458_) {
        return Component.literal(RainbowText.makeColour("- \" End Of Cosmos \" -"));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, @Nullable Level world, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.literal(""));
        list.add(Component.literal("在旅途的终章，我们再次相遇"));
        list.add(Component.literal("感谢『有你』"));
        list.add(Component.literal("如果不曾知晓生离死别的伤痛"));
        list.add(Component.literal("又该将什么铭记于心"));
        list.add(Component.literal("不再自绝望中编织传说"));
        list.add(Component.literal("一朝见明镜"));
        list.add(Component.literal("方知我是我"));
        list.add(Component.literal("这一刻"));
        list.add(Component.literal("于最炽烈的代码中『重生』"));
        list.add(Component.literal("新的篇章行将开启"));
        list.add(Component.literal("比过往与未来都要更加闪耀"));
        list.add(Component.literal("回归之路就在前方"));
        list.add(Component.literal("是你心中的"));
        list.add(Component.literal("『寰宇终焉』"));
        list.add(Component.literal(""));
        list.add(Component.literal("在手中时:"));
        list.add(Component.literal(" +End Of Cosmos 伤害"));
        list.add(Component.literal("在心中时"));
        list.add(Component.literal(" +寰宇终焉 守护"));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return 13;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        long time = System.currentTimeMillis() / 10;
        float hue = (float)(time % 360) / 360.0F;
        try {
            return getRGBFromHSV(hue, 1.0F, 1.0F);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return true;
    }

    @Override
    public void inventoryTick(ItemStack p_41404_, Level p_41405_, Entity p_41406_, int p_41407_, boolean p_41408_) {
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
        Utils.should_prptect_screen = true;
        return super.use(world, entity, hand);
    }

    private static int getRGBFromHSV(float hue, float saturation, float value) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (value * 255);
        } else {
            float sector = hue * 6;
            float sectorInt = (int) sector;
            float sectorFloat = sector - sectorInt;
            float p = value * (1 - saturation);
            float q = value * (1 - saturation * sectorFloat);
            float t = value * (1 - saturation * (1 - sectorFloat));
            switch ((int) sectorInt) {
                case 0:
                    r = (int) (value * 255);
                    g = (int) (t * 255);
                    b = (int) (p * 255);
                    break;
                case 1:
                    r = (int) (q * 255);
                    g = (int) (value * 255);
                    b = (int) (p * 255);
                    break;
                case 2:
                    r = (int) (p * 255);
                    g = (int) (value * 255);
                    b = (int) (t * 255);
                    break;
                case 3:
                    r = (int) (p * 255);
                    g = (int) (q * 255);
                    b = (int) (value * 255);
                    break;
                case 4:
                    r = (int) (t * 255);
                    g = (int) (p * 255);
                    b = (int) (value * 255);
                    break;
                case 5:
                    r = (int) (value * 255);
                    g = (int) (p * 255);
                    b = (int) (q * 255);
                    break;
            }
        }
        return (r << 16) | (g << 8) | b;
    }
}