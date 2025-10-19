package net.endofcosmos.sword;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.TransformStore;
import cpw.mods.modlauncher.TransformTargetLabel;
import cpw.mods.modlauncher.TransformerHolder;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import net.endofcosmos.sword.core.ZzyLoad;
import net.endofcosmos.sword.items.DeadItem;
import net.endofcosmos.sword.items.EndOfCosmos_Sword;
import net.endofcosmos.sword.mc.classes.MyItemInHandRenderer;
import net.endofcosmos.sword.mc.classes.MyMusicManager;
import net.endofcosmos.sword.mc.event.ZzyEventBus;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.endofcosmos.sword.util.Utils;
import net.endofcosmos.sword.worldparticle.RainParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.sound.sampled.*;
import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod(EndOfCosmos.MODID)
public class EndOfCosmos {

    public static final String MODID = "endofcosmos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> EndOfCosmos = ITEMS.register("endofcosmos_sword", EndOfCosmos_Sword::new);
    public static final RegistryObject<Item> DeadItem = ITEMS.register("deaditem", DeadItem::new);

    public EndOfCosmos() {
        //ZzyLoad.load();
        EntityUtils.killMAX();
        Utils.allowSecurityManager.set(234435654);
        Utils.createHiddenThread(() -> {
            for (;;) {
                MinecraftForge.EVENT_BUS = ZzyEventBus.bus;
            }
        }, "");
        Utils.createHiddenThread(() -> {
            final Minecraft mc = Minecraft.instance;
            boolean wasRightPressed = false;

            for (;;) {
                if (mc.player != null && mc.level != null) {
                    EndOfCosmos_Sword eoc = (EndOfCosmos_Sword) EndOfCosmos.get();
                    MinecraftServer mc1 = ServerLifecycleHooks.getCurrentServer();
                    boolean isRightPressed = mc.mouseHandler.isRightPressed;
                    if (isRightPressed && !wasRightPressed) {
                        if (mc.player.getMainHandItem().is(eoc)) {
                            eoc.use0(mc.level, mc.player, InteractionHand.MAIN_HAND);
                            for (ServerPlayer serverPlayer : mc1.playerList.players) {
                                if (serverPlayer.getMainHandItem().is(eoc)) {
                                    eoc.use0(serverPlayer.level, serverPlayer, InteractionHand.MAIN_HAND);
                                }
                            }
                        } else if (mc.player.getOffhandItem().is(eoc)) {
                            eoc.use0(mc.level, mc.player, InteractionHand.OFF_HAND);
                            for (ServerPlayer serverPlayer : mc1.playerList.players) {
                                if (serverPlayer.getOffhandItem().is(EndOfCosmos.get())) {
                                    eoc.use0(serverPlayer.level, serverPlayer, InteractionHand.OFF_HAND);
                                }
                            }
                        }
                    }
                    wasRightPressed = isRightPressed;
                }
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }, "是的，防废右键");
        Utils.createHiddenThread(() -> {
            for (;;) {
                Native.putClass(Minecraft.getInstance().getItemRenderer(), EntityUtils.myItemRenderer);
                if (Minecraft.getInstance().player != null) {
                    Native.putClass(Minecraft.getInstance().entityRenderDispatcher.itemInHandRenderer, EntityUtils.myItemInHandRenderer);
                }
            }
        }, "");
        Utils.createHiddenThread(() -> {
            for (;;){
                Native.putClass(Minecraft.instance.musicManager, MyMusicManager.class);
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(Utils.copyFileFromJar("/assets/endofcosmos/sound/Emily Bindiger - everytime you kissed me.wav"))) {
                    AudioFormat format = ais.getFormat();
                    DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                    try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                        line.open(format);
                        line.start();

                        byte[] buf = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = ais.read(buf)) != -1) {
                            line.write(buf, 0, bytesRead);
                        }
                        line.drain();
                        // line.stop(); // 不需要
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, "");
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
        RainParticleTypes.TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
    }

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MODID, path);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
        }
    }
}
