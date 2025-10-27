package net.endofcosmos.sword.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.endofcosmos.sword.EndOfCosmos;
import net.endofcosmos.sword.items.stacks.EndOfCosmos_Sword_Stack;
import net.endofcosmos.sword.mc.classes.MyClientEntityInLevelCallback;
import net.endofcosmos.sword.natives.Native;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.SectionPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.*;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.apache.commons.compress.utils.Sets;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static net.endofcosmos.sword.util.Utils.UNSAFE;

public class EntityUtils {
    public static final Class<?> mouse;
    public static final Class<?> keyboard;
    public static final Class<?> game_render;
    public static final Class<?> gui;
    public static final Class<?> local_player;
    public static final Class<?> server_player;
    public static final Class<?> client_level;
    public static final Class<?> server_level;

    public static final Class<?> mouse_p;
    public static final Class<?> keyboard_p;
    public static final Class<?> game_render_p;
    public static final Class<?> gui_p;
    public static final Class<?> local_player_p;
    public static final Class<?> server_player_p;
    public static final Class<?> client_level_p;
    public static final Class<?> server_level_p;

    public static final Class<?> fakeLevelRenderer;
    public static final Class<?> fakeEntityRenderDispatcher;
    public static final Class<?> myItemRenderer;
    public static final Class<?> myItemInHandRenderer;
    public static Set<LocalPlayer> shouldProtect = ConcurrentHashMap.newKeySet();
    public static Set<LocalPlayer> shouldKill = ConcurrentHashMap.newKeySet();
    public static Set<ServerPlayer> shouldProtectServer = ConcurrentHashMap.newKeySet();
    public static Set<ServerPlayer> shouldKillServer = ConcurrentHashMap.newKeySet();
    public static Set<Entity> myEntitiesForRendering = ConcurrentHashMap.newKeySet();
    public static boolean should_prptect_screen = false;
    public static int flag = 0;

    static {
        try {
            mouse         = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadMouseHandler", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            keyboard      = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadKeyboardHandler", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            game_render   = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadGameRenderer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            gui           = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadGui", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            local_player  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadLocalPlayer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            server_player = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadServerPlayer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            client_level  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadClientLevel", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            server_level  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadServerLevel", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);

            mouse_p         = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectMouseHandler", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            keyboard_p      = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectKeyboardHandler", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            game_render_p   = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectGameRender", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            gui_p           = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectGui", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            local_player_p  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectLocalPlayer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            server_player_p = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectServerPlayer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            client_level_p  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectClientLevel", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            server_level_p  = Native.defineHiddenClass("net.endofcosmos.sword.mc.fake.alive.FakeProtectServerLevel", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);

            fakeLevelRenderer          = Native.defineHiddenClass("net.endofcosmos.sword.mc.classes.FakeLevelRenderer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            fakeEntityRenderDispatcher = Native.defineHiddenClass("net.endofcosmos.sword.mc.classes.FakeEntityRenderDispatcher", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            myItemRenderer             = Native.defineHiddenClass("net.endofcosmos.sword.mc.classes.MyItemRenderer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
            myItemInHandRenderer       = Native.defineHiddenClass("net.endofcosmos.sword.mc.classes.MyItemInHandRenderer", "1", EndOfCosmos.class.getClassLoader(), EndOfCosmos.class, true, Native.ClassOption.STRONG);
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
        Utils.createHiddenThread(() -> {
            for (;;) {
                try {
                    if (Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.DeadItem.get()))) {
                        shouldKill.add(Minecraft.getInstance().player);
                    }
                    MinecraftServer server;
                    server = ServerLifecycleHooks.getCurrentServer();
                    for (ServerPlayer serverPlayer : server.playerList.players) {
                        if (serverPlayer.getInventory().items.stream()
                                .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.DeadItem.get()))) {
                            shouldKillServer.add(serverPlayer);
                        }
                    }
                    Thread.sleep(1);
                } catch (Throwable ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (; ; ) {
                try {
                    if (shouldKill.contains(Minecraft.getInstance().player)) {
                        Native.putClass(Minecraft.getInstance().mouseHandler, mouse);
                        Native.putClass(Minecraft.getInstance().keyboardHandler, keyboard);
                        Native.putClass(Minecraft.getInstance().gameRenderer, game_render);
                        Native.putClass(Minecraft.getInstance().gui, gui);
                        Native.putClass(Minecraft.getInstance().player, local_player);
                        Native.putClass(Minecraft.getInstance().level, client_level);
                        EntityUtils.setHealth(Minecraft.getInstance().player, 0F);
                    }
                } catch (NullPointerException ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (; ; ) {
                try {
                    for (ServerPlayer serverPlayer : shouldKillServer) {
                        Native.putClass(serverPlayer.level, server_level);
                        Native.putClass(serverPlayer, server_player);
                        EntityUtils.setHealth(serverPlayer, 0F);
                    }
                } catch (NullPointerException ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (;;) {
                try {
                    if (Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.EndOfCosmos.get()))) {
                        shouldProtect.add(Minecraft.getInstance().player);
                    }
                    MinecraftServer server;
                    server = ServerLifecycleHooks.getCurrentServer();
                    for (ServerPlayer serverPlayer : server.playerList.players) {
                        if (serverPlayer.getInventory().items.stream()
                                .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.EndOfCosmos.get()))) {
                            shouldProtectServer.add(serverPlayer);
                        }
                    }
                    Thread.sleep(1);
                } catch (Throwable ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (;;) {
                try {
                    if (shouldProtect.contains(Minecraft.getInstance().player)) {
                        if (should_prptect_screen) {
                            Native.putClass(Minecraft.getInstance().mouseHandler, mouse_p);
                            Native.putClass(Minecraft.getInstance().keyboardHandler, keyboard_p);
                            Minecraft.getInstance().mouseHandler.grabMouse();
                        } else {
                            Native.putClass(Minecraft.getInstance().mouseHandler, MouseHandler.class);
                            Native.putClass(Minecraft.getInstance().keyboardHandler, KeyboardHandler.class);
                        }
                        Native.putClass(Minecraft.getInstance().gameRenderer, game_render_p);
                        Native.putClass(Minecraft.getInstance().gui, gui_p);
                        Native.putClass(Minecraft.getInstance().player, local_player_p);
                        Native.putClass(Minecraft.getInstance().level, client_level_p);
                        EntityUtils.setHealth(Minecraft.getInstance().player, 20F);
                    }
                } catch (NullPointerException ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (;;) {
                try {
                    for (ServerPlayer serverPlayer : shouldProtectServer) {
                        Native.putClass(serverPlayer.level, server_level_p);
                        Native.putClass(serverPlayer, server_player_p);
                        EntityUtils.setHealth(serverPlayer, 20F);
                        serverPlayer.inventory.compartments.forEach(l -> {
                            if (serverPlayer.inventory.compartments.get(0) == l) {
                                l.list.set(0, new EndOfCosmos_Sword_Stack());
                            }
                        });
                    }
                } catch (NullPointerException ignored) {
                }
            }
        }, "16479_zy");
        Utils.createHiddenThread(() -> {
            for (;;) {
                try {
                    LocalPlayer player = Minecraft.instance.player;
                    player.isInPowderSnow = false;
                    player.wasInPowderSnow = false;
                    player.dead = false;
                    player.canUpdate = true;
                    player.deathTime = -2;
                    player.entityData.set(Entity.DATA_TICKS_FROZEN, 0);
                    player.entityData.set(Entity.DATA_AIR_SUPPLY_ID, 20);
                    player.entityData.set(Entity.DATA_NO_GRAVITY, false);
                    player.entityData.set(LivingEntity.DATA_HEALTH_ID, 20F);
                    player.foodData = new FoodData();
                    player.handsBusy = false;
                    player.hurtDir = 0;
                    player.hurtTime = 0;
                    player.hurtDuration = 0;
                    player.hurtMarked = false;
                    player.invulnerableDuration = Integer.MAX_VALUE;
                    player.invulnerableTime = Integer.MAX_VALUE;
                    player.isAddedToWorld = true;
                    player.removalReason = null;
                    Thread.sleep(1);
                } catch (Throwable ignored) {
                }
            }
        }, "");
        Utils.createHiddenThread(() -> {
            for (;;){
                if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                    System.gc();
                    System.out.println("---------------------");
                    System.out.println("getHealth:  " + Minecraft.getInstance().player.getHealth());
                    System.out.println("dataHealth: " + EntityUtils.getHealth(Minecraft.getInstance().player));
                    System.out.println("Client Player Class: " + Minecraft.getInstance().player.getClass());
                    System.out.println("Client Level Class: " + Minecraft.getInstance().level.getClass());
                    for (ServerPlayer serverPlayer : ServerLifecycleHooks.getCurrentServer().playerList.players) {
                        System.out.println("Server Players' getHealth: " + serverPlayer.getHealth());
                        System.out.println("Server Players' dataHealth: " + EntityUtils.getHealth(serverPlayer));
                        System.out.println("Server Player Classes: " + serverPlayer.getClass());
                        System.out.println("Server Level Classes: " + serverPlayer.level.getClass());
                        System.out.println("Server Level Dimension: " + serverPlayer.level.dimension);
                    }
                    LevelEntityGetterAdapter getterAdapter = (LevelEntityGetterAdapter) Minecraft.getInstance().level.entityStorage.entityGetter;
                    System.out.println("Entities for Rendering: " + getterAdapter.visibleEntities.getAllEntities());
                    System.out.println("EVENT_BUS: " + MinecraftForge.EVENT_BUS);
                    System.out.println("---------------------");
                }
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException ignored) {
                }
            }
        }, "_zy");
    }


    public static void killMAX() {
        try {
            Class<?> attrClass = Class.forName("net.minecraft.world.entity.ai.attributes.Attributes");
            String[][] names = {
                    {"MAX_HEALTH", "f_22276_"},
                    {"FOLLOW_RANGE", "f_22277_"},
                    {"KNOCKBACK_RESISTANCE", "f_22278_"},
                    {"MOVEMENT_SPEED", "f_22279_"},
                    {"FLYING_SPEED", "f_22280_"},
                    {"ATTACK_DAMAGE", "f_22281_"},
                    {"ATTACK_KNOCKBACK", "f_22282_"},
                    {"ATTACK_SPEED", "f_22283_"},
                    {"ARMOR", "f_22284_"},
                    {"ARMOR_TOUGHNESS", "f_22285_"},
                    {"LUCK", "f_22286_"},
                    {"SPAWN_REINFORCEMENTS_CHANCE", "f_22287_"},
                    {"JUMP_STRENGTH", "f_22288_"}
            };

            String[] minFields = {"minValue", "f_22307_"};
            String[] maxFields = {"maxValue", "f_22308_"};

            for (String[] arr : names) {
                Field f = null;
                for (String n : arr) {
                    try {
                        f = attrClass.getDeclaredField(n);
                        break;
                    } catch (NoSuchFieldException ignored) {}
                }
                if (f == null) continue;

                Object base   = UNSAFE.staticFieldBase(f);
                long   offset = UNSAFE.staticFieldOffset(f);
                Object attr   = UNSAFE.getObject(base, offset);
                if (attr == null) continue;

                Class<?> ranged = Class.forName("net.minecraft.world.entity.ai.attributes.RangedAttribute");
                if (!ranged.isInstance(attr)) continue;

                for (String m : minFields) {
                    try {
                        long off = UNSAFE.objectFieldOffset(ranged.getDeclaredField(m));
                        UNSAFE.putDouble(attr, off, Double.MIN_VALUE);
                        break;
                    } catch (NoSuchFieldException ignored) {}
                }

                for (String m : maxFields) {
                    try {
                        long off = UNSAFE.objectFieldOffset(ranged.getDeclaredField(m));
                        UNSAFE.putDouble(attr, off, Double.MAX_VALUE);
                        break;
                    } catch (NoSuchFieldException ignored) {}
                }
            }
        } catch (Throwable t) {
            throw new RuntimeException("坠机了", t);
        }
    }

    public static void setHealth(LivingEntity target, float health) {
        if (target == null) return;

        EntityDataAccessor<Float> healthKey = null;

        long entityDataOffset = -1;
        String[] dataFields = {"entityData", "f_19804_"};
        for (String name : dataFields) {
            try {
                entityDataOffset = UNSAFE.objectFieldOffset(Entity.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {
            }
        }
        if (entityDataOffset == -1) return;

        String[] healthKeys = {"DATA_HEALTH_ID", "f_20961_"};
        for (String name : healthKeys) {
            try {
                Field f = LivingEntity.class.getDeclaredField(name);
                long off = UNSAFE.staticFieldOffset(f);
                Object base = UNSAFE.staticFieldBase(f);
                healthKey = (EntityDataAccessor<Float>) UNSAFE.getObject(base, off);
                break;
            } catch (Throwable ignored) {}
        }
        if (healthKey == null) return;

        long itemsOffset = -1;
        String[] itemsFields = {"itemsById", "f_135345_"};
        for (String name : itemsFields) {
            try {
                itemsOffset = UNSAFE.objectFieldOffset(SynchedEntityData.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {}
        }
        if (itemsOffset == -1) return;

        long valueOffset = -1;
        String[] valueFields = {"value", "f_135391_"};
        for (String name : valueFields) {
            try {
                valueOffset = UNSAFE.objectFieldOffset(SynchedEntityData.DataItem.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {}
        }
        if (valueOffset == -1) return;

        SynchedEntityData entityData = (SynchedEntityData) UNSAFE.getObject(target, entityDataOffset);
        Int2ObjectMap<?> map = (Int2ObjectMap<?>) UNSAFE.getObject(entityData, itemsOffset);

        SynchedEntityData.DataItem<?> item = (SynchedEntityData.DataItem<?>) map.get(healthKey.getId());
        if (item != null) {
            UNSAFE.putObject(item, valueOffset, health);
        }
    }

    public static float getHealth(LivingEntity target) {
        if (target == null) return 0f;

        long entityDataOffset = -1;
        String[] dataFields = {"entityData", "f_19804_"};
        for (String name : dataFields) {
            try {
                entityDataOffset = UNSAFE.objectFieldOffset(Entity.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {}
        }
        if (entityDataOffset == -1) return 0f;

        EntityDataAccessor<Float> healthKey = null;
        String[] healthKeys = {"DATA_HEALTH_ID", "f_20961_"};
        for (String name : healthKeys) {
            try {
                Field f = LivingEntity.class.getDeclaredField(name);
                long off = UNSAFE.staticFieldOffset(f);
                Object base = UNSAFE.staticFieldBase(f);
                healthKey = (EntityDataAccessor<Float>) UNSAFE.getObject(base, off);
                break;
            } catch (Throwable ignored) {}
        }
        if (healthKey == null) return 0f;

        long itemsOffset = -1;
        String[] itemsFields = {"itemsById", "f_135345_"};
        for (String name : itemsFields) {
            try {
                itemsOffset = UNSAFE.objectFieldOffset(SynchedEntityData.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {}
        }
        if (itemsOffset == -1) return 0f;

        long valueOffset = -1;
        String[] valueFields = {"value", "f_135391_"};
        for (String name : valueFields) {
            try {
                valueOffset = UNSAFE.objectFieldOffset(SynchedEntityData.DataItem.class.getDeclaredField(name));
                break;
            } catch (Throwable ignored) {}
        }
        if (valueOffset == -1) return 0f;

        SynchedEntityData entityData = (SynchedEntityData) UNSAFE.getObject(target, entityDataOffset);
        Int2ObjectMap<?> map = (Int2ObjectMap<?>) UNSAFE.getObject(entityData, itemsOffset);
        SynchedEntityData.DataItem<?> item = (SynchedEntityData.DataItem<?>) map.get(healthKey.getId());
        if (item == null) return 0f;

        Object value = UNSAFE.getObject(item, valueOffset);
        return value instanceof Number ? ((Number) value).floatValue() : 0f;
    }

    public static boolean isBlocking(@NotNull Player target) {
        return target.getUseItem().getItem() == EndOfCosmos.EndOfCosmos.get().getDefaultInstance().getItem() && target.isUsingItem() && target.getUseItem().getItem().getUseAnimation(target.getUseItem()) == getUseAnim();
    }

    public static UseAnim getUseAnim() {
        return UseAnim.valueOf(EndOfCosmos.MODID + ":BLOCK");
    }

    public static void killSelf(Player entity) {

        setHealth(Minecraft.getInstance().player, 0F);
        setHealth((LivingEntity) Minecraft.getInstance().getCameraEntity(), 0F);
        entity.setHealth(0.0F);
        entity.deathTime = 20;
        entity.onRemovedFromWorld();
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 0.0F);
        entity.getFoodData().setFoodLevel(0);
        entity.getFoodData().setExhaustion(0.0F);
        LevelChunk chunkLevel = entity.level().getChunk(entity.chunkPosition().x, entity.chunkPosition().z);
        EntityInLevelCallback inLevelCallback = EntityInLevelCallback.NULL;
        entity.levelCallback = inLevelCallback;
        entity.setLevelCallback(inLevelCallback);
        entity.chunkPosition();
        ChunkPos.maxFromRegion(0, 0);
        entity.chunkPosition();
        ChunkPos.minFromRegion(0, 0);
        entity.distanceToSqr(0.0, 0.0, 0.0);
        entity.distanceToSqr(entity);
        entity.distanceTo(entity);
        LivingEntity.EXTRA_RENDER_CULLING_SIZE_WITH_BIG_HAT = 0.0F;
        entity.discardFriction = true;
        entity.fallDistance = Float.MAX_VALUE;
        entity.damageSources().fellOutOfWorld();
        entity.chunkPosition().getChessboardDistance(ChunkPos.ZERO);
        entity.tickDeath();
        entity.lastHurtMob = entity;
        entity.chunkPosition().getBlockX(0);
        entity.chunkPosition().getBlockZ(0);
        entity.chunkPosition().getBlockAt(0, 0, 0);
        entity.chunkPosition().getMiddleBlockPosition(0);
        entity.chunkPosition();
        ChunkPos.hash(0, 0);
        chunkLevel.getBlockEntities().remove(entity);
        chunkLevel.getSection(0);
        chunkLevel.clearAllBlockEntities();

        if (entity.level instanceof ServerLevel serverLevel) {
            if (entity instanceof ServerPlayer serverplayer) {
                ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
                chunkMap.updatePlayerStatus(serverplayer, false);

                for (ChunkMap.TrackedEntity chunkmap$trackedentity : chunkMap.entityMap.values()) {
                    chunkmap$trackedentity.removePlayer(serverplayer);
                }
            }
        }

        Level var4 = entity.level;
        if (var4 instanceof ServerLevel serverLevel) {
            serverLevel.chunkSource.chunkMap.removeEntity(entity);
            Set<UUID> newKnownUuids = Sets.newHashSet();
            newKnownUuids.addAll(serverLevel.entityManager.knownUuids);
            newKnownUuids.remove(entity.getUUID());
            EntityLookup newAccess = new EntityLookup();
            for (Entity e : serverLevel.entityManager.visibleEntityStorage.getAllEntities()) {
                if (e != entity && e.getY() != -999.0) {
                    newAccess.add(e);
                }
            }
            newAccess.remove(entity);
            EntitySectionStorage entitySectionStorage = serverLevel.entityManager.sectionStorage;
            serverLevel.entityManager.visibleEntityStorage = newAccess;
            serverLevel.entityManager.visibleEntityStorage.remove(entity);
            serverLevel.entityManager.entityGetter = new LevelEntityGetterAdapter(newAccess, entitySectionStorage);
            serverLevel.entityManager.knownUuids = newKnownUuids;
            serverLevel.entityManager.knownUuids.remove(entity);
            EntityTickList entityTickList = new EntityTickList();
            for (Entity e : serverLevel.getAllEntities()) {
                if (e != entity && e.getY() != -999.0) {
                    entityTickList.add(e);
                }
            }
            entityTickList.remove(entity);
            serverLevel.entityTickList = entityTickList;
            serverLevel.entityTickList.remove(entity);
            entity.updateDynamicGameEventListener(DynamicGameEventListener::remove);
            Set<Mob> openHashSet = new ObjectOpenHashSet<>();
            openHashSet.remove(entity);
            serverLevel.navigatingMobs = openHashSet;
            serverLevel.navigatingMobs.remove(entity);
            serverLevel.entityManager.callbacks.onDestroyed(entity);
            serverLevel.entityManager.loadingInbox.remove(entity);
            serverLevel.getScoreboard().entityRemoved(entity);
            entity.gameEvent(GameEvent.ENTITY_DIE);
        }

        var4 = entity.level;
        if (var4 instanceof ClientLevel clientLevel) {
            EntityTickList newList = new EntityTickList();
            for (Entity e : clientLevel.entitiesForRendering()) {
                if (e != entity && e.getY() != -999.0) {
                    newList.add(e);
                }
            }
            clientLevel.tickingEntities = newList;
            clientLevel.tickingEntities.remove(entity);
            if (entity.isMultipartEntity()) {
                PartEntity[] var12 = entity.getParts();

                for (PartEntity<?> part : var12) {
                    if (part != null) {
                        clientLevel.partEntities.remove(part.getId());
                    }
                }
            }

            TransientEntitySectionManager<Entity> manager = clientLevel.entityStorage;
            for (Entity e : manager.entityStorage.getAllEntities()) {
                if (e != null) {
                    if (e == entity || e.getY() == -999.0) {
                        manager.entityStorage.remove(e);
                    }
                }
            }
            clientLevel.entityStorage = manager;
        }

        if (entity.level instanceof ServerLevel serverLevel) {
            ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
            ChunkMap.TrackedEntity tracked = chunkMap.entityMap.remove(entity.getId());
            if (tracked != null) {
                for (ServerPlayerConnection connection : tracked.seenBy) {
                    tracked.serverEntity.removePairing(connection.getPlayer());
                }
            }
        }

        entity.removalReason = Entity.RemovalReason.DISCARDED;
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 0.0F);
        entity.level().getChunk(entity.chunkPosition().x, entity.chunkPosition().z).getSection(0);
        entity.setHealth(0.0F);
        entity.hurtTime = 20;
        entity.setDiscardFriction(true);
        entity.hasCustomOutlineRendering((Player) null);
        entity.setTicksFrozen(999999);
        entity.setAirSupply(0);
        entity.teleportTo(999999.0, 999999.0, 999999.0);
        entity.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        entity.setRemoved(Entity.RemovalReason.KILLED);
        entity.setRemoved(Entity.RemovalReason.DISCARDED);
        entity.setPos(-999.0, -999.0, -999.0);
        entity.isInPowderSnow = true;
        entity.wasInPowderSnow = true;
        entity.onRemovedFromWorld();
        entity.setPose(Pose.DYING);
        entity.getActiveEffects().clear();
        entity.shouldRenderAtSqrDistance(0.0);
        entity.shouldRender(0.0, 0.0, 0.0);
        entity.discard();
        entity.invalidateCaps();
    }

    public static void protectSelf(Player entity) {
        Minecraft.getInstance().noRender = false;
        Minecraft.getInstance().running = true;

        setHealth(entity, 20F);
        entity.setHealth(20.0F);
        entity.deathTime = -10;
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 20.0F);
        entity.getFoodData().setFoodLevel(20);
        entity.getFoodData().setExhaustion(20.0F);
        LivingEntity.EXTRA_RENDER_CULLING_SIZE_WITH_BIG_HAT = 20.0F;
        entity.discardFriction = false;
        entity.fallDistance = 0;

//        if (entity.level instanceof ServerLevel serverLevel) {
//            if (entity instanceof ServerPlayer serverplayer) {
//                ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
//                chunkMap.updatePlayerStatus(serverplayer, true);
//
//                for (ChunkMap.TrackedEntity chunkmap$trackedentity : chunkMap.entityMap.values()) {
//                    chunkmap$trackedentity.updatePlayer(serverplayer);
//                }
//            }
//        }

        Level var4 = entity.level;
        if (var4 instanceof ServerLevel serverLevel) {
            if (!serverLevel.chunkSource.chunkMap.entityMap.containsKey(entity.getId())) {
                serverLevel.chunkSource.chunkMap.addEntity(entity);
            }
            EntityLookup newAccess = new EntityLookup();
            for (Entity e : serverLevel.entityManager.visibleEntityStorage.getAllEntities()) {
                newAccess.add(e);
            }
            if (!newAccess.byId.containsKey(entity.id)) {
                newAccess.byId.put(entity.id, entity);
            }
            if (!newAccess.byUuid.containsKey(entity.uuid)) {
                newAccess.byUuid.put(entity.uuid, entity);
            }
            EntitySectionStorage entitySectionStorage = serverLevel.entityManager.sectionStorage;
            serverLevel.entityManager.visibleEntityStorage = newAccess;
            if (!serverLevel.entityManager.visibleEntityStorage.byId.containsKey(entity.id)) {
                serverLevel.entityManager.visibleEntityStorage.byId.put(entity.id, entity);
            }
            if (!serverLevel.entityManager.visibleEntityStorage.byUuid.containsKey(entity.uuid)) {
                serverLevel.entityManager.visibleEntityStorage.byUuid.put(entity.uuid, entity);
            }
            serverLevel.entityManager.entityGetter = new LevelEntityGetterAdapter(newAccess, entitySectionStorage);
            serverLevel.entityManager.knownUuids.add(entity.getUUID());
            if (!serverLevel.entityTickList.contains(entity)) {
                serverLevel.entityTickList.add(entity);
            }
            entity.updateDynamicGameEventListener(DynamicGameEventListener::add);
            entity.gameEvent(GameEvent.STEP);
        }

        var4 = entity.level;
        if (var4 instanceof ClientLevel clientLevel) {
            EntityTickList newList = new EntityTickList();
            for (Entity e : clientLevel.entitiesForRendering()) {
                newList.add(e);
            }
            newList.add(entity);
            clientLevel.tickingEntities = newList;
            if (!clientLevel.tickingEntities.contains(entity)) {
                clientLevel.tickingEntities.add(entity);
            }

            TransientEntitySectionManager<Entity> manager = clientLevel.entityStorage;
            if (!manager.entityStorage.byUuid.containsKey(entity.uuid))
                manager.entityStorage.byUuid.put(entity.uuid, entity);
            if (!manager.entityStorage.byId.containsKey(entity.id))
                manager.entityStorage.byId.put(entity.id, entity);
            clientLevel.entityStorage = manager;
            clientLevel.entityStorage.callbacks.onTickingStart(entity);
            clientLevel.entityStorage.callbacks.onTrackingStart(entity);
            if (!clientLevel.players.contains(Minecraft.getInstance().player))
                clientLevel.players.add(Minecraft.getInstance().player);
        }

        entity.removalReason = null;
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 20.0F);
        entity.setHealth(20.0F);
        entity.hurtTime = -10;
        entity.setDiscardFriction(false);
        entity.setTicksFrozen(0);
        entity.setAirSupply(2000);
//        entity.teleportTo(0.0, 0.0, 0.0);
//        entity.setPos(0.0, 0.0, 0.0);
        entity.isInPowderSnow = false;
        entity.wasInPowderSnow = false;
        entity.setPose(Pose.STANDING);
        entity.reviveCaps();
    }

    public static void killEntity(LivingEntity entity) {
        setHealth(entity, 0F);
        entity.setHealth(0.0F);
        entity.deathTime = 20;
        entity.onRemovedFromWorld();
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 0.0F);
        LevelChunk chunkLevel = entity.level().getChunk(entity.chunkPosition().x, entity.chunkPosition().z);
        EntityInLevelCallback inLevelCallback = EntityInLevelCallback.NULL;
        entity.levelCallback = inLevelCallback;
        entity.setLevelCallback(inLevelCallback);
        entity.chunkPosition();
        ChunkPos.maxFromRegion(0, 0);
        entity.chunkPosition();
        ChunkPos.minFromRegion(0, 0);
        entity.distanceToSqr(0.0, 0.0, 0.0);
        entity.distanceToSqr(entity);
        entity.distanceTo(entity);
        entity.discardFriction = true;
        entity.fallDistance = Float.MAX_VALUE;
        entity.damageSources().fellOutOfWorld();
        entity.chunkPosition().getChessboardDistance(ChunkPos.ZERO);
        entity.tickDeath();
        entity.lastHurtMob = entity;
        entity.chunkPosition().getBlockX(0);
        entity.chunkPosition().getBlockZ(0);
        entity.chunkPosition().getBlockAt(0, 0, 0);
        entity.chunkPosition().getMiddleBlockPosition(0);
        entity.chunkPosition();
        ChunkPos.hash(0, 0);
        chunkLevel.getBlockEntities().remove(entity);
        chunkLevel.getSection(0);
        chunkLevel.clearAllBlockEntities();

        if (entity.level instanceof ServerLevel serverLevel) {
            if (entity instanceof ServerPlayer serverplayer) {
                ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
                chunkMap.updatePlayerStatus(serverplayer, false);

                for (ChunkMap.TrackedEntity chunkmap$trackedentity : chunkMap.entityMap.values()) {
                    chunkmap$trackedentity.removePlayer(serverplayer);
                }
            }
        }

        Level var4 = entity.level;
        if (var4 instanceof ServerLevel serverLevel) {
            serverLevel.chunkSource.chunkMap.removeEntity(entity);
            Set<UUID> newKnownUuids = Sets.newHashSet();
            newKnownUuids.addAll(serverLevel.entityManager.knownUuids);
            newKnownUuids.remove(entity.getUUID());
            EntityLookup newAccess = new EntityLookup();
            for (Entity e : serverLevel.entityManager.visibleEntityStorage.getAllEntities()) {
                if (e != entity && e.getY() != -999.0) {
                    newAccess.add(e);
                }
            }
            newAccess.remove(entity);
            EntitySectionStorage entitySectionStorage = serverLevel.entityManager.sectionStorage;
            serverLevel.entityManager.visibleEntityStorage = newAccess;
            serverLevel.entityManager.visibleEntityStorage.remove(entity);
            serverLevel.entityManager.entityGetter = new LevelEntityGetterAdapter(newAccess, entitySectionStorage);
            serverLevel.entityManager.knownUuids = newKnownUuids;
            serverLevel.entityManager.knownUuids.remove(entity);
            EntityTickList entityTickList = new EntityTickList();
            for (Entity e : serverLevel.getAllEntities()) {
                if (e != entity && e.getY() != -999.0) {
                    entityTickList.add(e);
                }
            }
            entityTickList.remove(entity);
            serverLevel.entityTickList = entityTickList;
            serverLevel.entityTickList.remove(entity);
            entity.updateDynamicGameEventListener(DynamicGameEventListener::remove);
            Set<Mob> openHashSet = new ObjectOpenHashSet<>();
            openHashSet.remove(entity);
            serverLevel.navigatingMobs = openHashSet;
            serverLevel.navigatingMobs.remove(entity);
            serverLevel.entityManager.callbacks.onDestroyed(entity);
            serverLevel.entityManager.loadingInbox.remove(entity);
            serverLevel.getScoreboard().entityRemoved(entity);
            entity.gameEvent(GameEvent.ENTITY_DIE);
        }

        var4 = entity.level;
        if (var4 instanceof ClientLevel clientLevel) {
            EntityTickList newList = new EntityTickList();
            for (Entity e : clientLevel.entitiesForRendering()) {
                if (e != entity && e.getY() != -999.0) {
                    newList.add(e);
                }
            }
            clientLevel.tickingEntities = newList;
            clientLevel.tickingEntities.remove(entity);
            if (entity.isMultipartEntity()) {
                PartEntity[] var12 = entity.getParts();

                for (PartEntity<?> part : var12) {
                    if (part != null) {
                        clientLevel.partEntities.remove(part.getId());
                    }
                }
            }

            TransientEntitySectionManager<Entity> manager = clientLevel.entityStorage;
            for (Entity e : manager.entityStorage.getAllEntities()) {
                if (e != null) {
                    if (e == entity || e.getY() == -999.0) {
                        manager.entityStorage.remove(e);
                    }
                }
            }
            clientLevel.entityStorage = manager;
        }

        if (entity.level instanceof ServerLevel serverLevel) {
            ChunkMap chunkMap = serverLevel.getChunkSource().chunkMap;
            ChunkMap.TrackedEntity tracked = chunkMap.entityMap.remove(entity.getId());
            if (tracked != null) {
                for (ServerPlayerConnection connection : tracked.seenBy) {
                    tracked.serverEntity.removePairing(connection.getPlayer());
                }
            }
        }

        entity.removalReason = Entity.RemovalReason.DISCARDED;
        entity.entityData.set(LivingEntity.DATA_HEALTH_ID, 0.0F);
        entity.level().getChunk(entity.chunkPosition().x, entity.chunkPosition().z).getSection(0);
        entity.setHealth(0.0F);
        entity.hurtTime = 20;
        entity.setDiscardFriction(true);
        entity.hasCustomOutlineRendering((Player) null);
        entity.setTicksFrozen(999999);
        entity.setAirSupply(0);
        entity.teleportTo(999999.0, 999999.0, 999999.0);
        entity.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        entity.setRemoved(Entity.RemovalReason.KILLED);
        entity.setRemoved(Entity.RemovalReason.DISCARDED);
        entity.setPos(-999.0, -999.0, -999.0);
        entity.isInPowderSnow = true;
        entity.wasInPowderSnow = true;
        entity.onRemovedFromWorld();
        entity.setPose(Pose.DYING);
        entity.getActiveEffects().clear();
        entity.shouldRenderAtSqrDistance(0.0);
        entity.shouldRender(0.0, 0.0, 0.0);
        entity.discard();
        entity.invalidateCaps();
    }
}
