package net.endofcosmos.sword.mc.fake.die;

import net.endofcosmos.sword.mc.classes.ZyLevelCallback;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;

public class FakeDeadServerLevel extends ServerLevel {
    public FakeDeadServerLevel(MinecraftServer p_214999_, Executor p_215000_, LevelStorageSource.LevelStorageAccess p_215001_, ServerLevelData p_215002_, ResourceKey<Level> p_215003_, LevelStem p_215004_, ChunkProgressListener p_215005_, boolean p_215006_, long p_215007_, List<CustomSpawner> p_215008_, boolean p_215009_, @Nullable RandomSequences p_288977_) {
        super(p_214999_, p_215000_, p_215001_, p_215002_, p_215003_, p_215004_, p_215005_, p_215006_, p_215007_, p_215008_, p_215009_, p_288977_);
    }

    @Override
    public void tick(BooleanSupplier p_8794_) {
        this.players.clear();
        this.dragonParts.clear();
        this.navigatingMobs.clear();
        try {
            this.chunkSource.close();
        } catch (IOException ignored) {
        }
        try {
            this.chunkSource.chunkMap.close();
        } catch (IOException ignored) {
        }
        Arrays.fill(this.chunkSource.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
        Arrays.fill(this.chunkSource.lastChunkStatus, (Object)null);
        Arrays.fill(this.chunkSource.lastChunk, (Object)null);
        this.chunkSource.chunkMap.entityMap.clear();
        this.entityTickList.active.clear();
        this.entityManager.knownUuids.clear();
        this.entityManager.visibleEntityStorage.byId.clear();
        this.entityManager.visibleEntityStorage.byUuid.clear();
        this.entityManager.sectionStorage.sections.clear();
        this.entityManager.sectionStorage.sectionIds.clear();
        this.entityManager.entityGetter = new LevelEntityGetterAdapter(this.entityManager.visibleEntityStorage, this.entityManager.sectionStorage);
    }

    @Override
    public boolean shouldTickBlocksAt(long p_184059_) {
        return false;
    }

    @Override
    public void tickTime() {
    }
}
