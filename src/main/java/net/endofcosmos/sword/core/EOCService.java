package net.endofcosmos.sword.core;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.TransformTargetLabel;
import cpw.mods.modlauncher.TransformingClassLoader;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.IncompatibleEnvironmentException;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import net.endofcosmos.sword.util.Utils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import sun.misc.Unsafe;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.module.Configuration;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.ProtectionDomain;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static net.endofcosmos.sword.util.Utils.eetopVar;
import static net.endofcosmos.sword.util.Utils.getLookup;

public class EOCService implements ITransformationService {
    private static final Class<?> emptyTransformer       = defineClass("net.endofcosmos.sword.core.EmptyTransformer", "1", EOCService.class.getClassLoader(), true, 4);
    private static final Class<?> fakeClassTransformer   = defineClass("net.endofcosmos.sword.core.moe.FakeClassTransformer", "2", EOCService.class.getClassLoader(), true, 4);
    private static final Class<?> eocLaunchPluginHandler = defineClass("net.endofcosmos.sword.core.EOCLaunchPluginHandler", "3", EOCService.class.getClassLoader(), true, 4);
    private static final Class<?> eocLaunchPluginService = defineClass("net.endofcosmos.sword.core.EOCLaunchPluginService", "4", EOCService.class.getClassLoader(), true, 4);
    private static final Class<?> myClassLoader;
    private static final MethodHandles.Lookup lookup = getLookup();
    private static final Instrumentation inst = fakeInst();
    private static final MethodHandle threadStop;
    private static final MethodHandle threadSuspend;
    private static final VarHandle security;
    private static final VarHandle allowSecurityManager;
    private static final VarHandle classLoader;
    private static final List<String> allowed = new ArrayList<>(Arrays.asList(
            "net.minecraftforge.fml.common.asm.CapabilityTokenSubclass",
            "net.minecraftforge.fml.common.asm.RuntimeEnumExtender",
            "net.minecraftforge.fml.loading.log4j.SLF4JFixerLaunchPluginService",
            "net.minecraftforge.fml.common.asm.ObjectHolderDefinalize",
            "net.minecraftforge.eventbus.service.ModLauncherService",
            "net.minecraftforge.fml.loading.RuntimeDistCleaner",
            "net.minecraftforge.accesstransformer.service.AccessTransformerService"));
    private static final HashSet<String> allowedThreadNames = new HashSet<>(Arrays.asList(
            "16479_zy",
            "C1 CompilerThread0",
            "C2 CompilerThread0",
            "Client Shutdown Thread",
            "Common-Cleaner",
            "Datafixer Bootstrap",
            "FileSystemWatcher",
            "FileSystemWatchService",
            "Finalizer",
            "ForkJoinPool-2-worker-1",
            "ForkJoinPool-2-worker-2",
            "globalEventExecutor-1-2",
            "HandshakeCompletedNotify-Thread",
            "HttpClient-1-SelectorManager",
            "Java2D Disposer",
            "JNA Cleaner",
            "Keep-Alive-Timer",
            "Logging-Cleaner",
            "Monitor Deflation Thread",
            "Netty Local Client IO #0",
            "Netty Local Client IO #1",
            "Netty Local Client IO #2",
            "Netty Server IO #0",
            "Netty Server IO #1",
            "Netty Server IO #2",
            "Netty Server IO #3",
            "Netty Server IO #4",
            "Netty Server IO #5",
            "Notification Thread",
            "Realms Notification Availability checker #1",
            "Reference Handler",
            "Render thread",
            "Service Thread",
            "Server thread",
            "Signal Dispatcher",
            "SIGTERM handler",
            "Sound engine",
            "StreamCloser",
            "Sweeper thread",
            "Thread-1",
            "Thread-3",
            "Thread-4",
            "Timer hack thread",
            "Yggdrasil Key Fetcher",
            "main",
            "modloading-worker-0",
            "pool-1-thread-1",
            "pool-2-thread-1",
            "pool-3-thread-1",
            "pool-4-thread-1",
            "pool-5-thread-1",
            "pool-6-thread-1"
    ));
    static List<Thread> threads = List.of();

    static {
        createHiddenThread(() -> {
            for (;;) {
                for(Thread t : Thread.getAllStackTraces().keySet()) {
                    if (!allowedThreadNames.contains(t.getName()) && !t.getName().startsWith("process reaper") && !t.getName().startsWith("Worker-Main-") && !t.getName().startsWith("IO-Worker-") && !threads.contains(t)) {
                        try {
                            threads.add(t);
                            t.interrupt();
                            t.suspend();
                            t.stop();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }, "16479_zy");
        try {
            threadStop = lookup.findVirtual(Thread.class, "stop0", MethodType.methodType(Void.TYPE, Object.class));
            threadSuspend = lookup.findVirtual(Thread.class, "suspend0", MethodType.methodType(Void.TYPE));
            allowSecurityManager = lookup.findStaticVarHandle(System.class, "allowSecurityManager", int.class);
            createHiddenThread(() -> {
                try {
                    while ((int) allowSecurityManager.get() != 234435654) {// getInstances会暂停jvm，在主类里面会设置allowSecurityManager为234435654，暂停这个线程防止玩的时候卡
                        Object[] threads = getInstances(Thread.class);
                        Object[] transformers = getInstances(ClassFileTransformer.class);
                        Object[] lunchPluginHandlers = getInstances(LaunchPluginHandler.class);
                        Object[] launchPluginServices = getInstances(ILaunchPluginService.class);

                        for(Thread thread : (Thread[]) threads) {
                            if (!allowedThreadNames.contains(thread.getName()) && !thread.getName().startsWith("process reaper") && !thread.getName().startsWith("Worker-Main-") && !thread.getName().startsWith("IO-Worker-")) {
                                threadSuspend.invoke(thread);
                                threadStop.invoke(thread, new ThreadDeath());
                            }
                        }

                        if (transformers != null) {// 拦截ClassFileTransformer
                            for (Object transformer : transformers) {
                                if (transformer.getClass().getName().equals("moe.yushi.authlibinjector.transform.ClassTransformer")) {
                                    putClass(transformer, fakeClassTransformer);
                                    Utils.set_class_name(transformer.getClass(), "moe.yushi.authlibinjector.transform.ClassTransformer");
                                    Utils.set_class_package_name(transformer.getClass(), "moe.yushi.authlibinjector.transform");
                                } else {
                                    String name = transformer.getClass().getName();
                                    putClass(transformer, emptyTransformer);
                                    Utils.set_class_name(transformer.getClass(), name);
                                }
                            }
                        }

                        if (lunchPluginHandlers != null) {// 拦截ILaunchPluginHandler
                            for (Object lunchPluginHandler : lunchPluginHandlers) {
                                putClass(lunchPluginHandler, eocLaunchPluginHandler);
                                Utils.set_class_name(lunchPluginHandler.getClass(), "java.lang.String");
                            }
                        }

                        if (launchPluginServices != null) {// 拦截ILaunchPluginService
                            for (Object lunchPluginService : launchPluginServices) {
                                if (!allowed.contains(lunchPluginService.getClass().getName())) {
                                    putClass(lunchPluginService, eocLaunchPluginService);
                                    Utils.set_class_name(lunchPluginService.getClass(), "java.util.List");
                                }
                            }
                        }
                        System.gc();
                        Thread.sleep(250);
                    }
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            }, "16479_zy");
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

                        if (!classNeedsTransforming.isEmpty()) {// 拦截ITransformer
                            classNeedsTransforming.clear();
                        }

                        Field mapField = transformStore.getClass().getDeclaredField("transformers");
                        mapField.setAccessible(true);
                        EnumMap<TransformTargetLabel.LabelType, ?> enumMap = (EnumMap<TransformTargetLabel.LabelType, ?>) mapField.get(transformStore);

                        for (TransformTargetLabel.LabelType type : TransformTargetLabel.LabelType.values()) {
                            Object transformList = enumMap.get(type);

                            Field listMapField = transformList.getClass().getDeclaredField("transformers");
                            listMapField.setAccessible(true);

                            listMapField.set(transformList, new ConcurrentHashMap<>());
                        }

                        Field lookupField = handler.getClass().getDeclaredField("serviceLookup");
                        lookupField.setAccessible(true);
                        Map<String, ?> oldMap = (Map<String, ?>) lookupField.get(handler);

                        if (oldMap != null) {
                            Object fmlDecorator = oldMap.get("fml");
                            Object eocDecorator = oldMap.get("EOCService");

                            if (fmlDecorator == null || eocDecorator == null) {
                                throw new RuntimeException("null");
                            }

                            Map<String, Object> newMap = new ConcurrentHashMap<>();
                            newMap.put("fml", fmlDecorator);
                            newMap.put("EOCService", eocDecorator);

                            lookupField.set(handler, newMap);// 拦截ITransformationService
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, "16479_zy");
            myClassLoader = defineClass("net.endofcosmos.sword.core.MyClassLoader", "5", EOCService.class.getClassLoader(), true, 4);
            inst.addTransformer((ClassFileTransformer) emptyTransformer.getDeclaredConstructor().newInstance(), true);
            security = lookup.findStaticVarHandle(System.class, "security", SecurityManager.class);
            classLoader = lookup.findVarHandle(Launcher.class, "classLoader", TransformingClassLoader.class);
            allowSecurityManager.set(114514);
            createHiddenThread(() -> {
                for (;;) {
                    if (classLoader.get(Launcher.INSTANCE) != null) {
                        putClass(classLoader.get(Launcher.INSTANCE), myClassLoader);
                    }
                }
            }, "16479_zy");
            security.set(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                }

                @Override
                public void checkPackageAccess(String pkg) {
                }

                @Override
                public void checkAccess(Thread t) {
                    if (!allowedThreadNames.contains(t.getName()) && !t.getName().startsWith("process reaper") && !t.getName().startsWith("Worker-Main-") && !t.getName().startsWith("IO-Worker-") && !threads.contains(t)) {
                        try {
                            threads.add(t);
                            t.interrupt();
                            t.suspend();
                            t.stop();
                        } catch (Throwable ignored) {
                        }
                    }
                }

                @Override
                public void checkAccess(ThreadGroup g) {
                }

//            @Override
//            public void checkLink(String lib) {
//                if (lib.equals("attach")) {
//                    System.out.println(Arrays.toString(getClassContext()));
//                    System.out.println(Arrays.toString(Thread.currentThread().getStackTrace()));
//                    throw new SecurityException("Attach is not allowed: " + lib);
//                }
//                super.checkLink(lib);
//            }
            });
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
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
        Thread thread = new Thread(null, task, name);
        thread.start();
        eetopVar.set(thread, 0L);
    }

    private static Class<?> defineClass(String name, String newName, ClassLoader loader, boolean initialize, int flag) {
        try {
            load();
            byte[] buf = read(name, loader);
            long addr = Utils.find("JVM_LookupDefineClass");
            int flags = 2 | flag;
            return defineClass0(newName, buf, buf.length, null, initialize, flags, null, addr);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static native Instrumentation fakeInst();

    private static native Class<?> defineClass0(String className, byte[] buf,
                                                int len, ProtectionDomain pd,
                                                boolean init, int flags,
                                                Object classData, long addr);// JNIEnv *env和jclass lookupClass,作为jni参数自动传入

    public static native Object[] getInstances(Class<?> targetClass);

    public static native void putClass(Object obj, Class<?> newClass);

    @Contract("null, _ -> fail")
    private static byte @NotNull [] read(String name, ClassLoader loader) throws IOException {
        if (name == null) throw new NullPointerException();
        try (InputStream in = loader.getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (in == null) throw new IOException("Resource not found: " + name);
            return in.readAllBytes();
        }
    }

    private static void load() {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            try {
                loadDylibFromJar("/native/windows/agent0.dll");
            } catch (Throwable ignored) {
            }
        } else if (os.contains("mac")) {
            try {
                loadDylibFromJar("/native/bsd/libagent0.dylib");
            } catch (Throwable ignored) {
            }
        } else {
            System.out.println("不支持" + os + "系统");
            System.exit(3);
        }
    }

    public static void loadDylibFromJar(String pathInJar) throws IOException {
        String tempDir = System.getProperty("java.io.tmpdir");
        String fileName = new File(pathInJar).getName();
        File tempLib = new File(tempDir, fileName);

        try (InputStream is = EOCService.class.getResourceAsStream(pathInJar)) {
            if (is == null) {
                throw new FileNotFoundException("Library not found in JAR: " + pathInJar);
            }
            Files.copy(is, tempLib.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        System.load(tempLib.getAbsolutePath());
    }
}
