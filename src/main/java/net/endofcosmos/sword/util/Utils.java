package net.endofcosmos.sword.util;

import net.endofcosmos.sword.natives.Native;
import org.jetbrains.annotations.NotNull;
import sun.misc.Unsafe;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.ref.SoftReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.Executor;

public class Utils {
    private static final SoftReference<List<Path>>[] CACHED = new SoftReference[1];
    private static final MethodHandles.Lookup lookup;
    private static final MethodHandle objectFieldOffsetInternal;
    private static final MethodHandle native_library_impl_constructor;
    private static final MethodHandle open;
    private static final MethodHandle find;
    private static final Object internalUNSAFE;
    public static final Object native_library_impl_o;
    public static final Class<?> native_library_impl;
    public static final VarHandle eetopVar;
    public static final VarHandle class_name;
    public static final VarHandle class_module;
    public static final VarHandle class_loader;
    public static final VarHandle class_data;
    public static final VarHandle class_package_name;
    public static final VarHandle class_reflection_data;
    public static final VarHandle allowSecurityManager;
    public static final Unsafe UNSAFE;
    public static final Runnable runnable = () -> {};
    public static final Executor executor = command -> {};

    static {
        Unsafe instance = null;
        try {
            Constructor<Unsafe> c = Unsafe.class.getDeclaredConstructor();
            c.setAccessible(true);
            instance = c.newInstance();
        } catch (Throwable var3) {
            var3.printStackTrace();
        }
        UNSAFE = instance;
        lookup = getFieldValue(MethodHandles.Lookup.class, "IMPL_LOOKUP", MethodHandles.Lookup.class);
        internalUNSAFE = getInternalUNSAFE();
        try {
            Class<?> internalUNSAFEClass = lookup.findClass("jdk.internal.misc.Unsafe");
            native_library_impl = lookup.findClass("jdk.internal.loader.NativeLibraries$NativeLibraryImpl");
            native_library_impl_constructor = lookup.findConstructor(native_library_impl, MethodType.methodType(Void.TYPE, Class.class, String.class, Boolean.TYPE, Boolean.TYPE));
            open = lookup.findVirtual(native_library_impl, "open", MethodType.methodType(Boolean.TYPE));
            find = lookup.findVirtual(native_library_impl, "find", MethodType.methodType(Long.TYPE, String.class));
            native_library_impl_o = native_library_impl_constructor.invoke(Utils.class, find().toString(), false, true);
            open.invoke(native_library_impl_o);
            objectFieldOffsetInternal = lookup.findVirtual(internalUNSAFEClass, "objectFieldOffset", MethodType.methodType(long.class, Field.class)).bindTo(internalUNSAFE);
            eetopVar = lookup.findVarHandle(Thread.class, "eetop", Long.TYPE);
            class_name = lookup.findVarHandle(Class.class, "name", String.class);
            class_module = lookup.findVarHandle(Class.class, "module", Module.class);
            class_loader = lookup.findVarHandle(Class.class, "classLoader", ClassLoader.class);
            class_data = lookup.findVarHandle(Class.class, "classData", Object.class);
            class_package_name = lookup.findVarHandle(Class.class, "packageName", String.class);
            class_reflection_data = lookup.findVarHandle(Class.class, "reflectionData", SoftReference.class);
            allowSecurityManager = lookup.findStaticVarHandle(System.class, "allowSecurityManager", int.class);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public static MethodHandles.Lookup getLookup() {
        return lookup;
    }

    private static Object getInternalUNSAFE() {
        try {
            Class<?> clazz = lookup.findClass("jdk.internal.misc.Unsafe");
            return lookup.findStatic(clazz, "getUnsafe", MethodType.methodType(clazz)).invoke();
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getJarPath(Class<?> clazz) {
        String file = clazz.getProtectionDomain().getCodeSource().getLocation().getPath();
        if (!file.isEmpty()) {
            if (file.startsWith("union:"))
                file = file.substring(6);
            if (file.startsWith("/"))
                file = file.substring(1);
            file = file.substring(0, file.lastIndexOf(".jar") + 4);
            file = file.replaceAll("/", "\\\\");
        }
        return URLDecoder.decode(file, StandardCharsets.UTF_8);
    }

    public static long objectFieldOffset(Field f) {
        try {
            return UNSAFE.objectFieldOffset(f);
        } catch (Throwable e) {
            try {
                return (long) objectFieldOffsetInternal.invoke(f);
            } catch (Throwable t1) {
                t1.printStackTrace();
            }
        }
        return 0L;
    }

    public static <T> T getFieldValue(Object target, String fieldName, Class<T> clazz) {
        try {
            return getFieldValue(target.getClass().getDeclaredField(fieldName), target, clazz);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> T getFieldValue(Class<?> target, String fieldName, Class<T> clazz) {
        try {
            return getFieldValue(target.getDeclaredField(fieldName), (Object) null, clazz);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static <T> T getFieldValue(Field f, Object target, Class<T> clazz) {
        try {
            long offset;
            if (Modifier.isStatic(f.getModifiers())) {
                target = UNSAFE.staticFieldBase(f);
                offset = UNSAFE.staticFieldOffset(f);
            } else offset = objectFieldOffset(f);
            return (T) UNSAFE.getObject(target, offset);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }


    public static void setFieldValue(Object target, String fieldName, Object value) {
        try {
            setFieldValue(target.getClass().getDeclaredField(fieldName), target, value);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static void setFieldValue(Field f, Object target, Object value) {
        try {
            long offset;
            if (Modifier.isStatic(f.getModifiers())) {
                target = UNSAFE.staticFieldBase(f);
                offset = UNSAFE.staticFieldOffset(f);
            } else offset = objectFieldOffset(f);
            UNSAFE.putObject(target, offset, value);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static void putObjectVolatile(Object target, String fieldName, Object newValue) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            long offset = UNSAFE.objectFieldOffset(field);
            UNSAFE.putObjectVolatile(target, offset, newValue);
        } catch (Throwable t) {
            throw new RuntimeException("Unsafe put failed", t);
        }
    }

    // 使用时请保证传入的新类继承自对象原本的类，或者结构与原本类完全一致，不然会发生不可控的段错误
    public static void putClass(Object o, Class<?> classes) {
        if (o == null || classes == null || o.getClass() == classes) return;
        try {
            Method m = UNSAFE.getClass().getDeclaredMethod("ensureClassInitialized", Class.class);
            m.invoke(UNSAFE, classes);

            int klass_ptr = UNSAFE.getIntVolatile(UNSAFE.allocateInstance(classes), UNSAFE.addressSize());
            UNSAFE.putIntVolatile(o, UNSAFE.addressSize(), klass_ptr);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void printAllFields(Class<?> clazz) {
        if (clazz == null) return;
        System.out.println("【Class】 " + clazz.getName());
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            Field[] fs = c.getDeclaredFields();
            if (fs.length == 0) continue;
            System.out.println("  继承自 " + c.getSimpleName() + "：");
            for (Field f : fs) {
                f.setAccessible(true);
                int mod = f.getModifiers();
                System.out.printf("    %s %s %s %s = %s%n",
                        Modifier.toString(mod),
                        f.getType().getSimpleName(),
                        f.getName(),
                        isStatic(mod) ? "(static)" : "",
                        valueToString(f, mod)
                );
            }
        }
    }

    public static byte[] getClassByte(Class<?> clazz) throws IOException {
        String resource = clazz.getName().replace('.', '/') + ".class";
        try (InputStream in = clazz.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Resource not found: " + resource);
            return in.readAllBytes();
        }
    }

    private static boolean isStatic(int mod) {
        return Modifier.isStatic(mod);
    }

    private static String valueToString(Field f, int mod) {
        try {
            if (isStatic(mod)) {
                return String.valueOf(f.get(null));
            } else {
                return "<non-static>";
            }
        } catch (IllegalAccessException e) {
            return "<access error>";
        }
    }

    public static void createHiddenThread(Runnable task, String name) {
        Thread thread = new Thread((ThreadGroup)null, task, name);
        thread.start();
        eetopVar.set(thread, 0L);
    }

    public static void set_class_name(Class<?> clazz, String new_name) {
        class_name.set(clazz, new_name);
    }

    public static String get_class_name(Class<?> clazz) {
        return (String) class_name.get(clazz);
    }

    public static void set_class_module(Class<?> clazz, Module new_class_module) {
        class_module.set(clazz, new_class_module);
    }

    public static Module get_class_module(Class<?> clazz) {
        return (Module) class_module.get(clazz);
    }

    public static void set_class_loader(Class<?> clazz, ClassLoader new_class_loader) {
        class_loader.set(clazz, new_class_loader);
    }

    public static ClassLoader get_class_loader(Class<?> clazz) {
        return (ClassLoader) class_loader.get(clazz);
    }

    public static void set_class_data(Class<?> clazz, Object new_class_data) {
        class_data.set(clazz, new_class_data);
    }

    public static Object get_class_data(Class<?> clazz) {
        return class_data.get(clazz);
    }

    public static void set_class_package_name(Class<?> clazz, String new_package_name) {
        class_package_name.set(clazz, new_package_name);
    }

    public static String get_class_package_name(Class<?> clazz) {
        return (String) class_package_name.get(clazz);
    }

    public static Path find() {
        List<Path> cached = CACHED[0] == null ? null : CACHED[0].get();
        if (cached != null && !cached.isEmpty()) return cached.get(0);

        Path javaHome = Paths.get(System.getProperty("java.home"));
        List<Path> hits = new ArrayList<>();

        try {
            Files.walk(javaHome, 10)
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        return name.equals("jvm.dll") ||
                                name.equals("libjvm.so") ||
                                name.equals("libjvm.dylib");
                    })
                    .forEach(hits::add);
        } catch (IOException ignore) {}

        if (hits.isEmpty()) {
            Path root = Files.isDirectory(javaHome.resolve("jre")) ? javaHome.resolve("jre") : javaHome;
            for (String rel : candidates()) {
                Path p = root.resolve(rel);
                if (Files.isRegularFile(p)) hits.add(p);
            }
        }

        if (hits.isEmpty())
            throw new IllegalStateException("jvm not found under " + javaHome);

        Path best = hits.get(0).toAbsolutePath().normalize();
        CACHED[0] = new SoftReference<>(Collections.singletonList(best));
        return best;
    }

    private static List<String> candidates() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.contains("win"))  return Arrays.asList("bin/server/jvm.dll", "bin/client/jvm.dll");
        if (os.contains("mac"))  return Collections.singletonList("lib/server/libjvm.dylib");
        return Arrays.asList("lib/server/libjvm.so",
                "lib/amd64/server/libjvm.so",
                "lib/i386/server/libjvm.so");
    }

    public static long find(String entry) {
        try {
            return (long) find.invoke(native_library_impl_o, entry);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    public static long find0(String entry) {
        return UNSAFE.getLong(Native.lookupInSelf(entry));
    }

    public static File copyFileFromJar(String pathInJar) throws IOException {
        String tempDir = System.getProperty("java.io.tmpdir");
        String fileName = new File(pathInJar).getName();
        File tempLib = new File(tempDir, fileName);

        try (InputStream is = Native.class.getResourceAsStream(pathInJar)) {
            if (is == null) {
                throw new FileNotFoundException("File not found in JAR: " + pathInJar);
            }
            Files.copy(is, tempLib.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        return tempLib;
    }

    public static @NotNull Executor getExecutor() {
        return command -> {};
    }
}
