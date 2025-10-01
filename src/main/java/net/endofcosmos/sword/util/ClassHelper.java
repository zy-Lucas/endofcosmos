package net.endofcosmos.sword.util;

import net.endofcosmos.sword.EndOfCosmos;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.security.ProtectionDomain;
import java.util.Objects;
import java.util.Set;

import static net.endofcosmos.sword.util.Utils.UNSAFE;

public final class ClassHelper {
    private static final MethodHandles.Lookup lookup;
    private static final Object JLA_INSTANCE;
    private static final MethodHandle JLA_defineClassMethod;
    private static final MethodHandle lookupConstructor;
    static {
        try {
            Field implLookupField = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
            lookup = (MethodHandles.Lookup) UNSAFE.getObject(UNSAFE.staticFieldBase(implLookupField), UNSAFE.staticFieldOffset(implLookupField));
            JLA_INSTANCE = lookup.unreflectVarHandle(Class.forName("jdk.internal.access.SharedSecrets").getDeclaredField("javaLangAccess")).get();
            JLA_defineClassMethod = lookup.findVirtual(Class.forName("jdk.internal.access.JavaLangAccess"), "defineClass", MethodType.methodType(Class.class, ClassLoader.class, Class.class, String.class, byte[].class, ProtectionDomain.class, Boolean.TYPE, Integer.TYPE, Object.class));
            lookupConstructor = lookup.findConstructor(MethodHandles.Lookup.class, MethodType.methodType(Void.TYPE, Class.class, Class.class, Integer.TYPE));
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    public static Class<?> defineClass(ClassLoader loader, String name) throws Throwable {
        if (loader == null) loader = ClassLoader.getSystemClassLoader();
        return defineClass(loader, name, read(name, loader));
    }

    private static Class<?> defineClass(ClassLoader loader, String name, byte[] bytes) throws Throwable {
        MethodHandle mh = lookup.findVirtual(ClassLoader.class, "defineClass", MethodType.methodType(Class.class, String.class, byte[].class, int.class, int.class));
        return (Class<?>) mh.invokeExact(loader, name, bytes, 0, bytes.length);
    }

    public static Class<?> defineHiddenClass(String name, ClassLoader loader, boolean initialize, ClassOption... options) throws Throwable {
        return defineHiddenClass(read(name, loader), name, initialize, null, null, null, options);
    }

    public static Class<?> defineHiddenClass(byte[] bytes, String name, boolean initialize, Class<?> lookupClass, ClassLoader loader, ProtectionDomain pd, ClassOption... options) throws Throwable {
        Objects.requireNonNull(bytes);
        Set<ClassOption> opts = Set.of(options);
        int flags = 2 | ClassOption.optionsToFlag(opts);
        if (loader == null) loader = ClassLoader.getSystemClassLoader();
        if (loader == ClassLoader.getPlatformClassLoader()) flags |= 8;

        MethodHandles.Lookup lookup = (MethodHandles.Lookup) lookupConstructor.invoke((Class<?>) JLA_defineClassMethod.invoke(JLA_INSTANCE, loader, lookupClass != null ? lookupClass : EndOfCosmos.class, name, bytes, pd, initialize, flags, null), null, 95);
        return lookup.lookupClass();
    }

    public static byte[] read(String name, ClassLoader loader) throws IOException {
        if (name == null) throw new NullPointerException();
        try (InputStream in = loader.getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (in == null) throw new IOException("Resource not found: " + name);
            return in.readAllBytes();
        }
    }

    private ClassHelper() { }
}