/*
 * Javassist, a Java-bytecode translator toolkit.
 * Copyright (C) 1999- Shigeru Chiba. All Rights Reserved.
 *
 * The contents of this file are subject to the Mozilla Public License Version
 * 1.1 (the "License"); you may not use this file except in compliance with
 * the License.  Alternatively, the contents of this file may be used under
 * the terms of the GNU Lesser General Public License Version 2.1 or later,
 * or the Apache License Version 2.0.
 *
 * Software distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 * for the specific language governing rights and limitations under the
 * License.
 */
package net.endofcosmos.sword.agent.javassist.bytecode.analysis;

import net.endofcosmos.sword.agent.javassist.ClassPool;
import net.endofcosmos.sword.agent.javassist.CtClass;
import net.endofcosmos.sword.agent.javassist.NotFoundException;
import net.endofcosmos.sword.agent.javassist.bytecode.*;

/**
 * Executor is responsible for modeling the effects of a JVM instruction on a frame.
 *
 * @author Jason T. Greene
 */
public class Executor implements Opcode {
    private final ConstPool constPool;
    private final ClassPool classPool;
    private final net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type STRING_TYPE;
    private final net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type CLASS_TYPE;
    private final net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type THROWABLE_TYPE;
    private int lastPos;

    public Executor(ClassPool classPool, ConstPool constPool) {
        this.constPool = constPool;
        this.classPool = classPool;

        try {
            STRING_TYPE = getType("java.lang.String");
            CLASS_TYPE = getType("java.lang.Class");
            THROWABLE_TYPE = getType("java.lang.Throwable");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Execute the instruction, modeling the effects on the specified frame and subroutine.
     * If a subroutine is passed, the access flags will be modified if this instruction accesses
     * the local variable table.
     *
     * @param method the method containing the instruction
     * @param pos the position of the instruction in the method
     * @param iter the code iterator used to find the instruction
     * @param frame the frame to modify to represent the result of the instruction
     * @param subroutine the optional subroutine this instruction belongs to.
     * @throws BadBytecode if the bytecode violates the jvm spec
     */
    public void execute(MethodInfo method, int pos, CodeIterator iter, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame, Subroutine subroutine) throws BadBytecode {
        this.lastPos = pos;
        int opcode = iter.byteAt(pos);


        // Declared opcode in order
        switch (opcode) {
            case NOP:
                break;
            case ACONST_NULL:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.UNINIT);
                break;
            case ICONST_M1:
            case ICONST_0:
            case ICONST_1:
            case ICONST_2:
            case ICONST_3:
            case ICONST_4:
            case ICONST_5:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            case LCONST_0:
            case LCONST_1:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG);
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP);
                break;
            case FCONST_0:
            case FCONST_1:
            case FCONST_2:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT);
                break;
            case DCONST_0:
            case DCONST_1:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE);
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP);
                break;
            case BIPUSH:
            case SIPUSH:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            case LDC:
                evalLDC(iter.byteAt(pos + 1),  frame);
                break;
            case LDC_W :
            case LDC2_W :
                evalLDC(iter.u16bitAt(pos + 1), frame);
                break;
            case ILOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case LLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case FLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case DLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case ALOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case ILOAD_0:
            case ILOAD_1:
            case ILOAD_2:
            case ILOAD_3:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, opcode - ILOAD_0, frame, subroutine);
                break;
            case LLOAD_0:
            case LLOAD_1:
            case LLOAD_2:
            case LLOAD_3:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, opcode - LLOAD_0, frame, subroutine);
                break;
            case FLOAD_0:
            case FLOAD_1:
            case FLOAD_2:
            case FLOAD_3:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, opcode - FLOAD_0, frame, subroutine);
                break;
            case DLOAD_0:
            case DLOAD_1:
            case DLOAD_2:
            case DLOAD_3:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, opcode - DLOAD_0, frame, subroutine);
                break;
            case ALOAD_0:
            case ALOAD_1:
            case ALOAD_2:
            case ALOAD_3:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, opcode - ALOAD_0, frame, subroutine);
                break;
            case IALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case AALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, frame);
                break;
            case BALOAD:
            case CALOAD:
            case SALOAD:
                evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case ISTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case LSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case FSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case DSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case ASTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, iter.byteAt(pos + 1), frame, subroutine);
                break;
            case ISTORE_0:
            case ISTORE_1:
            case ISTORE_2:
            case ISTORE_3:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, opcode - ISTORE_0, frame, subroutine);
                break;
            case LSTORE_0:
            case LSTORE_1:
            case LSTORE_2:
            case LSTORE_3:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, opcode - LSTORE_0, frame, subroutine);
                break;
            case FSTORE_0:
            case FSTORE_1:
            case FSTORE_2:
            case FSTORE_3:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, opcode - FSTORE_0, frame, subroutine);
                break;
            case DSTORE_0:
            case DSTORE_1:
            case DSTORE_2:
            case DSTORE_3:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, opcode - DSTORE_0, frame, subroutine);
                break;
            case ASTORE_0:
            case ASTORE_1:
            case ASTORE_2:
            case ASTORE_3:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, opcode - ASTORE_0, frame, subroutine);
                break;
            case IASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case AASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, frame);
                break;
            case BASTORE:
            case CASTORE:
            case SASTORE:
                evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case POP:
                if (frame.pop() == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP)
                    throw new BadBytecode("POP can not be used with a category 2 value, pos = " + pos);
                break;
            case POP2:
                frame.pop();
                frame.pop();
                break;
            case DUP: {
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = frame.peek();
                if (type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP)
                    throw new BadBytecode("DUP can not be used with a category 2 value, pos = " + pos);

                frame.push(frame.peek());
                break;
            }
            case DUP_X1:
            case DUP_X2: {
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = frame.peek();
                if (type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP)
                    throw new BadBytecode("DUP can not be used with a category 2 value, pos = " + pos);
                int end = frame.getTopIndex();
                int insert = end - (opcode - DUP_X1) - 1;
                frame.push(type);

                while (end > insert) {
                    frame.setStack(end, frame.getStack(end - 1));
                    end--;
                }
                frame.setStack(insert, type);
                break;
            }
            case DUP2:
                frame.push(frame.getStack(frame.getTopIndex() - 1));
                frame.push(frame.getStack(frame.getTopIndex() - 1));
                break;
            case DUP2_X1:
            case DUP2_X2: {
                int end = frame.getTopIndex();
                int insert = end - (opcode - DUP2_X1) - 1;
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type1 = frame.getStack(frame.getTopIndex() - 1);
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type2 = frame.peek();
                frame.push(type1);
                frame.push(type2);
                while (end > insert) {
                    frame.setStack(end, frame.getStack(end - 2));
                    end--;
                }
                frame.setStack(insert, type2);
                frame.setStack(insert - 1, type1);
                break;
            }
            case SWAP: {
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type1 = frame.pop();
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type2 = frame.pop();
                if (type1.getSize() == 2 || type2.getSize() == 2)
                    throw new BadBytecode("Swap can not be used with category 2 values, pos = " + pos);
                frame.push(type1);
                frame.push(type2);
                break;
            }

            // Math
            case IADD:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LADD:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FADD:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DADD:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case ISUB:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LSUB:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FSUB:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DSUB:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case IMUL:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LMUL:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FMUL:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DMUL:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case IDIV:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LDIV:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FDIV:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DDIV:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case IREM:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LREM:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case FREM:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case DREM:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;

            // Unary
            case INEG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePeek(frame));
                break;
            case LNEG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePeek(frame));
                break;
            case FNEG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePeek(frame));
                break;
            case DNEG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePeek(frame));
                break;

            // Shifts
            case ISHL:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LSHL:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case ISHR:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LSHR:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case IUSHR:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER,frame);
                break;
            case LUSHR:
                evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;

            // Bitwise Math
            case IAND:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LAND:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case IOR:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LOR:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case IXOR:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case LXOR:
                evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;

            case IINC: {
                int index = iter.byteAt(pos + 1);
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame.getLocal(index));
                access(index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, subroutine);
                break;
            }

            // Conversion
            case I2L:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case I2F:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case I2D:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case L2I:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case L2F:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case L2D:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case F2I:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case F2L:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case F2D:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, frame);
                break;
            case D2I:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame);
                break;
            case D2L:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, frame);
                break;
            case D2F:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, frame);
                break;
            case I2B:
            case I2C:
            case I2S:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame.peek());
                break;
            case LCMP:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            case FCMPL:
            case FCMPG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            case DCMPL:
            case DCMPG:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;

            // Control flow
            case IFEQ:
            case IFNE:
            case IFLT:
            case IFGE:
            case IFGT:
            case IFLE:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                break;
            case IF_ICMPEQ:
            case IF_ICMPNE:
            case IF_ICMPLT:
            case IF_ICMPGE:
            case IF_ICMPGT:
            case IF_ICMPLE:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                break;
            case IF_ACMPEQ:
            case IF_ACMPNE:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                break;
            case GOTO:
                break;
            case JSR:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.RETURN_ADDRESS);
                break;
            case RET:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.RETURN_ADDRESS, frame.getLocal(iter.byteAt(pos + 1)));
                break;
            case TABLESWITCH:
            case LOOKUPSWITCH:
            case IRETURN:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
                break;
            case LRETURN:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, simplePop(frame));
                break;
            case FRETURN:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, simplePop(frame));
                break;
            case DRETURN:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, simplePop(frame));
                break;
            case ARETURN:
                try {
                    CtClass returnType = Descriptor.getReturnType(method.getDescriptor(), classPool);
                    verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(returnType), simplePop(frame));
                } catch (NotFoundException e) {
                   throw new RuntimeException(e);
                }
                break;
            case RETURN:
                break;
            case GETSTATIC:
                evalGetField(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case PUTSTATIC:
                evalPutField(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case GETFIELD:
                evalGetField(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case PUTFIELD:
                evalPutField(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case INVOKEVIRTUAL:
            case INVOKESPECIAL:
            case INVOKESTATIC:
                evalInvokeMethod(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case INVOKEINTERFACE:
                evalInvokeIntfMethod(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case INVOKEDYNAMIC:
                evalInvokeDynamic(opcode, iter.u16bitAt(pos + 1), frame);
                break;
            case NEW:
                frame.push(resolveClassInfo(constPool.getClassInfo(iter.u16bitAt(pos + 1))));
                break;
            case NEWARRAY:
                evalNewArray(pos, iter, frame);
                break;
            case ANEWARRAY:
                evalNewObjectArray(pos, iter, frame);
                break;
            case ARRAYLENGTH: {
                net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type array = simplePop(frame);
                if (! array.isArray() && array != net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.UNINIT)
                    throw new BadBytecode("Array length passed a non-array [pos = " + pos + "]: " + array);
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            }
            case ATHROW:
                verifyAssignable(THROWABLE_TYPE, simplePop(frame));
                break;
            case CHECKCAST:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                frame.push(typeFromDesc(constPool.getClassInfoByDescriptor(iter.u16bitAt(pos + 1))));
                break;
            case INSTANCEOF:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER);
                break;
            case MONITORENTER:
            case MONITOREXIT:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                break;
            case WIDE:
                evalWide(pos, iter, frame, subroutine);
                break;
            case MULTIANEWARRAY:
                evalNewObjectArray(pos, iter, frame);
                break;
            case IFNULL:
            case IFNONNULL:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, simplePop(frame));
                break;
            case GOTO_W:
                break;
            case JSR_W:
                frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.RETURN_ADDRESS);
                break;
        }
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type zeroExtend(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type) {
        if (type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.SHORT || type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.BYTE || type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.CHAR || type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.BOOLEAN)
            return  net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER;

        return type;
    }

    private void evalArrayLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expectedComponent, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type index = frame.pop();
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type array = frame.pop();

        // Special case, an array defined by aconst_null
        // TODO - we might need to be more inteligent about this
        if (array == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.UNINIT) {
            verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index);
            if (expectedComponent == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT) {
                simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.UNINIT, frame);
            } else {
                simplePush(expectedComponent, frame);
            }
            return;
        }

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type component = array.getComponent();

        if (component == null)
            throw new BadBytecode("Not an array! [pos = " + lastPos + "]: " + component);

        component = zeroExtend(component);

        verifyAssignable(expectedComponent, component);
        verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index);
        simplePush(component, frame);
    }

    private void evalArrayStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expectedComponent, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type value = simplePop(frame);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type index = frame.pop();
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type array = frame.pop();

        if (array == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.UNINIT) {
            verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index);
            return;
        }

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type component = array.getComponent();

        if (component == null)
            throw new BadBytecode("Not an array! [pos = " + lastPos + "]: " + component);

        component = zeroExtend(component);

        verifyAssignable(expectedComponent, component);
        verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index);

        // This intentionally only checks for Object on aastore
        // downconverting of an array (no casts)
        // e.g. Object[] blah = new String[];
        //      blah[2] = (Object) "test";
        //      blah[3] = new Integer(); // compiler doesnt catch it (has legal bytecode),
        //                               // but will throw arraystoreexception
        if (expectedComponent == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT) {
            verifyAssignable(expectedComponent, value);
        } else {
            verifyAssignable(component, value);
        }
    }

    private void evalBinaryMath(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expected, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type value2 = simplePop(frame);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type value1 = simplePop(frame);

        verifyAssignable(expected, value2);
        verifyAssignable(expected, value1);
        simplePush(value1, frame);
    }

    private void evalGetField(int opcode, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        String desc = constPool.getFieldrefType(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = zeroExtend(typeFromDesc(desc));

        if (opcode == GETFIELD) {
            net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type objectType = resolveClassInfo(constPool.getFieldrefClassName(index));
            verifyAssignable(objectType, simplePop(frame));
        }

        simplePush(type, frame);
    }

    private void evalInvokeIntfMethod(int opcode, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        String desc = constPool.getInterfaceMethodrefType(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[] types = paramTypesFromDesc(desc);
        int i = types.length;

        while (i > 0)
            verifyAssignable(zeroExtend(types[--i]), simplePop(frame));

        String classInfo = constPool.getInterfaceMethodrefClassName(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type objectType = resolveClassInfo(classInfo);
        verifyAssignable(objectType, simplePop(frame));

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type returnType = returnTypeFromDesc(desc);
        if (returnType != net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.VOID)
            simplePush(zeroExtend(returnType), frame);
    }

    private void evalInvokeMethod(int opcode, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        String desc = constPool.getMethodrefType(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[] types = paramTypesFromDesc(desc);
        int i = types.length;

        while (i > 0)
            verifyAssignable(zeroExtend(types[--i]), simplePop(frame));

        if (opcode != INVOKESTATIC) {
            net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type objectType = resolveClassInfo(constPool.getMethodrefClassName(index));
            verifyAssignable(objectType, simplePop(frame));
        }

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type returnType = returnTypeFromDesc(desc);
        if (returnType != net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.VOID)
            simplePush(zeroExtend(returnType), frame);
    }

    private void evalInvokeDynamic(int opcode, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        String desc = constPool.getInvokeDynamicType(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[] types = paramTypesFromDesc(desc);
        int i = types.length;

        while (i > 0)
            verifyAssignable(zeroExtend(types[--i]), simplePop(frame));

        // simplePop(frame);    // assume CosntPool#REF_invokeStatic

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type returnType = returnTypeFromDesc(desc);
        if (returnType != net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.VOID)
            simplePush(zeroExtend(returnType), frame);
    }

    private void evalLDC(int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        int tag = constPool.getTag(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type;
        switch (tag) {
        case ConstPool.CONST_String:
            type = STRING_TYPE;
            break;
        case ConstPool.CONST_Integer:
            type = net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER;
            break;
        case ConstPool.CONST_Float:
            type = net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT;
            break;
        case ConstPool.CONST_Long:
            type = net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG;
            break;
        case ConstPool.CONST_Double:
            type = net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE;
            break;
        case ConstPool.CONST_Class:
            type = CLASS_TYPE;
            break;
        default:
            throw new BadBytecode("bad LDC [pos = " + lastPos + "]: " + tag);
        }

        simplePush(type, frame);
    }

    private void evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expected, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame, Subroutine subroutine) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = frame.getLocal(index);

        verifyAssignable(expected, type);

        simplePush(type, frame);
        access(index, type, subroutine);
    }

    private void evalNewArray(int pos, CodeIterator iter, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = null;
        int typeInfo = iter.byteAt(pos + 1);
        switch (typeInfo) {
            case T_BOOLEAN:
                type = getType("boolean[]");
                break;
            case T_CHAR:
                type = getType("char[]");
                break;
            case T_BYTE:
                type = getType("byte[]");
                break;
            case T_SHORT:
                type = getType("short[]");
                break;
            case T_INT:
                type = getType("int[]");
                break;
            case T_LONG:
                type = getType("long[]");
                break;
            case T_FLOAT:
                type = getType("float[]");
                break;
            case T_DOUBLE:
                type = getType("double[]");
                break;
            default:
                throw new BadBytecode("Invalid array type [pos = " + pos + "]: " + typeInfo);

        }

        frame.push(type);
    }

    private void evalNewObjectArray(int pos, CodeIterator iter, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        // Convert to x[] format
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = resolveClassInfo(constPool.getClassInfo(iter.u16bitAt(pos + 1)));
        String name = type.getCtClass().getName();
        int opcode = iter.byteAt(pos);
        int dimensions;

        if (opcode == MULTIANEWARRAY) {
            dimensions = iter.byteAt(pos + 3);
        } else {
            name = name + "[]";
            dimensions = 1;
        }

        while (dimensions-- > 0) {
            verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, simplePop(frame));
        }

        simplePush(getType(name), frame);
    }

    private void evalPutField(int opcode, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        String desc = constPool.getFieldrefType(index);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = zeroExtend(typeFromDesc(desc));

        verifyAssignable(type, simplePop(frame));

        if (opcode == PUTFIELD) {
            net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type objectType = resolveClassInfo(constPool.getFieldrefClassName(index));
            verifyAssignable(objectType, simplePop(frame));
        }
    }

    private void evalShift(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expected, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type value2 = simplePop(frame);
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type value1 = simplePop(frame);

        verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, value2);
        verifyAssignable(expected, value1);
        simplePush(value1, frame);
    }

    private void evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expected, int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame, Subroutine subroutine) throws BadBytecode {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = simplePop(frame);

        // RETURN_ADDRESS is allowed by ASTORE
        if (! (expected == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT && type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.RETURN_ADDRESS))
            verifyAssignable(expected, type);
        simpleSetLocal(index, type, frame);
        access(index, type, subroutine);
    }

    private void evalWide(int pos, CodeIterator iter, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame, Subroutine subroutine) throws BadBytecode {
        int opcode = iter.byteAt(pos + 1);
        int index = iter.u16bitAt(pos + 2);
        switch (opcode) {
            case ILOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index, frame, subroutine);
                break;
            case LLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, index, frame, subroutine);
                break;
            case FLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, index, frame, subroutine);
                break;
            case DLOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, index, frame, subroutine);
                break;
            case ALOAD:
                evalLoad(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, index, frame, subroutine);
                break;
            case ISTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, index, frame, subroutine);
                break;
            case LSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.LONG, index, frame, subroutine);
                break;
            case FSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.FLOAT, index, frame, subroutine);
                break;
            case DSTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.DOUBLE, index, frame, subroutine);
                break;
            case ASTORE:
                evalStore(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.OBJECT, index, frame, subroutine);
                break;
            case IINC:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.INTEGER, frame.getLocal(index));
                break;
            case RET:
                verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.RETURN_ADDRESS, frame.getLocal(index));
                break;
            default:
                throw new BadBytecode("Invalid WIDE operand [pos = " + pos + "]: " + opcode);
        }

    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type getType(String name) throws BadBytecode {
        try {
            return net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(classPool.get(name));
        } catch (NotFoundException e) {
            throw new BadBytecode("Could not find class [pos = " + lastPos + "]: " + name);
        }
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[] paramTypesFromDesc(String desc) throws BadBytecode {
        CtClass classes[] = null;
        try {
            classes = Descriptor.getParameterTypes(desc, classPool);
        } catch (NotFoundException e) {
            throw new BadBytecode("Could not find class in descriptor [pos = " + lastPos + "]: " + e.getMessage());
        }

        if (classes == null)
            throw new BadBytecode("Could not obtain parameters for descriptor [pos = " + lastPos + "]: " + desc);

        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[] types = new net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type[classes.length];
        for (int i = 0; i < types.length; i++)
            types[i] = net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(classes[i]);

        return types;
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type returnTypeFromDesc(String desc) throws BadBytecode {
        CtClass clazz = null;
        try {
            clazz = Descriptor.getReturnType(desc, classPool);
        } catch (NotFoundException e) {
            throw new BadBytecode("Could not find class in descriptor [pos = " + lastPos + "]: " + e.getMessage());
        }

        if (clazz == null)
            throw new BadBytecode("Could not obtain return type for descriptor [pos = " + lastPos + "]: " + desc);

        return net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(clazz);
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type simplePeek(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = frame.peek();
        return (type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP) ? frame.getStack(frame.getTopIndex() - 1) : type;
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type simplePop(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) {
        net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type = frame.pop();
        return (type == net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP) ? frame.pop() : type;
    }

    private void simplePush(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Frame frame) {
        frame.push(type);
        if (type.getSize() == 2)
            frame.push(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP);
    }

    private void access(int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type, Subroutine subroutine) {
        if (subroutine == null)
            return;
        subroutine.access(index);
        if (type.getSize() == 2)
            subroutine.access(index + 1);
    }

    private void simpleSetLocal(int index, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type type, Frame frame) {
        frame.setLocal(index, type);
        if (type.getSize() == 2)
            frame.setLocal(index + 1, net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.TOP);
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type resolveClassInfo(String info) throws BadBytecode {
        CtClass clazz = null;
        try {
            if (info.charAt(0) == '[') {
                clazz = Descriptor.toCtClass(info, classPool);
            } else {
                clazz = classPool.get(info);
            }

        } catch (NotFoundException e) {
            throw new BadBytecode("Could not find class in descriptor [pos = " + lastPos + "]: " + e.getMessage());
        }

        if (clazz == null)
            throw new BadBytecode("Could not obtain type for descriptor [pos = " + lastPos + "]: " + info);

        return net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(clazz);
    }

    private net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type typeFromDesc(String desc) throws BadBytecode {
        CtClass clazz = null;
        try {
            clazz = Descriptor.toCtClass(desc, classPool);
        } catch (NotFoundException e) {
            throw new BadBytecode("Could not find class in descriptor [pos = " + lastPos + "]: " + e.getMessage());
        }

        if (clazz == null)
            throw new BadBytecode("Could not obtain type for descriptor [pos = " + lastPos + "]: " + desc);

        return net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type.get(clazz);
    }

    private void verifyAssignable(net.endofcosmos.sword.agent.javassist.bytecode.analysis.Type expected, Type type) throws BadBytecode {
        if (! expected.isAssignableFrom(type))
            throw new BadBytecode("Expected type: " + expected + " Got: " + type + " [pos = " + lastPos + "]");
    }
}
