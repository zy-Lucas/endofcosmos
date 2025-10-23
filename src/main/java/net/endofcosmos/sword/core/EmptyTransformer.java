package net.endofcosmos.sword.core;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

public class EmptyTransformer implements ClassFileTransformer {
    public EmptyTransformer() {
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        return classfileBuffer;
    }

    @Override
    public byte[] transform(Module module, ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (className.replace('.', '/').startsWith("net/endofcosmos")) {
            throw new IllegalArgumentException("not allowed");
        }
//        String fileName = className.replace('.', '/').concat(".class");
//        URL resource = loader.getResource(fileName);
//        boolean flag = false;
//        String path = null;
//        if (resource != null) {
//            path = resource.getPath();
//            int bang = path.lastIndexOf('!');
//            if (bang >= 0) path = path.substring(0, bang);
//            String parent = new File(path).getParentFile().getName();
//            flag = parent.equals("mods");
//        }
//        if (flag) {
//            ClassReader classReader = new ClassReader(classfileBuffer);
//            ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
//            ClassVisitor classVisitor = new ZyClassVisitor(ASM7, classWriter, className);
//            classReader.accept(classVisitor, ClassReader.SKIP_DEBUG);
//            return classWriter.toByteArray();
//        }
        return classfileBuffer;
    }

}