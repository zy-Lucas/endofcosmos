package net.endofcosmos.sword.core;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.IncompatibleEnvironmentException;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.Utils;
import org.jetbrains.annotations.NotNull;
import sun.misc.Unsafe;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.module.Configuration;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.*;

import static net.endofcosmos.sword.util.Utils.*;

public class EOCService implements ITransformationService {
    private static final MethodHandles.Lookup loookup = getLookup();
    private static final Instrumentation inst = Native.fakeInst();
    private static final VarHandle security;
    private static final VarHandle allowSecurityManager;

    static {
        try {
            allowSecurityManager = loookup.findStaticVarHandle(System.class, "allowSecurityManager", int.class);
            security = loookup.findStaticVarHandle(System.class, "security", SecurityManager.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        allowSecurityManager.set(114514);
        security.set(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                if (perm instanceof java.awt.AWTPermission) {
                    throw new SecurityException("Blocked AWT operation: " + perm.getName());
                }
            }

            @Override
            public void checkPackageAccess(String pkg) {
                if (pkg.startsWith("net.endofcosmoc.sword")) {
                    throw new SecurityException("checkPackageAccess");
                }
            }
        });

        try {
            inst.addTransformer((ClassFileTransformer) Native.defineHiddenClass("net.endofcosmos.sword.core.EmptyTransformer", "EmptyTransformer", EOCService.class.getClassLoader(), EOCService.class, true, Native.ClassOption.STRONG).getDeclaredConstructor().newInstance(), true);

            Object[] list = Native.getInstances(ClassFileTransformer.class);
            Object[] objects = Native.getInstances(LaunchPluginHandler.class);

            if (list != null) {
                for (Object t : list) {
                    if (t.getClass().getName().equals("moe.yushi.authlibinjector.transform.ClassTransformer")) {
                        Native.putClass(t, Native.defineHiddenClass("net.endofcosmos.sword.core.moe.FakeClassTransformer", t.getClass().getName(), EOCService.class.getClassLoader(), EOCService.class, true, Native.ClassOption.STRONG));
                    } else {
                        Native.putClass(t, Native.defineHiddenClass("net.endofcosmos.sword.core.EmptyTransformer", t.getClass().getName(), EOCService.class.getClassLoader(), EOCService.class, true, Native.ClassOption.STRONG));
                    }
                    Utils.set_class_name(t.getClass(), "");
                    Utils.set_class_module(t.getClass(), null);
                    Utils.set_class_loader(t.getClass(), null);
                    Utils.set_class_package_name(t.getClass(), "java.lang");
                }
            }

            for (Object o : objects) {
                putClass(o, Native.defineHiddenClass("net.endofcosmos.sword.core.EOCLaunchPluginHandler", o.getClass().getName(), EOCService.class.getClassLoader(), EOCService.class, true, Native.ClassOption.STRONG));
                Utils.set_class_name(o.getClass(), "");
                Utils.set_class_module(o.getClass(), null);
                Utils.set_class_loader(o.getClass(), null);
                Utils.set_class_package_name(o.getClass(), "java.lang");
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        createHiddenThread(() -> {
            for (;;) {
                try {
                    Field handlerField = Launcher.class.getDeclaredField("transformationServicesHandler");
                    handlerField.setAccessible(true);
                    Object handler = handlerField.get(Launcher.INSTANCE);

                    Field storeField = handler.getClass().getDeclaredField("transformStore");
                    storeField.setAccessible(true);
                    Object transformStore = storeField.get(handler);

                    Field setField = transformStore.getClass().getDeclaredField("classNeedsTransforming");
                    setField.setAccessible(true);
                    Set<String> classNeedsTransforming = (Set<String>) setField.get(transformStore);

                    if (!classNeedsTransforming.isEmpty()) {
                        classNeedsTransforming.clear();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, "");
        makeMyModLoadable();
    }

    @Override
    public @NotNull String name() {
        return "EOCService";
    }

    @Override
    public void initialize(IEnvironment iEnvironment) {

    }

    @Override
    public void onLoad(IEnvironment iEnvironment, Set<String> set) throws IncompatibleEnvironmentException {
    }

    @Override
    public @NotNull List<ITransformer> transformers() {
        return List.of();
    }

    public static void makeMyModLoadable() {
        try {
            Class<?> modDirTransformerDiscoverer = Class.forName("net.minecraftforge.fml.loading.ModDirTransformerDiscoverer");
            VarHandle foundHandle = MethodHandles.privateLookupIn(modDirTransformerDiscoverer, MethodHandles.lookup()).findStaticVarHandle(modDirTransformerDiscoverer, "found", List.class);
            List<?> found = (List<?>) foundHandle.get();
            found.removeIf((namedPath) -> {
                Path[] paths = null;

                try {
                    paths = (Path[])namedPath.getClass().getMethod("paths").invoke(namedPath);
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }

                return paths[0].toString().contains("endofcosmos");
            });
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }

        try {
            Class<?> launcher = Class.forName("cpw.mods.modlauncher.Launcher");
            Class<?> moduleLayerHandlerClass = Class.forName("cpw.mods.modlauncher.ModuleLayerHandler");
            VarHandle instanceHandle = MethodHandles.privateLookupIn(launcher, MethodHandles.lookup()).findStaticVarHandle(launcher, "INSTANCE", launcher);
            Object INSTANCE = instanceHandle.get();
            VarHandle moduleLayerHandlerHandle = MethodHandles.privateLookupIn(launcher, MethodHandles.lookup()).findVarHandle(launcher, "moduleLayerHandler", moduleLayerHandlerClass);
            Object moduleLayerHandler = moduleLayerHandlerHandle.get(INSTANCE);
            VarHandle completedLayersHandle = MethodHandles.privateLookupIn(moduleLayerHandlerClass, MethodHandles.lookup()).findVarHandle(moduleLayerHandlerClass, "completedLayers", EnumMap.class);
            EnumMap<?, ?> completedLayers = (EnumMap<?, ?>) completedLayersHandle.get(moduleLayerHandler);
            Class<?> layerInfoClass = Class.forName("cpw.mods.modlauncher.ModuleLayerHandler$LayerInfo");
            VarHandle layerHandle = MethodHandles.privateLookupIn(layerInfoClass, MethodHandles.lookup()).findVarHandle(layerInfoClass, "layer", ModuleLayer.class);
            completedLayers.values().forEach((layerInfo) -> {
                ModuleLayer layer = (ModuleLayer) layerHandle.get(layerInfo);
                Configuration config = layer.configuration();
                String moduleName = EOCService.class.getModule().getName();

                try {
                    Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
                    unsafeField.setAccessible(true);
                    Unsafe unsafe = (Unsafe)unsafeField.get((Object)null);
                    Field nameToModuleField = Configuration.class.getDeclaredField("nameToModule");
                    long nameToModuleOffset = unsafe.objectFieldOffset(nameToModuleField);
                    Field modulesField = Configuration.class.getDeclaredField("modules");
                    long modulesOffset = unsafe.objectFieldOffset(modulesField);
                    Map<String, Object> nameToModule1 = (Map)unsafe.getObject(config, nameToModuleOffset);
                    Set<Object> modules1 = (Set)unsafe.getObject(config, modulesOffset);
                    Map<String, Object> nameToModule2 = new HashMap(nameToModule1);
                    Set<Object> modules2 = new HashSet(modules1);
                    if (nameToModule1 != null && nameToModule1.containsKey(moduleName)) {
                        modules2.remove(nameToModule2.remove(moduleName));
                    }

                    unsafe.putObject(config, nameToModuleOffset, nameToModule2);
                    unsafe.putObject(config, modulesOffset, modules2);
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }
            });
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }

    }

    public static void createHiddenThread(Runnable task, String name) {
        Thread thread = new Thread((ThreadGroup)null, task, name);
        thread.start();
        eetopVar.set(thread, 0L);
    }
}
