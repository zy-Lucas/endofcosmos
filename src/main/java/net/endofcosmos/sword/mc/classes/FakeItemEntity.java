package net.endofcosmos.sword.mc.classes;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FakeItemEntity  extends ItemEntity {
    private float fakeAge = 0F;

    public FakeItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(level, x, y, z, stack);
    }

    public void tickFakeAge(float partialTick) {
        float speed = 0.6F;
        fakeAge += partialTick * speed;
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    public int getAge() {
        return (int) fakeAge;
    }

    public float getFakeAge() {
        return fakeAge;
    }
}