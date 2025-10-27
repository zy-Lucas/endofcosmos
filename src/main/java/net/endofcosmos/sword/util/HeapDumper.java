package net.endofcosmos.sword.util;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class HeapDumper {
    private HeapDumper() {}

    public static Path dumpHeap(String fileName) throws Exception {
        Path path = Paths.get(fileName).toAbsolutePath();
        Files.createDirectories(path.getParent());

        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            ObjectName name = new ObjectName("com.sun.management:type=HotSpotDiagnostic");
            server.invoke(name, "dumpHeap",
                    new Object[]{path.toString(), true},
                    new String[]{String.class.getName(), boolean.class.getName()});
            return path;
        } catch (Exception mxEx) {
            System.err.println("MXBean 失败，回退到 jmap: " + mxEx.getMessage());
        }

        String pid = getPid();
        String jmap = findJmap();
        ProcessBuilder pb = new ProcessBuilder(
                jmap, "-dump:format=b,file=" + path, pid);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(p.getInputStream()))) {
            br.lines().forEach(System.out::println);
        }
        int exit = p.waitFor();
        if (exit != 0) {
            throw new IOException("jmap 退出码=" + exit);
        }
        return path;
    }

    private static String getPid() {
        String jvm = ManagementFactory.getRuntimeMXBean().getName(); // pid@host
        return jvm.split("@")[0];
    }

    private static String findJmap() {
        String home = System.getProperty("java.home");
        Path p = Paths.get(home, "bin", "jmap");
        if (Files.isExecutable(p)) {
            return p.toString();
        }

        p = Paths.get(home, "bin", "jmap.exe");
        if (Files.isExecutable(p)) {
            return p.toString();
        }
        throw new IllegalStateException("找不到 jmap，请确认 JDK 安装");
    }

    public static void main(String[] args) throws Exception {
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        Path file = dumpHeap("dump/" + stamp + ".hprof");
        System.out.println("堆转储完成: " + file);
    }
}