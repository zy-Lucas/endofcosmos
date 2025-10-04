package net.endofcosmos.sword.core.moe;

import org.objectweb.asm.ClassVisitor;

import java.util.Optional;

public interface TransformUnit {
    Optional<ClassVisitor> transform(ClassLoader classLoader, String className, ClassVisitor writer, TransformContext context);
}
