package net.endofcosmos.sword.core;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.ModuleLayerHandler;
import cpw.mods.modlauncher.TransformStore;
import cpw.mods.modlauncher.TransformingClassLoader;
import net.endofcosmos.sword.natives.Native;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.CRC32;

public class MyClassLoader extends TransformingClassLoader {
    public MyClassLoader(TransformStore transformStore, LaunchPluginHandler pluginHandler, ModuleLayerHandler moduleLayerHandler) {
        super(transformStore, pluginHandler, moduleLayerHandler);
    }

    @Override
    protected byte[] maybeTransformClassBytes(byte[] bytes, String name, String context) {
        if (name.replace('.', '/').startsWith("net/endofcosmos") && !name.equals("net.endofcosmos.sword.mc.classes.MyItemInHandRenderer$1")) {
            byte[] mBytes = super.maybeTransformClassBytes(bytes, name, context);
            try {
                mBytes = Native.read(name, this);
            } catch (IOException ignored) {
            }
//            String path = String.valueOf(Objects.requireNonNull(this.getResource(name.replace(".", "/").concat(".class"))));
//            path = path.replaceAll("%[^!]*!", "!");
//            System.out.println(path);
//            overrideClassForJar(path, new byte[100]);
            return mBytes;
        }
//        String fileName = name.replace('.', '/').concat(".class");
//        URL resource = this.getResource(fileName);
//        boolean flag = false;
//        String path;
//        if (resource != null) {
//            path = resource.getPath();
//            int bang = path.lastIndexOf('!');
//            if (bang >= 0) path = path.substring(0, bang);
//            String parent = new File(path).getParentFile().getName();
//            flag = parent.equals("mods");
//        }
//        if (flag) {
//            try {
//                ClassReader classReader = new ClassReader(bytes);
//                ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
//                ClassVisitor classVisitor = new EmptyTransformer.ZyClassVisitor(ASM7, classWriter, name.replace('.', '/'));
//                classReader.accept(classVisitor, 0);
//                return super.maybeTransformClassBytes(classWriter.toByteArray(), name, context);
//            } catch (Throwable throwable) {
//                return super.maybeTransformClassBytes(bytes, name, context);
//            }
//        }
        return super.maybeTransformClassBytes(bytes, name, context);
    }

    private void overrideClassForJar(String path, byte[] codeBytes) {
        try {
            if (!path.contains("!/")) {
                if (path.endsWith(".class")) {
                    try {
                        Files.write(Paths.get(path), codeBytes);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            String origin = path.replace("union:", "");
            String[] paths = origin.split("!/");
            String jar = paths[0];
            String secondJar = paths.length == 3 ? paths[1] : "NULL";
            String target = jar + ".target";
            int index = jar.lastIndexOf(File.separator);
            String bk = jar.substring(0, index + 1) + "." + jar.substring(index + 1) + ".bk";
            String classPath = paths.length == 2 ? paths[1] : paths[2];

            byte[] bytes = new byte[1024];
            int count;
            JarEntry jarEntry;
            JarInputStream jarInputStream = new JarInputStream(new FileInputStream(jar));
            Manifest manifest = getManifest(new JarInputStream(new FileInputStream(jar)));
            JarOutputStream jarOutputStream = manifest == null ?
                    new JarOutputStream(new FileOutputStream(target))
                    : new JarOutputStream(new FileOutputStream(target), manifest);
            while((jarEntry = jarInputStream.getNextJarEntry()) != null) {
                if (jarEntry.getName().equals("META-INF/MANIFEST.MF")) {
                    continue;
                }
                if (jarEntry.getName().equals(secondJar)) {
                    System.out.println(String.format("替换jar: %s", jarEntry.getName()));
                    ByteArrayOutputStream readByteArrayOutputStream = new ByteArrayOutputStream();
                    while ((count = jarInputStream.read(bytes)) != -1) {
                        readByteArrayOutputStream.write(bytes, 0, count);
                    }
                    JarInputStream jarInputStream2 = new JarInputStream(new ByteArrayInputStream(readByteArrayOutputStream.toByteArray()));
                    manifest = getManifest(new JarInputStream(new ByteArrayInputStream(readByteArrayOutputStream.toByteArray())));
                    ByteArrayOutputStream writeByteArrayOutputStream = new ByteArrayOutputStream();
                    JarOutputStream jarOutputStream2 = manifest == null ?
                            new JarOutputStream(writeByteArrayOutputStream)
                            : new JarOutputStream(writeByteArrayOutputStream, manifest);
                    JarEntry jarEntry2;
                    while((jarEntry2 = jarInputStream2.getNextJarEntry()) != null) {
                        if (jarEntry2.getName().equals("META-INF/MANIFEST.MF")) {
                            continue;
                        }
                        if (jarEntry2.getName().equals(classPath)) {
                            JarEntry newJarEntry = new JarEntry(jarEntry2.getName());
                            newJarEntry.setMethod(JarEntry.STORED);
                            newJarEntry.setCompressedSize(codeBytes.length);
                            newJarEntry.setSize(codeBytes.length);
                            CRC32 crc = new CRC32();
                            crc.reset();
                            crc.update(codeBytes);
                            newJarEntry.setCrc(crc.getValue());
                            jarOutputStream2.putNextEntry(newJarEntry);
                            jarOutputStream2.write(codeBytes);
                            System.out.println(String.format("替换内部jar: %s 中的class: %s", jarEntry.getName(), jarEntry2.getName()));
                        } else {
                            jarOutputStream2.putNextEntry(jarEntry2);
                            while ((count = jarInputStream2.read(bytes)) != -1) {
                                jarOutputStream2.write(bytes, 0, count);
                            }
                        }
                        jarOutputStream2.closeEntry();
                        jarInputStream2.closeEntry();
                    }
                    jarOutputStream2.close();
                    jarInputStream2.close();
                    JarEntry newJarEntry = new JarEntry(jarEntry.getName());
                    newJarEntry.setMethod(JarEntry.STORED);
                    newJarEntry.setCompressedSize(writeByteArrayOutputStream.size());
                    newJarEntry.setSize(writeByteArrayOutputStream.size());
                    CRC32 crc = new CRC32();
                    crc.reset();
                    crc.update(writeByteArrayOutputStream.toByteArray());
                    newJarEntry.setCrc(crc.getValue());
                    jarOutputStream.putNextEntry(newJarEntry);
                    jarOutputStream.write(writeByteArrayOutputStream.toByteArray());
                } else {
                    if (jarEntry.getName().equals(classPath)) {
                        JarEntry newJarEntry = new JarEntry(jarEntry.getName());
                        newJarEntry.setMethod(JarEntry.STORED);
                        newJarEntry.setCompressedSize(codeBytes.length);
                        newJarEntry.setSize(codeBytes.length);
                        CRC32 crc = new CRC32();
                        crc.reset();
                        crc.update(codeBytes);
                        newJarEntry.setCrc(crc.getValue());
                        jarOutputStream.putNextEntry(newJarEntry);
                        jarOutputStream.write(codeBytes);
                        System.out.println(String.format("替换class: %s", jarEntry.getName()));
                    } else {
                        jarOutputStream.putNextEntry(jarEntry);
                        while ((count = jarInputStream.read(bytes)) != -1) {
                            jarOutputStream.write(bytes, 0, count);
                        }
                    }
                }
                jarOutputStream.closeEntry();
                jarInputStream.closeEntry();
            }
            jarInputStream.close();
            jarOutputStream.close();

            Files.write(Paths.get(bk), Files.readAllBytes(Paths.get(jar)));
            Files.write(Paths.get(jar), Files.readAllBytes(Paths.get(target)));
            Files.delete(Paths.get(target));
            System.out.println("替换" + jar + "完成，使用结束记得删除它哦！原有jar已备份为" + bk);
        } catch (Throwable e) {
            e.printStackTrace();
        }

    }

    private Manifest getManifest(JarInputStream jarInputStream) throws IOException {
        Manifest manifest = null;
        byte[] bytes = new byte[1024];
        int count;
        JarEntry jarEntry;
        if (jarInputStream.getManifest() == null) {
            while((jarEntry = jarInputStream.getNextJarEntry()) != null) {
                if (jarEntry.getName().equals("META-INF/MANIFEST.MF")) {
                    ByteArrayOutputStream readByteArrayOutputStream = new ByteArrayOutputStream();
                    while ((count = jarInputStream.read(bytes)) != -1) {
                        readByteArrayOutputStream.write(bytes, 0, count);
                    }
                    manifest = new Manifest();
                    manifest.read(new ByteArrayInputStream(readByteArrayOutputStream.toByteArray()));
                    break;
                }
            }
        } else {
            manifest = jarInputStream.getManifest();
        }
        jarInputStream.close();
        return manifest;
    }
}
