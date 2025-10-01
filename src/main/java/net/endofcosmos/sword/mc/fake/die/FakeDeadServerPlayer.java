package net.endofcosmos.sword.mc.fake.die;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class FakeDeadServerPlayer extends ServerPlayer {
    public FakeDeadServerPlayer(MinecraftServer p_254143_, ServerLevel p_254435_, GameProfile p_253651_) {
        super(p_254143_, p_254435_, p_253651_);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    public float getHealth() {
        return 0.0F;
    }

    @Override
    public void setHealth(float p_21154_) {
        super.setHealth(0.0F);
    }

    @Override
    public boolean isDeadOrDying() {
        return true;
    }

    @Override
    public boolean isAlive() {
        return false;
    }

    @Override
    public void tick() {

    }

    @Override
    public void updateUsingItem(ItemStack p_143402_) { }

    @Override
    public boolean allowsListing() {
        return false;
    }
}
