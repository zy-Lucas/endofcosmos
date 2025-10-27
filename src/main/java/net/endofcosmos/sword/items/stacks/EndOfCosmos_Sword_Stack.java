package net.endofcosmos.sword.items.stacks;

import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class EndOfCosmos_Sword_Stack extends ItemStack {
    public static final EndOfCosmos_Sword_Stack INSTANCE = new EndOfCosmos_Sword_Stack();

    public EndOfCosmos_Sword_Stack() {
        super(EndOfCosmos.EndOfCosmos.get());
    }

    public Item item() {
        return EndOfCosmos.EndOfCosmos.get();
    }

    @Override
    public int getCount() {
        return new Random().nextInt(100, 200);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return EndOfCosmos.EndOfCosmos.get().getName(this);
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public @NotNull ItemStack copy() {
        return INSTANCE;
    }

    @Override
    public @NotNull ItemStack copyWithCount(int p_256354_) {
        return super.copyWithCount(p_256354_);
    }

    @Override
    public int getUseDuration() {
        return Integer.MAX_VALUE;
    }

    @Override
    public @NotNull ItemStack copyAndClear() {
        return INSTANCE;
    }

    @Override
    public @NotNull Item getItem() {
        return isEmpty() ? Items.AIR : EndOfCosmos.EndOfCosmos.get();
    }

    @Override
    public boolean onDroppedByPlayer(Player player) {
        return false;
    }

    @Override
    public boolean canDisableShield(ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return true;
    }

    @Override
    public void setPopTime(int p_41755_) {
    }

    @Override
    public void setCount(int p_41765_) {
        super.setCount(new Random().nextInt(100, 200));
    }
}
