package net.endofcosmos.sword.mc.fake.alive;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityEvent;
import org.jetbrains.annotations.Nullable;

public class FakeProtectServerPlayer extends ServerPlayer {
    public FakeProtectServerPlayer(MinecraftServer p_254143_, ServerLevel p_254435_, GameProfile p_253651_) {
        super(p_254143_, p_254435_, p_253651_);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    public void tick() {
        EntityDimensions entitydimensions = this.dimensions;
        Pose pose = this.getPose();
        EntityDimensions entitydimensions1 = this.getDimensions(pose);
        EntityEvent.Size sizeEvent = ForgeEventFactory.getEntitySizeForge(this, pose, entitydimensions, entitydimensions1, this.getEyeHeight(pose, entitydimensions1));
        entitydimensions1 = sizeEvent.getNewSize();
        this.dimensions = entitydimensions1;
        this.eyeHeight = sizeEvent.getNewEyeHeight();
        this.reapplyPosition();
        super.tick();
    }

    @Override
    public void tickDeath() {
    }

    @Override
    public boolean hurt(DamageSource p_108662_, float p_108663_) {
        return false;
    }

    @Override
    public void die(DamageSource p_36152_) {
    }

    @Override
    public boolean canAttack(LivingEntity p_21171_) {
        return true;
    }

    @Override
    public boolean canSprint() {
        return true;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isFree(AABB p_20132_) {
        return true;
    }

    @Override
    public boolean isFree(double p_20230_, double p_20231_, double p_20232_) {
        return true;
    }

    @Override
    public boolean isFreezing() {
        return false;
    }

    @Override
    public boolean isFullyFrozen() {
        return false;
    }

    @Override
    public boolean isHurt() {
        return false;
    }

    @Override
    public boolean isInLava() {
        return false;
    }

    @Override
    public int getAirSupply() {
        return 200000000;
    }

    @Override
    public @Nullable Entity changeDimension(ServerLevel p_20118_) {
        return null;
    }

    @Override
    public @Nullable Entity changeDimension(ServerLevel p_9180_, ITeleporter teleporter) {
        return null;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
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
