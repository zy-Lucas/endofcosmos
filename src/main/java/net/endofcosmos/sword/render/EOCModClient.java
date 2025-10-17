package net.endofcosmos.sword.render;

import net.endofcosmos.sword.EndOfCosmos;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = EndOfCosmos.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EOCModClient {
    public static CCShaderInstance cosmicShader;
    public static CCUniform uProj, uView, uTime;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent e) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        EOCShaders.onRegisterShaders(event);//注册着色器
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {

    }

    @SubscribeEvent
    public static void registerLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("cosmic", CosmicModelLoader.INSTANCE);
    }

    @SubscribeEvent
    public static void addPlayerLayer(EntityRenderersEvent.AddLayers event) {
//        addLayer(event, "default");
//        addLayer(event, "slim");
    }

    private static void addLayer(final EntityRenderersEvent.AddLayers e, final String s) {
        LivingEntityRenderer<Zombie, ZombieModel<Zombie>> zombieRenderer = e.getRenderer(EntityType.ZOMBIE);
        zombieRenderer.addLayer(new CosmicArmorModel.CosmicArmorLayer<>(zombieRenderer));
    }
}