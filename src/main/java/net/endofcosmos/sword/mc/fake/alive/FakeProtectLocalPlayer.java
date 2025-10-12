package net.endofcosmos.sword.mc.fake.alive;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.stats.StatsCounter;

public class FakeProtectLocalPlayer extends LocalPlayer {

    public FakeProtectLocalPlayer(Minecraft p_108621_, ClientLevel p_108622_, ClientPacketListener p_108623_, StatsCounter p_108624_, ClientRecipeBook p_108625_, boolean p_108626_, boolean p_108627_) {
        super(p_108621_, p_108622_, p_108623_, p_108624_, p_108625_, p_108626_, p_108627_);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    public boolean shouldShowDeathScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void tickDeath() {
    }

    @Override
    public boolean isUnderWater() {
        return false;
    }

    @Override
    public boolean isAlwaysTicking() {
        return true;
    }

    @Override
    public boolean showVehicleHealth() {
        return true;
    }

    @Override
    public float getHealth() {
        return 20.0F;
    }

    @Override
    public void setHealth(float p_21154_) {
    }

    @Override
    public boolean isDeadOrDying() {
        return false;
    }

    @Override
    public boolean isAlive() {
        return true;
    }
}
