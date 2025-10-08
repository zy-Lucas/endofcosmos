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

package net.endofcosmos.sword.agent.javassist;

import net.endofcosmos.sword.agent.javassist.CtMethod.ConstParameter;
import net.endofcosmos.sword.agent.javassist.bytecode.Bytecode;
import net.endofcosmos.sword.agent.javassist.bytecode.ClassFile;
import net.endofcosmos.sword.agent.javassist.bytecode.Descriptor;

class CtNewWrappedConstructor extends net.endofcosmos.sword.agent.javassist.CtNewWrappedMethod {
    private static final int PASS_NONE = net.endofcosmos.sword.agent.javassist.CtNewConstructor.PASS_NONE;
    // private static final int PASS_ARRAY = CtNewConstructor.PASS_ARRAY;
    private static final int PASS_PARAMS = CtNewConstructor.PASS_PARAMS;

    public static net.endofcosmos.sword.agent.javassist.CtConstructor wrapped(net.endofcosmos.sword.agent.javassist.CtClass[] parameterTypes,
                                                  net.endofcosmos.sword.agent.javassist.CtClass[] exceptionTypes,
                                                  int howToCallSuper,
                                                  net.endofcosmos.sword.agent.javassist.CtMethod body,
                                                  ConstParameter constParam,
                                                  net.endofcosmos.sword.agent.javassist.CtClass declaring)
        throws net.endofcosmos.sword.agent.javassist.CannotCompileException
    {
        try {
            net.endofcosmos.sword.agent.javassist.CtConstructor cons = new CtConstructor(parameterTypes, declaring);
            cons.setExceptionTypes(exceptionTypes);
            Bytecode code = makeBody(declaring, declaring.getClassFile2(),
                                     howToCallSuper, body,
                                     parameterTypes, constParam);
            cons.getMethodInfo2().setCodeAttribute(code.toCodeAttribute());
            // a stack map table is not needed.
            return cons;
        }
        catch (NotFoundException e) {
            throw new net.endofcosmos.sword.agent.javassist.CannotCompileException(e);
        }
    }

    protected static Bytecode makeBody(net.endofcosmos.sword.agent.javassist.CtClass declaring, ClassFile classfile,
                                       int howToCallSuper,
                                       CtMethod wrappedBody,
                                       net.endofcosmos.sword.agent.javassist.CtClass[] parameters,
                                       ConstParameter cparam)
        throws CannotCompileException
    {
        int stacksize, stacksize2;

        int superclazz = classfile.getSuperclassId();
        Bytecode code = new Bytecode(classfile.getConstPool(), 0, 0);
        code.setMaxLocals(false, parameters, 0);
        code.addAload(0);
        if (howToCallSuper == PASS_NONE) {
            stacksize = 1;
            code.addInvokespecial(superclazz, "<init>", "()V");
        }
        else if (howToCallSuper == PASS_PARAMS) {
            stacksize = code.addLoadParameters(parameters, 1) + 1;
            code.addInvokespecial(superclazz, "<init>",
                                  Descriptor.ofConstructor(parameters));
        }
        else {
            stacksize = compileParameterList(code, parameters, 1);
            String desc;
            if (cparam == null) {
                stacksize2 = 2;
                desc = ConstParameter.defaultConstDescriptor();
            }
            else {
                stacksize2 = cparam.compile(code) + 2;
                desc = cparam.constDescriptor();
            }

            if (stacksize < stacksize2)
                stacksize = stacksize2;

            code.addInvokespecial(superclazz, "<init>", desc);
        }

        if (wrappedBody == null)
            code.add(Bytecode.RETURN);
        else {
            stacksize2 = makeBody0(declaring, classfile, wrappedBody,
                                   false, parameters, CtClass.voidType,
                                   cparam, code);
            if (stacksize < stacksize2)
                stacksize = stacksize2;
        }

        code.setMaxStack(stacksize);
        return code;
    }
}
