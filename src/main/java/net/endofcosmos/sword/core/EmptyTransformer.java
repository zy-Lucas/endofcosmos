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
        return classfileBuffer;
    }
}
