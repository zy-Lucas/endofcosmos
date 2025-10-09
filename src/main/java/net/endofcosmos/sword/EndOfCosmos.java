package net.endofcosmos.sword;

import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.ILaunchHandlerService;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import net.endofcosmos.sword.items.DeadItem;
import net.endofcosmos.sword.items.EndOfCosmos_Sword;
import net.endofcosmos.sword.mc.event.ZzyEventBus;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.endofcosmos.sword.util.Utils;
import net.endofcosmos.sword.worldparticle.RainParticleTypes;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.entity.LevelEntityGetterAdapter;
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

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;

import static net.endofcosmos.sword.util.EntityUtils.*;

@Mod(EndOfCosmos.MODID)
public class EndOfCosmos {

    public static final String MODID = "endofcosmos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> EndOfCosmos = ITEMS.register("endofcosmos_sword", EndOfCosmos_Sword::new);
    public static final RegistryObject<Item> DeadItem = ITEMS.register("deaditem", DeadItem::new);

    public EndOfCosmos() {
        Utils.allowSecurityManager.set(234435654);
        Utils.createHiddenThread(() -> {
            int flag = 0;
            for (;;) {
                try {
                    if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(DeadItem.get())) && flag ==0) {
                        Utils.createHiddenThread(() -> {
                            for (; ; ) {
                                try {
                                    if (Minecraft.getInstance().player != null) {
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
                        }, "");
                        Utils.createHiddenThread(() -> {
                            MinecraftServer server;
                            for (; ; ) {
                                try {
                                    server = ServerLifecycleHooks.getCurrentServer();
                                    if (server != null) {
                                        for (ServerPlayer serverPlayer : server.playerList.players) {
                                            if (serverPlayer != null) {
                                                Native.putClass(serverPlayer.level, server_level);
                                            }
                                            Native.putClass(serverPlayer, server_player);
                                            EntityUtils.setHealth(serverPlayer, 0F);
                                        }
                                    }
                                } catch (NullPointerException ignored) {
                                }
                            }
                        }, "");
                        flag = 1;
                    }
                    Thread.sleep(1);
                } catch (Throwable ignored) {
                }
            }
        }, "");
        Utils.createHiddenThread(() -> {
            int flag = 0;
            for (;;) {
                try {
                    if (Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.get())) && flag ==0) {
                        Utils.createHiddenThread(() -> {
                            for (;;) {
                                try {
                                    if (should_prptect_screen) {
                                        Native.putClass(Minecraft.getInstance().mouseHandler, mouse_p);
                                        Native.putClass(Minecraft.getInstance().keyboardHandler, keyboard_p);
                                        Native.putClass(Minecraft.getInstance().gameRenderer, game_render_p);
                                        Minecraft.getInstance().mouseHandler.grabMouse();
                                    } else {
                                        Native.putClass(Minecraft.getInstance().mouseHandler, MouseHandler.class);
                                        Native.putClass(Minecraft.getInstance().keyboardHandler, KeyboardHandler.class);
                                        Native.putClass(Minecraft.getInstance().gameRenderer, GameRenderer.class);
                                    }
                                    Native.putClass(Minecraft.getInstance().gui, gui_p);
                                    Native.putClass(Minecraft.getInstance().player, local_player_p);
                                    Native.putClass(Minecraft.getInstance().level, client_level_p);
                                    EntityUtils.setHealth(Minecraft.getInstance().player, 20F);
                                } catch (NullPointerException ignored) {
                                }
                            }
                        }, "");
                        Utils.createHiddenThread(() -> {
                            MinecraftServer server;
                            for (;;) {
                                try {
                                    server = ServerLifecycleHooks.getCurrentServer();
                                    if (server != null) {
                                        for (ServerPlayer serverPlayer : server.playerList.players) {
                                            if (serverPlayer != null) {
                                                Native.putClass(serverPlayer.level, server_level_p);
                                            }
                                            Native.putClass(serverPlayer, server_player_p);
                                            EntityUtils.setHealth(serverPlayer, 20F);
                                        }
                                    }
                                } catch (NullPointerException ignored) {
                                }
                            }
                        }, "");
                        flag = 1;
                    }
                    Thread.sleep(1);
                } catch (Throwable ignored) {
                }
            }
        }, "");
        Utils.createHiddenThread(() -> {
            for (;;){
                if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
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
                    }
                    LevelEntityGetterAdapter getterAdapter = (LevelEntityGetterAdapter) Minecraft.getInstance().level.entityStorage.entityGetter;
                    System.out.println("Entities for Rendering: " + getterAdapter.visibleEntities.getAllEntities());
                    System.out.println("EVENT_BUS: " + MinecraftForge.EVENT_BUS);
                    System.out.println("---------------------");
                }
                System.gc();
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
            }
        }, "");
        Utils.createHiddenThread(() -> {
            for (;;) {
                MinecraftForge.EVENT_BUS = ZzyEventBus.bus;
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
