package net.endofcosmos.sword.worldparticle;

import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

import java.util.Random;

import static net.endofcosmos.sword.EndOfCosmos.MODID;

@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT, bus = Bus.FORGE)
public class RainParticleCenter {

    private static final int RADIUS_BLOCKS   = 80;          // 80 格半径 → 10×10 区块
    private static final int MAX_PARTICLES   = 40000;      // 场上上限
    private static final double PARTICLES_PER_TICK = MAX_PARTICLES / 100.0; // 100 tick 填满
    private static final SimpleParticleType[] RAINS = RainParticleTypes.RAINS;

    private static final Random RAND = new Random();

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
//        if (Minecraft.getInstance().player != null && (e.phase != TickEvent.Phase.END || Minecraft.getInstance().player.getInventory().items.stream()
//                .noneMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.EndOfCosmos.get())))) return;
//        ClientLevel level = Minecraft.getInstance().level;
//        if (level == null) return;
//
//        ParticleEngine engine = Minecraft.getInstance().particleEngine;
//
//        long alive = engine.particles.values().stream().mapToLong(java.util.Collection::size).sum();
//
//        int need = (int) (PARTICLES_PER_TICK + MAX_PARTICLES - alive);
//        need = Math.min(need, (int)(PARTICLES_PER_TICK * 2)); // 防止卡顿
//
//        if (need <= 0) return;
//
//        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
//
//        for (int i = 0; i < need; i++) {
//            double x = cam.x + (RAND.nextInt(RADIUS_BLOCKS * 2) - RADIUS_BLOCKS);
//            double z = cam.z + (RAND.nextInt(RADIUS_BLOCKS * 2) - RADIUS_BLOCKS);
//            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z) + RAND.nextInt(20);
//
//            SimpleParticleType chosen = RAINS[RAND.nextInt(2)];
//            engine.createParticle(chosen, x, y, z, 0, -2.0D, 0);
//        }
    }
}