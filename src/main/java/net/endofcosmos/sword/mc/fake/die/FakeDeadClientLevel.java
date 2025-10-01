package net.endofcosmos.sword.mc.fake.die;

import com.google.common.collect.Iterables;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import net.endofcosmos.sword.mc.classes.ZyLevelCallback;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class FakeDeadClientLevel extends ClientLevel {
    public FakeDeadClientLevel(ClientPacketListener p_205505_, ClientLevelData p_205506_, ResourceKey<Level> p_205507_, Holder<DimensionType> p_205508_, int p_205509_, int p_205510_, Supplier<ProfilerFiller> p_205511_, LevelRenderer p_205512_, boolean p_205513_, long p_205514_) {
        super(p_205505_, p_205506_, p_205507_, p_205508_, p_205509_, p_205510_, p_205511_, p_205512_, p_205513_, p_205514_);
    }

    @Override
    public void tick(@NotNull BooleanSupplier booleanSupplier) {
        this.players.clear();
        if (this.minecraft.player != null) {
            this.scoreboard.playerScores.clear();
            this.scoreboard.teamsByPlayer.clear();
            this.entityStorage.callbacks.onDestroyed(this.minecraft.player);
            this.entityStorage.callbacks.onTickingEnd(this.minecraft.player);
            this.entityStorage.callbacks.onTrackingEnd(this.minecraft.player);
        }
        this.partEntities.clear();
        this.scoreboard = new Scoreboard();
        this.tickingEntities.active.clear();
        this.tickingEntities.passive.clear();
        this.entityStorage.tickingChunks.clear();
        this.entityStorage.entityStorage.byId.clear();
        this.entityStorage.entityStorage.byUuid.clear();
        this.entityStorage.sectionStorage.sections.clear();
        this.entityStorage.sectionStorage.sectionIds.clear();
        this.entityStorage = new TransientEntitySectionManager(Entity.class, new ZyLevelCallback());
        this.entityStorage.entityGetter = new LevelEntityGetterAdapter(this.entityStorage.entityStorage, this.entityStorage.sectionStorage);
    }

    @Override
    public void tickEntities() {
    }

    @Override
    public boolean shouldTickDeath(@NotNull Entity entity1) {
        return true;
    }

    @Override
    public boolean hasChunk(int i, int ii) {
        return false;
    }

    @Override
    public void addPlayer(int i, @NotNull AbstractClientPlayer abstractClientPlayer) {
    }

    @Override
    public void doAnimateTick(int i, int ii, int iii, int iiii, @NotNull RandomSource randomSource, @javax.annotation.Nullable Block block, BlockPos.@NotNull MutableBlockPos mutableBlockPos) {
    }

    @Override
    public MapItemSavedData getMapData(@NotNull String string) {
        return new MapItemSavedData(0, 0, (byte) 0, false, false, false, Level.OVERWORLD);
    }

    @Override
    public void globalLevelEvent(int i, @NotNull BlockPos blockPos, int ii) {
    }

    @Override
    public void levelEvent(@javax.annotation.Nullable Player player1, int i, @NotNull BlockPos blockPos, int ii) {
    }

    @Override
    public void addParticle(@NotNull ParticleOptions particleOptions, double d, double dd, double ddd, double dddd, double ddddd, double dddddd) {
    }

    @Override
    public void addParticle(@NotNull ParticleOptions particleOptions, boolean z, double d, double dd, double ddd, double dddd, double ddddd, double dddddd) {
    }

    @Override
    public void addAlwaysVisibleParticle(@NotNull ParticleOptions particleOptions, double d, double dd, double ddd, double dddd, double ddddd, double dddddd) {
    }

    @Override
    public void addAlwaysVisibleParticle(@NotNull ParticleOptions particleOptions, boolean z, double d, double dd, double ddd, double dddd, double ddddd, double dddddd) {
    }

    @Override
    public @NotNull List<AbstractClientPlayer> players() {
        return Collections.emptyList();
    }

    @Override
    public float getSkyDarken(float f) {
        return -100000;
    }

    @Override
    public @NotNull Vec3 getSkyColor(@NotNull Vec3 vec3, float f) {
        return new Vec3(-1000.0, -1000.0, -1000.0);
    }

    @Override
    public @NotNull Vec3 getCloudColor(float f) {
        return new Vec3(0.0, 0.0, 0.0);
    }

    @Override
    public float getStarBrightness(float f) {
        return -100000;
    }

    @Override
    public int getSkyFlashTime() {
        return 0;
    }

    @Override
    public float getShade(@NotNull Direction direction, boolean b) {
        return -100000;
    }

    @Override
    public int getBlockTint(@NotNull BlockPos blockPos_, @NotNull ColorResolver colorResolver) {
        return 0;
    }

    @Override
    public int calculateBlockTint(@NotNull BlockPos blockPos, @NotNull ColorResolver colorResolver) {
        return 0;
    }

    @Override
    public @NotNull ClientLevelData getLevelData() {
        return new ClientLevelData(Difficulty.HARD, false, false);
    }

    @Override
    public @NotNull String gatherChunkSourceStats() {
        return "fuck";
    }

    @Override
    public float getShade(float normalX, float normalY, float normalZ, boolean shade) {
        return -10000;
    }

    @Override
    public @NotNull Iterable<Entity> entitiesForRendering() {
        List<Entity> now = new ArrayList<>();
        return Iterables.unmodifiableIterable(now);
    }
}
