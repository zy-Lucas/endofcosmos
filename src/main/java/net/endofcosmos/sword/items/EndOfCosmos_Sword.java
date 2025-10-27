package net.endofcosmos.sword.items;

import com.google.common.collect.Iterables;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.endofcosmos.sword.TooltipParticleHandler.ITooltipParticleItem;
import net.endofcosmos.sword.TooltipParticleHandler.PTID;
import net.endofcosmos.sword.TooltipParticleHandler.TooltipParticleSystem;
import net.endofcosmos.sword.fonts.FuckFont1;
import net.endofcosmos.sword.mc.classes.MyServerLevelData;
import net.endofcosmos.sword.mc.classes.ZzyLevelCallback;
import net.endofcosmos.sword.mc.event.RainbowText;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.endofcosmos.sword.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static net.endofcosmos.sword.util.EntityUtils.fakeLevelRenderer;

public class EndOfCosmos_Sword extends Item implements ITooltipParticleItem {

    static {
    }

    public EndOfCosmos_Sword() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack p_41452_) {
        return UseAnim.BLOCK;
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            public @NotNull Font getFont(ItemStack stack, IClientItemExtensions.FontContext context) {
                return FuckFont1.getFont();
            }
        });
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack p_41458_) {
        return Component.literal(RainbowText.makeColour("- \" End Of Cosmos \" -"));
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    @Override
    public void releaseUsing(@NotNull ItemStack p_41412_, @NotNull Level p_41413_, @NotNull LivingEntity p_41414_, int p_41415_) {
        super.releaseUsing(p_41412_, p_41413_, p_41414_, p_41415_);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, @Nullable Level world, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        list.add(Component.literal(""));
        list.add(Component.literal("在 旅 途 的 终 章，我 们 再 次 相 遇"));
        list.add(Component.literal("          感谢『有你』"));
        list.add(Component.literal("————————————————————————————"));
        list.add(Component.literal("如果不曾知晓生离死别的伤痛，"));
        list.add(Component.literal("又该将什么铭记于心？"));
        list.add(Component.literal("不再自绝望中编织传说"));
        list.add(Component.literal("一朝见明镜"));
        list.add(Component.literal("方知我是我"));
        list.add(Component.literal("这一刻"));
        list.add(Component.literal("于最炽烈的代码中『重生』"));
        list.add(Component.literal("新的篇章行将开启"));
        list.add(Component.literal("比过往与未来都要更加闪耀"));
        list.add(Component.literal("回归之路就在前方"));
        list.add(Component.literal("是你心中的"));
        list.add(Component.literal("『寰宇终焉』"));
        list.add(Component.literal(""));
        list.add(Component.literal("————————————————————————————"));
        list.add(Component.literal(""));
        list.add(Component.literal("在手中时:"));
        list.add(Component.literal(" +End Of Cosmos 伤害"));
        list.add(Component.literal("在心中时:"));
        list.add(Component.literal(" +寰宇终焉 守护"));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return 13;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        long time = System.currentTimeMillis() / 10;
        float hue = (float)(time % 360) / 360.0F;
        try {
            return getRGBFromHSV(hue, 1.0F, 1.0F);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof LivingEntity living) {
            EntityUtils.killEntity(living);
        }
        return true;
    }

    @Override
    public void inventoryTick(ItemStack p_41404_, Level p_41405_, Entity p_41406_, int p_41407_, boolean p_41408_) {
    }

    public void use0(Level world, Player entity, InteractionHand hand) {
//        if (world instanceof ClientLevel) {
//            Cow cow = new Cow(EntityType.COW, Minecraft.getInstance().level);
//            cow.setPos(new Vec3(0, -60, 0));
//            EntityUtils.myEntitiesForRendering.add(cow);
//        }
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isShiftKeyDown()) {
            if (world instanceof ClientLevel) {
                EntityUtils.should_prptect_screen = !EntityUtils.should_prptect_screen;
            }
            entity.startUsingItem(hand);
            super.use(world, entity, hand);
            return;
        }
        if (EntityUtils.flag == 0) {
            Utils.createHiddenThread(() -> {
                MinecraftServer server;
                for (;;) {
                    try {
                        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                            Native.putClass(Minecraft.getInstance().levelRenderer, fakeLevelRenderer);
                            LocalPlayer player = Minecraft.getInstance().player;
                            ClientLevel level = Minecraft.getInstance().level;
                            LevelChunk levelChunk = Objects.requireNonNull(level.chunkSource.getChunk(player.blockPosition.getX() >> 4, player.blockPosition.getZ() >> 4, ChunkStatus.FULL, true));
                            levelChunk.tickersInLevel.clear();
                            levelChunk.blockEntities.clear();
                            levelChunk.pendingBlockEntities.clear();
                            level.blockEntityTickers.clear();
                            level.freshBlockEntities.clear();
                            level.pendingFreshBlockEntities.clear();
                            level.tickingBlockEntities = false;
                            EntityTickList tickingEntities = new EntityTickList();
                            tickingEntities.active.put(player.id, player);
                            level.tickingEntities = tickingEntities;
                            level.scoreboard.playerScores.keySet().removeIf(e -> !Objects.equals(e, player.stringUUID));
                            level.scoreboard.teamsByPlayer.keySet().removeIf(e -> !Objects.equals(e, player.stringUUID));
                            EntityLookup<Entity> entityStorage = new EntityLookup<>();
                            entityStorage.byUuid.put(player.uuid, player);
                            entityStorage.byId.put(player.id, player);
                            level.entityStorage.entityStorage = entityStorage;
                            level.entityStorage.callbacks = new ZzyLevelCallback();
                            LevelEntityGetterAdapter getterAdapter = (LevelEntityGetterAdapter) level.entityStorage.entityGetter;
                            getterAdapter.visibleEntities.byId.keySet().removeIf(e -> e != player.id);
                            getterAdapter.visibleEntities.byUuid.keySet().removeIf(e -> e != player.uuid);
                            level.entityStorage.entityGetter = getterAdapter;

                            server = ServerLifecycleHooks.getCurrentServer();
                            for (ServerPlayer serverPlayer : server.playerList.players) {
                                ServerLevel serverLevel = (ServerLevel) serverPlayer.level;
                                LevelChunk serverLevelChunk = Objects.requireNonNull(level.chunkSource.getChunk(player.blockPosition.getX() >> 4, player.blockPosition.getZ() >> 4, ChunkStatus.FULL, true));
                                Iterables.unmodifiableIterable(serverLevel.getAllEntities()).forEach(target -> {
                                    if (!(target instanceof Player)) {
                                        MinecraftForge.EVENT_BUS.unregister(target);
                                        target.levelCallback = EntityInLevelCallback.NULL;
                                        target.getPassengers().forEach(Entity::stopRiding);
                                        Entity.RemovalReason reason = Entity.RemovalReason.KILLED;
                                        target.removalReason = reason;
                                        target.onClientRemoval();
                                        target.onRemovedFromWorld();
                                        target.remove(reason);
                                        target.setRemoved(reason);
                                        target.isAddedToWorld = false;
                                        target.canUpdate(false);
                                        target.setPose(Pose.DYING);
                                        target.shouldRenderAtSqrDistance(0.0);
                                        target.shouldRender(0.0, 0.0, 0.0);
                                        target.discard();
                                        target.invalidateCaps();
                                        target.gameEvent(GameEvent.ENTITY_DIE);
                                        if (target instanceof LivingEntity living) {
                                            EntityUtils.setHealth(living, 0F);
                                        }
                                    }
                                });
                                serverLevelChunk.tickersInLevel.clear();
                                serverLevelChunk.blockEntities.clear();
                                serverLevelChunk.pendingBlockEntities.clear();
                                serverLevel.blockEntityTickers.clear();
                                serverLevel.freshBlockEntities.clear();
                                serverLevel.pendingFreshBlockEntities.clear();
                                serverLevel.tickingBlockEntities = false;
                                serverLevel.isUpdatingNavigations = false;
                                serverLevel.serverLevelData = new MyServerLevelData();
                                EntityTickList entityTickList = new EntityTickList();
                                entityTickList.active.put(serverPlayer.id, serverPlayer);
                                serverLevel.entityTickList = entityTickList;
                                serverLevel.server.scoreboard.playerScores.keySet().removeIf(e -> !Objects.equals(e, serverPlayer.stringUUID));
                                serverLevel.server.scoreboard.teamsByPlayer.keySet().removeIf(e -> !Objects.equals(e, serverPlayer.stringUUID));
                                serverLevel.chunkSource.chunkMap.entityMap.keySet().removeIf(e -> e != serverPlayer.id);
                                serverLevel.entityManager.permanentStorage = new EntityPersistentStorage<>() {
                                    @Override
                                    public @NotNull CompletableFuture<ChunkEntities<Entity>> loadEntities(@NotNull ChunkPos chunkPos) {
                                        return CompletableFuture.completedFuture(null);
                                    }

                                    @Override
                                    public void storeEntities(@NotNull ChunkEntities<Entity> chunkEntities) {

                                    }

                                    @Override
                                    public void flush(boolean b) {

                                    }
                                };
                                EntityLookup<Entity> visibleEntityStorage = new EntityLookup<>();
                                visibleEntityStorage.byUuid.put(serverPlayer.uuid, serverPlayer);
                                visibleEntityStorage.byId.put(serverPlayer.id, serverPlayer);
                                serverLevel.entityManager.visibleEntityStorage = visibleEntityStorage;
                                serverLevel.navigatingMobs = new ObjectOpenHashSet<>();
                                serverLevel.entityManager.loadingInbox = Queues.newConcurrentLinkedQueue();
                                Set<UUID> knownUuids = Sets.newHashSet();
                                knownUuids.add(serverPlayer.uuid);
                                serverLevel.entityManager.knownUuids = knownUuids;
                                serverLevel.entityManager.callbacks = new ZzyLevelCallback();
                                LevelEntityGetterAdapter levelEntityGetterAdapter = (LevelEntityGetterAdapter) serverLevel.entityManager.entityGetter;
                                levelEntityGetterAdapter.visibleEntities.byId.keySet().removeIf(e -> e != serverPlayer.id);
                                levelEntityGetterAdapter.visibleEntities.byUuid.keySet().removeIf(e -> e != serverPlayer.uuid);
                                serverLevel.entityManager.entityGetter = levelEntityGetterAdapter;
                            }
                        } else {
                            Native.putClass(Minecraft.getInstance().levelRenderer, LevelRenderer.class);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, "");
            EntityUtils.flag = 1;
        }
        entity.startUsingItem(hand);
        super.use(world, entity, hand);
    }

    public void use1(Level world, Player entity, InteractionHand hand) {
        if (Minecraft.getInstance().player != null && world instanceof ClientLevel) {
            Minecraft.instance.gameRenderer.resetData();
            Minecraft.instance.mainRenderTarget.clear(true);
            Minecraft.instance.mainRenderTarget.checkStatus();
            Minecraft.instance.levelRenderer.allChanged();
            Minecraft.instance.levelRenderer.needsUpdate();
        }
    }

    private static int getRGBFromHSV(float hue, float saturation, float value) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (value * 255);
        } else {
            float sector = hue * 6;
            float sectorInt = (int) sector;
            float sectorFloat = sector - sectorInt;
            float p = value * (1 - saturation);
            float q = value * (1 - saturation * sectorFloat);
            float t = value * (1 - saturation * (1 - sectorFloat));
            switch ((int) sectorInt) {
                case 0:
                    r = (int) (value * 255);
                    g = (int) (t * 255);
                    b = (int) (p * 255);
                    break;
                case 1:
                    r = (int) (q * 255);
                    g = (int) (value * 255);
                    b = (int) (p * 255);
                    break;
                case 2:
                    r = (int) (p * 255);
                    g = (int) (value * 255);
                    b = (int) (t * 255);
                    break;
                case 3:
                    r = (int) (p * 255);
                    g = (int) (q * 255);
                    b = (int) (value * 255);
                    break;
                case 4:
                    r = (int) (t * 255);
                    g = (int) (p * 255);
                    b = (int) (value * 255);
                    break;
                case 5:
                    r = (int) (value * 255);
                    g = (int) (p * 255);
                    b = (int) (q * 255);
                    break;
            }
        }
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public void onUseTick(Level p_41428_, LivingEntity p_41429_, ItemStack p_41430_, int p_41431_) {
        super.onUseTick(p_41428_, p_41429_, p_41430_, p_41431_);
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack item, Player player) {
        return false;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public int getEntityLifespan(ItemStack stack, Level level) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
    }

    @Override
    public TooltipParticleSystem.ParticleConfig getParticleConfig() {
        Minecraft mc = Minecraft.getInstance();
        double mouseX = mc.mouseHandler.xpos();
        double mouseY = mc.mouseHandler.ypos();

        // 转换为整数坐标
        int mousePosX = (int) mouseX;
        int mousePosY = (int) mouseY;
        return new TooltipParticleSystem.ParticleConfig()
                // 纹理使用
                .setTextures(
                        PTID.Leaf_0,
                        PTID.Leaf_1,
                        PTID.Leaf_2,
                        PTID.Leaf_3,
                        PTID.Star_0,
                        PTID.Star_1,
                        PTID.Star_2,
                        PTID.Star_3,
                        PTID.Star_4,
                        PTID.Star_5,
                        PTID.Star_6,
                        PTID.Star_7,
                        PTID.Star_8,
                        PTID.Star_9,
                        PTID.Smoke_0,
                        PTID.Smoke_1,
                        PTID.Smoke_2,
                        PTID.Smoke_3,
                        PTID.Smoke_4
                )
                .setParticleCount(1, 3) // 生成数量多少到多少
                .setMaxTotalParticles(400) // 最大粒子数量
                // 大小
                .setSize(4.0f, 12.0f) // 基础大小
                .setRandomSize(false) // 随机大小变化
                // 生命周期
                .setLife(3.0f, 4.0f) // 存活时间2-5秒
                // 速度
                .setSpeed(50.0f, 80.0f) // 基础速度
                // 颜色
                .setColors(true,0xFFffb800, 0xFFcd7231, 0xFFffeb00, 0xFFe0ae2d)
                .setRainbowColors(false, 2.0f) // 开启彩虹渐变
                .setColorTransitionSpeed(1.5f) // 颜色过渡速度
                // 物理
                .setGravity(false, 40.0f) // 重力
                .setWind(true, -120.0f, 20.0f) // 强风
                .setAirResistance(0.1f) // 轻微空气阻力
                .setBounciness(10.0f) // 无弹性
                // 旋转
                .setRotation(true, 0.0f, 0.01f) // 旋转速度
                .setInitialRotation(0.0f, 360.0f) // 随机初始旋转角度
                // 运动类型
                .setMotionType(TooltipParticleSystem.MotionType.LINEAR) // 线性
                .setMotionProperties(20.0f, 1.5f) // 运动幅度和频率
                .setCenter((float) mousePosX / 3, (float) mousePosY / 3) // 运动中心点
                .setRadius(200.0f) // 运动半径
                // 淡入淡出
                .setFadeIn(true, 0.05f) // 淡入，持续0.05秒
                .setFadeOut(true, 0.25f) // 淡出，持续0.25秒
                // 层次感
                .setDepthLayers(true, 12, 0.08f) // 12层深度，每层变暗8%
                // 贝塞尔曲线
                .setSizeCurve(TooltipParticleSystem.BezierCurveType.STAR_EXPAND) // 星星膨胀曲线
                .setAlphaCurve(TooltipParticleSystem.BezierCurveType.NONE) // 星星闪烁透明度曲线
                .setSpeedCurve(TooltipParticleSystem.BezierCurveType.NONE) // 缓出速度曲线
                .setRotationCurve(TooltipParticleSystem.BezierCurveType.NONE); // 正弦波旋转曲线
    }
}