package net.endofcosmos.sword.core;

import com.sun.tools.attach.VirtualMachine;
import sun.misc.Unsafe;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class ZzyLoad {
    private static final Unsafe UNSAFE = getUnsafe();

    private static Unsafe getUnsafe() {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get Unsafe instance", e);
        }
    }

    public static void setStaticFinalField(Class<?> clazz, String fieldName, Object value) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            long offset = UNSAFE.staticFieldOffset(field);
            UNSAFE.putBoolean(clazz, offset, (boolean) value);
        } catch (NoSuchFieldException e) {
            System.err.println("Field " + fieldName + " not found in class " + clazz.getName());
        } catch (Exception e) {
            throw new RuntimeException("Failed to set static final field: " + fieldName, e);
        }
    }

    public static void load() {
        try {
            setStaticFinalField(Class.forName("sun.tools.attach.HotSpotVirtualMachine"), "ALLOW_ATTACH_SELF", true);
        } catch (ClassNotFoundException e) {
        }

        String currentJarPath = ZzyLoad.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        try {
            currentJarPath = URLDecoder.decode(currentJarPath, StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("Failed to decode current JAR path: " + e.getMessage());
            return;
        }

        int jarIndex = currentJarPath.indexOf(".jar");
        if (jarIndex != -1) {
            currentJarPath = currentJarPath.substring(0, jarIndex + 4);
        }

        File currentJarFile = new File(currentJarPath);

        if (!currentJarFile.exists()) {
            return;
        }

        try {
            VirtualMachine vm = VirtualMachine.attach(String.valueOf(ProcessHandle.current().pid()));
            vm.loadAgent(currentJarPath);
            vm.detach();
            System.out.println("Load success");
        } catch (Exception e) {
            System.err.println("Failed to load Java Agent: " + e.getMessage());
            e.printStackTrace();
        }
    }
}