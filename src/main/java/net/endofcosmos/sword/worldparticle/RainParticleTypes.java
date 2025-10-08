package net.endofcosmos.sword.worldparticle;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import static net.endofcosmos.sword.EndOfCosmos.MODID;

@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RainParticleTypes {
    public static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);

    public static final SimpleParticleType[] RAINS = new SimpleParticleType[10];
    static {
        for (int i = 0; i < 2; i++) {
            RAINS[i] = new SimpleParticleType(false);
            int finalI = i;
            TYPES.register("rain_" + i, () -> RAINS[finalI]);
        }
    }

    @SubscribeEvent
    public static void bindFactory(RegisterParticleProvidersEvent e) {
        for (SimpleParticleType t : RAINS) {
            e.registerSpriteSet(t, RainParticle.Provider::new);
        }
    }
}