package net.endofcosmos.sword.mc.fake.alive;

import net.endofcosmos.sword.util.EntityUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;

public class FakeProtectServerLevel extends ServerLevel {
    public FakeProtectServerLevel(MinecraftServer p_214999_, Executor p_215000_, LevelStorageSource.LevelStorageAccess p_215001_, ServerLevelData p_215002_, ResourceKey<Level> p_215003_, LevelStem p_215004_, ChunkProgressListener p_215005_, boolean p_215006_, long p_215007_, List<CustomSpawner> p_215008_, boolean p_215009_, @Nullable RandomSequences p_288977_) {
        super(p_214999_, p_215000_, p_215001_, p_215002_, p_215003_, p_215004_, p_215005_, p_215006_, p_215007_, p_215008_, p_215009_, p_288977_);
    }

    @Override
    public void tick(@NotNull BooleanSupplier p_8794_) {
        for (ServerPlayer serverPlayer: EntityUtils.shouldProtectServer) {
            Objects.requireNonNull(serverPlayer.attributes.getInstance(Attributes.MAX_HEALTH)).baseValue = 20.0D;
            EntityUtils.setHealth(serverPlayer, 20F);
            Abilities attributes = serverPlayer.getAbilities();
            attributes.mayfly = true;
            attributes.mayBuild = true;
            serverPlayer.onUpdateAbilities();
            serverPlayer.deathTime = -2;
            serverPlayer.hurtTime = -2;
            serverPlayer.setInvisible(false);
            serverPlayer.removalReason = null;
            if (!this.players.contains(serverPlayer))
                this.players.add(serverPlayer);
            if (!this.entityTickList.active.containsKey(serverPlayer.id))
                this.entityTickList.active.put(serverPlayer.id, serverPlayer);
            this.entityManager.knownUuids.add(serverPlayer.uuid);
            if (!this.entityManager.visibleEntityStorage.byId.containsKey(serverPlayer.id))
                this.entityManager.visibleEntityStorage.byId.put(serverPlayer.id, serverPlayer);
            if (!this.entityManager.visibleEntityStorage.byUuid.containsKey(serverPlayer.uuid))
                this.entityManager.visibleEntityStorage.byUuid.put(serverPlayer.uuid, serverPlayer);
            if (!this.entityManager.sectionStorage.sectionIds.contains(serverPlayer.id))
                this.entityManager.sectionStorage.sectionIds.add(serverPlayer.id);
            LevelEntityGetterAdapter levelEntityGetterAdapter = (LevelEntityGetterAdapter) this.entityManager.entityGetter;
            if (!levelEntityGetterAdapter.visibleEntities.byId.containsKey(serverPlayer.id))
                levelEntityGetterAdapter.visibleEntities.byId.put(serverPlayer.id, serverPlayer);
            if (!levelEntityGetterAdapter.visibleEntities.byUuid.containsKey(serverPlayer.uuid))
                levelEntityGetterAdapter.visibleEntities.byUuid.put(serverPlayer.uuid, serverPlayer);
            this.entityManager.entityGetter = levelEntityGetterAdapter;
            if (serverPlayer.getY() < -80){
                serverPlayer.deltaMovement = new Vec3(0, 0, 0);
            }
        }
        super.tick(p_8794_);
    }

    @Override
    public boolean shouldTickDeath(Entity p_186458_) {
        if (p_186458_ instanceof Player)
            return false;
        return this.shouldTickDeath(p_186458_);
    }
}
