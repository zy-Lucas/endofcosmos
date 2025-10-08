package net.endofcosmos.sword.mc.classes;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

public class ZzyLevelCallback implements LevelCallback<Entity> {

    @Override
    public void onCreated(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onDestroyed(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onTickingStart(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onTickingEnd(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onTrackingStart(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onTrackingEnd(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }

    @Override
    public void onSectionChange(Entity entity1) {
        if (!(entity1 instanceof Player)) {
            MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, Minecraft.getInstance().level));
            ServerLifecycleHooks.getCurrentServer().levels.forEach(((levelResourceKey, serverLevel) -> {
                MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity1, serverLevel));
            }));
            entity1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
        }
    }
}
