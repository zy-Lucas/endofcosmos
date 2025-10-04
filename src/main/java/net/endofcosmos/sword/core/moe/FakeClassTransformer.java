package net.endofcosmos.sword.core.moe;

import net.endofcosmos.sword.core.EmptyTransformer;
import org.objectweb.asm.*;

import java.io.File;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.net.URL;
import java.security.ProtectionDomain;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import static org.objectweb.asm.Opcodes.*;

public class FakeClassTransformer implements ClassFileTransformer {

    public final List<TransformUnit> units = new CopyOnWriteArrayList<>();
    public final List<ClassLoadingListener> listeners = new CopyOnWriteArrayList<>();
    public final PerformanceMetrics performanceMetrics = new PerformanceMetrics();
    private String[] ignores = new String[0];

    private class TransformHandle {

        private class TransformContextImpl implements TransformContext {

            public boolean modifiedMark;
            public boolean callbackMetafactoryRequested = false;

            @Override
            public void markModified() {
                modifiedMark = true;
            }

            @Override
            public List<String> getStringConstants() {
                return new ArrayList<>();
            }

            @Override
            public String getClassName() {
                return className;
            }

            @Override
            public boolean isInterface() {
                return TransformHandle.this.isInterface();
            }

            @Override
            public void invokeCallback(MethodVisitor mv, Class<?> owner, String methodName) {
            }

            @Override
            public void addGeneratedMethod(String name, Consumer<ClassVisitor> generator) {
            }
        }

        private final String className;
        private final ClassLoader classLoader;
        private byte[] classBuffer;
        private ClassReader cachedClassReader;
        private List<String> cachedConstants;

        private List<TransformUnit> appliedTransformers;
        private boolean addCallbackMetafactory = false;
        private Map<String, Consumer<ClassVisitor>> generatedMethods;

        public TransformHandle(ClassLoader classLoader, String className, byte[] classBuffer) {
            this.className = className;
            this.classBuffer = classBuffer;
            this.classLoader = classLoader;
        }

        private ClassReader getClassReader() {
            return new ClassReader(classBuffer);
        }

        private boolean isInterface() {
            return false;
        }

        private List<String> getStringConstants() {
            return new ArrayList<>();
        }

        private int getClassVersion() {
            return 10;
        }

        public void accept(TransformUnit... units) {
        }

        private void injectCallbackMetafactory() {
        }

        private void injectGeneratedMethods() {
        }

        private void updateClassBuffer(byte[] buf) {
            classBuffer = buf;
            cachedClassReader = null;
            cachedConstants = null;
        }

        public Optional<byte[]> finish() {
            return Optional.empty();
        }

        public List<TransformUnit> getAppliedTransformers() {
            return new ArrayList<>();
        }

        public byte[] getFinalResult() {
            return classBuffer;
        }
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {
        String fileName = className.replace('.', '/').concat(".class");
        URL resource = loader.getResource(fileName);
        boolean flag = false;
        String path = null;
        if (resource != null) {
            path = resource.getPath();
            int bang = path.lastIndexOf('!');
            if (bang >= 0) path = path.substring(0, bang);
            String parent = new File(path).getParentFile().getName();
            flag = parent.equals("mods");
        }
        if (flag) {
            ClassReader classReader = new ClassReader(classfileBuffer);
            ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            ClassVisitor classVisitor = new EmptyTransformer.ZyClassVisitor(ASM7, classWriter, className);
            classReader.accept(classVisitor, 0);
            return classWriter.toByteArray();
        }
        return classfileBuffer;
    }

    private static List<String> extractStringConstants(ClassReader reader) {
        return new ArrayList<>();
    }

    public void setIgnores(Collection<String> newIgnores) {
        ignores = newIgnores.toArray(ignores);
    }

    @Override
    public byte[] transform(Module module, ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        String fileName = className.replace('.', '/').concat(".class");
        URL resource = loader.getResource(fileName);
        boolean flag = false;
        String path = null;
        if (resource != null) {
            path = resource.getPath();
            int bang = path.lastIndexOf('!');
            if (bang >= 0) path = path.substring(0, bang);
            String parent = new File(path).getParentFile().getName();
            flag = parent.equals("mods");
        }
        if (flag) {
            ClassReader classReader = new ClassReader(classfileBuffer);
            ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            ClassVisitor classVisitor = new EmptyTransformer.ZyClassVisitor(ASM7, classWriter, className);
            classReader.accept(classVisitor, 0);
            return classWriter.toByteArray();
        }
        return classfileBuffer;
    }

    public static class ZyClassVisitor extends ClassVisitor {
        public final String className;

        public ZyClassVisitor(int api, ClassVisitor classVisitor, String className) {
            super(api, classVisitor);
            this.className = className;
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            if (!className.startsWith("net/endofcosmos")) {
                if ((access & ACC_ABSTRACT) != 0) {
                    //System.out.println("跳过抽象: " + name + ", Descriptor: " + descriptor);
                    return super.visitMethod(access, name, descriptor, signature, exceptions);
                }
                if (name.startsWith("<")) {
                    //System.out.println("跳过初始化: " + name + ", Descriptor: " + descriptor);
                    return super.visitMethod(access, name, descriptor, signature, exceptions);
                }

                int newAccess = access & ~(ACC_FINAL | ACC_VARARGS | ACC_SYNTHETIC | ACC_NATIVE);

                MethodVisitor mv = cv.visitMethod(newAccess, name, descriptor, signature, exceptions);
                mv.visitCode();
                Type returnType = Type.getReturnType(descriptor);
                visit0(returnType, mv, className, name, descriptor);
                //System.out.println("类: " + className + ", 方法: " + name + ", 描述: " + descriptor + ", 标志: " + access + ", 签名: " + (signature != null ? signature : "null") + ", 其他: " + Arrays.toString(exceptions));
                mv.visitMaxs(1, 1);
                mv.visitEnd();
                return null;
            }
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }

        public static void visit0(Type returnType, MethodVisitor mv, String className, String name, String descriptor) {
            switch (returnType.getSort()) {
                case Type.VOID:
                    mv.visitInsn(Opcodes.RETURN);
                    break;
                case Type.INT, Type.CHAR, Type.SHORT, Type.BYTE, Type.BOOLEAN:
                    mv.visitInsn(Opcodes.ICONST_0);
                    mv.visitInsn(Opcodes.IRETURN);
                    break;
                case Type.FLOAT:
                    mv.visitInsn(Opcodes.FCONST_0);
                    mv.visitInsn(Opcodes.FRETURN);
                    break;
                case Type.LONG:
                    mv.visitInsn(Opcodes.LCONST_0);
                    mv.visitInsn(Opcodes.LRETURN);
                    break;
                case Type.DOUBLE:
                    mv.visitInsn(Opcodes.DCONST_0);
                    mv.visitInsn(Opcodes.DRETURN);
                    break;
//                case Type.ARRAY:
//                    int dims = returnType.getDimensions();
//                    if (dims == 1) {
//                        mv.visitInsn(ICONST_0);
//                        mv.visitTypeInsn(ANEWARRAY, returnType.getElementType().getInternalName());
//                    } else {
//                        for (int i = 0; i < dims; i++) mv.visitInsn(ICONST_0);
//                        mv.visitMultiANewArrayInsn(returnType.getDescriptor(), dims);
//                    }
//                    mv.visitInsn(ARETURN);
//                    break;
                case Type.OBJECT:
                    String internalName = returnType.getInternalName();
                    switch (internalName) {
                        case "java/util/List":
                            mv.visitMethodInsn(INVOKESTATIC, "java/util/Collections", "emptyList", "()Ljava/util/List;", false);
                            mv.visitInsn(ARETURN);
                            break;
                        case "java/util/Map", "java/util/HashMap":
                            mv.visitMethodInsn(INVOKESTATIC, "java/util/Collections", "emptyMap", "()Ljava/util/Map;", false);
                            mv.visitInsn(ARETURN);
                            break;
                        case "java/util/Set", "java/util/HashSet":
                            mv.visitMethodInsn(INVOKESTATIC, "java/util/Collections", "emptySet", "()Ljava/util/Set;", false);
                            mv.visitInsn(ARETURN);
                            break;
                        case "java/util/Vector":
                            mv.visitInsn(ICONST_0);
                            mv.visitTypeInsn(NEW, "java/util/Vector");
                            mv.visitInsn(DUP);
                            mv.visitInsn(ICONST_0);
                            mv.visitMethodInsn(INVOKESPECIAL, "java/util/Vector", "<init>", "(I)V", false);
                            mv.visitInsn(ARETURN);
                            break;
                        case "java/util/Optional":
                            mv.visitMethodInsn(INVOKESTATIC, "java/util/Optional", "empty", "()Ljava/util/Optional;", false);
                            mv.visitInsn(ARETURN);
                            break;
                        default:
                            throw new IllegalArgumentException("不支持: " + returnType + " 在: " + name + ", 类: " + className + ", 描述: " + descriptor);
                    }
                    break;
                default:
                    throw new IllegalArgumentException("不支持: " + returnType + " 在: " + name + ", 类: " + className + ", 描述: " + descriptor);
            }
        }
    }
}
