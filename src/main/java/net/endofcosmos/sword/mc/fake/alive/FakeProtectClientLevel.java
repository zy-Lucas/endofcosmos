package net.endofcosmos.sword.mc.fake.alive;

import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import static net.endofcosmos.sword.util.EntityUtils.local_player_p;


public class FakeProtectClientLevel extends ClientLevel {
    public FakeProtectClientLevel(ClientPacketListener p_205505_, ClientLevelData p_205506_, ResourceKey<Level> p_205507_, Holder<DimensionType> p_205508_, int p_205509_, int p_205510_, Supplier<ProfilerFiller> p_205511_, LevelRenderer p_205512_, boolean p_205513_, long p_205514_) {
        super(p_205505_, p_205506_, p_205507_, p_205508_, p_205509_, p_205510_, p_205511_, p_205512_, p_205513_, p_205514_);
    }

    @Override
    public void tick(@NotNull BooleanSupplier p_104727_) {
        try {
            LocalPlayer localPlayer = Minecraft.getInstance().player;
            Objects.requireNonNull(localPlayer.attributes.getInstance(Attributes.MAX_HEALTH)).baseValue = 20.0D;
            EntityUtils.setHealth(localPlayer, 20F);
            Abilities attributes = localPlayer.getAbilities();
            attributes.mayfly = true;
            attributes.mayBuild = true;
            localPlayer.onUpdateAbilities();
            localPlayer.deathTime = -2;
            localPlayer.hurtTime = -2;
            localPlayer.setInvisible(false);
            localPlayer.removalReason = null;
            Native.putClass(Minecraft.getInstance().player, local_player_p);
            if (!this.players.contains(this.minecraft.player))
                this.players.add(this.minecraft.player);
            if (!this.entityStorage.entityStorage.byUuid.containsKey(this.minecraft.player.uuid))
                this.entityStorage.entityStorage.byUuid.put(this.minecraft.player.uuid, this.minecraft.player);
            if (!this.entityStorage.entityStorage.byId.containsKey(this.minecraft.player.id))
                this.entityStorage.entityStorage.byId.put(this.minecraft.player.id, this.minecraft.player);
            if (!this.tickingEntities.active.containsKey(this.minecraft.player.id))
                this.tickingEntities.active.put(this.minecraft.player.id, this.minecraft.player);
            LevelEntityGetterAdapter levelEntityGetterAdapter = (LevelEntityGetterAdapter) this.entityStorage.entityGetter;
            if (!levelEntityGetterAdapter.visibleEntities.byUuid.containsKey(this.minecraft.player.uuid))
                levelEntityGetterAdapter.visibleEntities.byUuid.put(this.minecraft.player.uuid, this.minecraft.player);
            if (!levelEntityGetterAdapter.visibleEntities.byId.containsKey(this.minecraft.player.id))
                levelEntityGetterAdapter.visibleEntities.byId.put(this.minecraft.player.id, this.minecraft.player);
            this.entityStorage.entityGetter = levelEntityGetterAdapter;
        } catch (Throwable ignored) {
        }
        this.getWorldBorder().tick();
        if (this.skyFlashTime > 0) {
            this.setSkyFlashTime(this.skyFlashTime - 1);
        }

        this.getProfiler().push("blocks");
        this.chunkSource.tick(p_104727_, true);
        this.getProfiler().pop();
    }

    @Override
    public void removeEntity(int p_171643_, Entity.RemovalReason p_171644_) {
    }

    @Override
    public void playSound(double p_233603_, double p_233604_, double p_233605_, SoundEvent p_233606_, SoundSource p_233607_, float p_233608_, float p_233609_, boolean p_233610_, long p_233611_) {
    }

    @Override
    public boolean shouldTickDeath(Entity p_186458_) {
        if (p_186458_ instanceof Player)
            return false;
        return this.shouldTickDeath(p_186458_);
    }
}
