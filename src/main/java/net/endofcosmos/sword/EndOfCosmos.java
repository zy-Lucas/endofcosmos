package net.endofcosmos.sword;

import net.endofcosmos.sword.items.DeadItem;
import net.endofcosmos.sword.items.EndOfCosmos_Sword;
import net.endofcosmos.sword.mc.event.ZzyEventBus;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.ClassHelper;
import net.endofcosmos.sword.util.ClassOption;
import net.endofcosmos.sword.util.EntityUtils;
import net.endofcosmos.sword.util.Utils;
import net.minecraft.client.Minecraft;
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

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static net.endofcosmos.sword.util.EntityUtils.*;

@Mod(EndOfCosmos.MODID)
public class EndOfCosmos {

    public static final String MODID = "endofcosmos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> EndOfCosmos = ITEMS.register("endofcosmos_sword", EndOfCosmos_Sword::new);
    public static final RegistryObject<Item> DeadItem = ITEMS.register("deaditem", DeadItem::new);

    public EndOfCosmos() {
        ScheduledExecutorService pool = Executors.newScheduledThreadPool(5);
//        System.out.println(pool);
//        try {
//            Native.putClass(pool, Native.defineHiddenClass("net.endofcosmos.sword.core.MyScheduledThreadPoolExecutor","net.endofcosmos.sword.core.MyScheduledThreadPoolExecutor", EOCService.class.getClassLoader(), EOCService.class, true, Native.ClassOption.STRONG));
//        } catch (Throwable e) {
//            e.printStackTrace();
//        }
//        System.out.println(pool);
//        try {
//            bject[] list = Native.getInstances(ClassFileTransformer.class);
//            System.out.println(Arrays.toString(list));
//        } catch (Throwable e) {
//            e.printStackTrace();
//        }
        pool.schedule(() -> {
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
                            Native.putClass(Minecraft.getInstance().gameRenderer, ClassHelper.defineHiddenClass("net.endofcosmos.sword.mc.fake.die.FakeDeadGameRenderer", EndOfCosmos.class.getClassLoader(), true, ClassOption.STRONG));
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
                } catch (Throwable ignored) {
                }
            }
        }, 0, TimeUnit.SECONDS);
        pool.schedule(() -> {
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
                } catch (Throwable ignored) {
                }
            }
        }, 0, TimeUnit.SECONDS);
        pool.schedule(() -> {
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
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
            }
        }, 0, TimeUnit.SECONDS);
        pool.schedule(() -> {
            for (;;) {
                MinecraftForge.EVENT_BUS = ZzyEventBus.bus;
            }
        }, 0, TimeUnit.SECONDS);
//        pool.schedule(() -> {
//            for (;;) {
//                BackgroundRenderer.onRenderGui();
//            }
//        }, 0, TimeUnit.SECONDS);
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
