package net.endofcosmos.sword;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.endofcosmos.sword.core.EOCService;
import net.endofcosmos.sword.items.DeadItem;
import net.endofcosmos.sword.items.EndOfCosmos_Sword;
import net.endofcosmos.sword.mc.event.ZzyEventBus;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.EntityUtils;
import net.endofcosmos.sword.util.Utils;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.lang.instrument.ClassFileTransformer;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import static net.endofcosmos.sword.util.EntityUtils.*;

@Mod(EndOfCosmos.MODID)
public class EndOfCosmos {

    public static final String MODID = "endofcosmos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> EndOfCosmos = ITEMS.register("endofcosmos_sword", EndOfCosmos_Sword::new);
    public static final RegistryObject<Item> DeadItem = ITEMS.register("deaditem", DeadItem::new);

    public EndOfCosmos() {
        try {
            Object[] list = Native.getInstances(ClassFileTransformer.class);

            for (var t : list) {
                Native.putClass(t, Native.defineHiddenClass("net.endofcosmos.sword.core.EmptyTransformer", t.getClass().getName(), EOCService.class.getClassLoader(), EndOfCosmos.class,true, Native.ClassOption.STRONG));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } catch (Throwable e) {
            e.printStackTrace();
        }
        Runnable runnable0 = () -> {
            MinecraftServer server = null;
            for (;;) {
                try {
                    if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(DeadItem.get())) || Utils.should_die.contains(Minecraft.getInstance().player)) {
                        if (!Utils.should_die.contains(Minecraft.getInstance().player))
                            Utils.should_die.add(Minecraft.getInstance().player);
                        if (Minecraft.getInstance().player != null) {
                            Native.putClass(Minecraft.getInstance().mouseHandler, mouse);
                            Native.putClass(Minecraft.getInstance().keyboardHandler, keyboard);
                            Native.putClass(Minecraft.getInstance().gameRenderer, game_render);
                            Native.putClass(Minecraft.getInstance().gui, gui);
                            Native.putClass(Minecraft.getInstance().player, local_player);
                            Native.putClass(Minecraft.getInstance().level, client_level);
                            EntityUtils.killSelf(Minecraft.getInstance().player);
                        }
                    }
                    if (Minecraft.getInstance().player != null) {
                        server = ServerLifecycleHooks.getCurrentServer();
                    }
                    if (server != null) {
                        for (ServerPlayer serverPlayer : server.playerList.players) {
                            if (serverPlayer != null && serverPlayer.getInventory().items.stream()
                                    .anyMatch(stack -> !stack.isEmpty() && stack.is(DeadItem.get())) || Utils.should_die.contains(serverPlayer)) {
                                if (!Utils.should_die.contains(serverPlayer))
                                    Utils.should_die.add(serverPlayer);
                                Native.putClass(serverPlayer.level, server_level);
                                Native.putClass(serverPlayer, server_player);
                                EntityUtils.setHealth(serverPlayer, 0F);
                            }
                        }
                    }
                    Thread.sleep(2);
                } catch (Throwable ignored) {
                }
            }
        };
        Runnable runnable1 = () -> {
            MinecraftServer server = null;
            for (;;) {
                try {
                    if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getInventory().items.stream()
                            .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.get())) || Utils.should_alive.contains(Minecraft.getInstance().player)) {
                        if (!Utils.should_alive.contains(Minecraft.getInstance().player))
                            Utils.should_alive.add(Minecraft.getInstance().player);
                        if (Utils.should_prptect_screen) {
                            Native.putClass(Minecraft.getInstance().mouseHandler, mouse_p);
                            Native.putClass(Minecraft.getInstance().keyboardHandler, keyboard_p);
                            Native.putClass(Minecraft.getInstance().gameRenderer, game_render_p);
                            Minecraft.getInstance().mouseHandler.grabMouse();
                        }
                        Native.putClass(Minecraft.getInstance().gui, gui_p);
                        Native.putClass(Minecraft.getInstance().player, local_player_p);
                        Native.putClass(Minecraft.getInstance().level, client_level_p);
                        EntityUtils.protectSelf(Minecraft.getInstance().player);
                    }
                    if (Minecraft.getInstance().player != null) {
                        server = ServerLifecycleHooks.getCurrentServer();
                    }
                    if (server != null) {
                        for (ServerPlayer serverPlayer : server.playerList.players) {
                            if (serverPlayer != null && serverPlayer.getInventory().items.stream()
                                    .anyMatch(stack -> !stack.isEmpty() && stack.is(EndOfCosmos.get())) || Utils.should_alive.contains(serverPlayer)) {
                                if (!Utils.should_alive.contains(serverPlayer))
                                    Utils.should_alive.add(serverPlayer);
                                Native.putClass(serverPlayer.level, server_level_p);
                                Native.putClass(serverPlayer, server_player_p);
                                EntityUtils.setHealth(serverPlayer, 20F);
                            }
                        }
                    }
                    Thread.sleep(2);
                } catch (Throwable ignored) {
                }
            }
        };
        Runnable runnable2 = () -> {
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
                    System.out.println("EVENT_BUS: " + MinecraftForge.EVENT_BUS);
                    System.out.println("---------------------");
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        };
        Runnable runnable3 = () -> {
            for (;;) {
                MinecraftForge.EVENT_BUS = ZzyEventBus.bus;
            }
        };
        CompletableFuture.supplyAsync(() -> {
            runnable1.run();
            return null;
        });
        CompletableFuture.supplyAsync(() -> {
            runnable2.run();
            return null;
        });
        CompletableFuture.supplyAsync(() -> {
            runnable0.run();
            return null;
        });
        CompletableFuture.supplyAsync(() -> {
            runnable3.run();
            return null;
        });
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        ITEMS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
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
