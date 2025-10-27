package net.endofcosmos.sword.mc.fake.alive;

import net.endofcosmos.sword.mc.classes.MyClientEntityInLevelCallback;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityEvent;
import org.jetbrains.annotations.Nullable;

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
