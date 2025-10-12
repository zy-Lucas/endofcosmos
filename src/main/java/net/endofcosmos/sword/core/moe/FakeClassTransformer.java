package net.endofcosmos.sword.core.moe;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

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
        return classfileBuffer;
    }
}
