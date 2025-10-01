package net.endofcosmos.sword.util;

import net.minecraft.world.entity.player.Player;
import sun.misc.Unsafe;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class Utils {
    static final MethodHandles.Lookup lookup;
    private static MethodHandle objectFieldOffsetInternal;
    private static final Object internalUNSAFE;
    public static final Unsafe UNSAFE = getUnsafe();
    public static List<Player> should_die = new ArrayList<>();
    public static List<Player> should_alive = new ArrayList<>();
    public static boolean should_prptect_screen = false;
    private static final VarHandle eetopVar;

    static {
        lookup = getFieldValue(MethodHandles.Lookup.class, "IMPL_LOOKUP", MethodHandles.Lookup.class);
        internalUNSAFE = getInternalUNSAFE();
        VarHandle temp = null;
        try {
            temp = lookup.findVarHandle(Thread.class, "eetop", Long.TYPE);
            Class<?> internalUNSAFEClass = lookup.findClass("jdk.internal.misc.Unsafe");
            objectFieldOffsetInternal = lookup.findVirtual(internalUNSAFEClass, "objectFieldOffset", MethodType.methodType(long.class, Field.class)).bindTo(internalUNSAFE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        eetopVar = temp;
    }

    public static Unsafe getUnsafe() {
        if (UNSAFE != null)
            return UNSAFE;
        Unsafe instance = null;
        try {
            Constructor<Unsafe> c = Unsafe.class.getDeclaredConstructor();
            c.setAccessible(true);
            instance = c.newInstance();
        } catch (Throwable var3) {
            var3.printStackTrace();
        }
        return instance;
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

    public static void createHiddenThread(Runnable task) {
        Thread thread = new Thread(null, task, task.toString());
        thread.start();
        eetopVar.set(thread, 0L);
    }
}
