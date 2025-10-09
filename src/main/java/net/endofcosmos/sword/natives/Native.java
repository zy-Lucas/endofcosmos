package net.endofcosmos.sword.natives;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static net.endofcosmos.sword.util.Utils.getJarPath;

public class Native {
    // 生成一个与premain一样的Instrumentation实例
    public static native Instrumentation fakeInst();

    // 将一个实例的类替换成另一个类
    public static native void putClass(Object obj, Class<?> newClass);

    public static native Class<?> defineClass(ClassLoader loader, String name) throws Throwable;

    public static native Class<?> defineHiddenClass(String name, String new_name, ClassLoader loader, Class<?> lookupClass, boolean initialize, ClassOption... options) throws Throwable;

    public static native byte[] read(String name, ClassLoader loader) throws IOException;

    // 获取一个类的全部实例
    public static native Object[] getInstances(Class<?> targetClass);

    // 这个是坏的
    public static native int getKlassFlags(Class<?> clazz);

    public static native Class<?>[] getLoadedClasses();

    public static native Thread[] getAllThreads();

    // This is only for macOS
    public static native long lookupInSelf(String name);

    public enum ClassOption {
        NESTMATE, STRONG
    }

    static {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            try {
                loadDylibFromJar("/native/windows/agent0.dll");
            } catch (Throwable ignored) {
                try {
                    loadDylibFromJar("/native/windows/agent.dll");
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        } else if (os.contains("mac")) {
            try {
                loadDylibFromJar("/native/bsd/libagent0.dylib");
            } catch (Throwable ignored) {
                try {
                    loadDylibFromJar("/native/bsd/libagent.dylib");
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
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

        try (InputStream is = Native.class.getResourceAsStream(pathInJar)) {
            if (is == null) {
                throw new FileNotFoundException("Library not found in JAR: " + pathInJar);
            }
            Files.copy(is, tempLib.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        System.load(tempLib.getAbsolutePath());
    }
}
