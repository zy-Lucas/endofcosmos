package net.endofcosmos.sword.core.moe;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;

import java.util.List;
import java.util.function.Consumer;

public interface TransformContext {
    String getClassName();

    boolean isInterface();

    void markModified();

    List<String> getStringConstants();

    void invokeCallback(MethodVisitor mv, Class<?> owner, String methodName);

    void addGeneratedMethod(String name, Consumer<ClassVisitor> generator);
}
