package net.endofcosmos.sword.core;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.util.Arrays;

import static org.objectweb.asm.Opcodes.*;

public class ZyClassVisitor extends ClassVisitor {
    public final String className;

    public ZyClassVisitor(int api, ClassVisitor classVisitor, String className) {
        super(api, classVisitor);
        this.className = className;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        if ((access & ACC_ABSTRACT) != 0) {
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }
        if (name.startsWith("lambda$")) {
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }
        if (name.startsWith("<")) {
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }

        int newAccess = access & ~(ACC_FINAL | ACC_VARARGS | ACC_SYNTHETIC | ACC_NATIVE);

        MethodVisitor mv = cv.visitMethod(newAccess, name, descriptor, signature, exceptions);
        mv.visitCode();
        Type returnType = Type.getReturnType(descriptor);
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
        System.out.println("类: " + className + ", 方法: " + name + ", 描述: " + descriptor + ", 标志: " + access + ", 签名: " + (signature != null ? signature : "null") + ", 其他: " + Arrays.toString(exceptions));
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        return null;
    }
}
