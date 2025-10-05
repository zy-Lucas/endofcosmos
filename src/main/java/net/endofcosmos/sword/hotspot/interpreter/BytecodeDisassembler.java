/*
 * Copyright (c) 2002, 2020, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 *
 */

package net.endofcosmos.sword.hotspot.interpreter;

import java.util.*;
import java.lang.reflect.Constructor;

import net.endofcosmos.sword.hotspot.interpreter.*;
import net.endofcosmos.sword.hotspot.interpreter.Bytecode;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeANewArray;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeBipush;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeCheckCast;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeGetField;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeGetStatic;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeGoto;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeGotoW;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeIf;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeIinc;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeInstanceOf;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeJsr;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeJsrW;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeNew;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeNewArray;
import net.endofcosmos.sword.hotspot.interpreter.BytecodePutField;
import net.endofcosmos.sword.hotspot.interpreter.BytecodePutStatic;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeRet;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeSipush;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeStore;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeStream;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeTableswitch;
import net.endofcosmos.sword.hotspot.interpreter.BytecodeVisitor;
import net.endofcosmos.sword.hotspot.interpreter.Bytecodes;
import net.endofcosmos.sword.hotspot.oops.*;
import net.endofcosmos.sword.hotspot.utilities.*;

public class BytecodeDisassembler {
   private Method method;

   private static Map<Integer, Class> bytecode2Class = new HashMap<>();

   private static void addBytecodeClass(int bytecode, Class clazz) {
      bytecode2Class.put(bytecode, clazz);
   }

   private static Class getBytecodeClass(int bytecode) {
      return (Class) bytecode2Class.get(bytecode);
   }

   static {
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._anewarray, net.endofcosmos.sword.hotspot.interpreter.BytecodeANewArray.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._bipush, net.endofcosmos.sword.hotspot.interpreter.BytecodeBipush.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._checkcast, net.endofcosmos.sword.hotspot.interpreter.BytecodeCheckCast.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._getfield, net.endofcosmos.sword.hotspot.interpreter.BytecodeGetField.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._getstatic, net.endofcosmos.sword.hotspot.interpreter.BytecodeGetStatic.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._goto, net.endofcosmos.sword.hotspot.interpreter.BytecodeGoto.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._goto_w, net.endofcosmos.sword.hotspot.interpreter.BytecodeGotoW.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifeq, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifne, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._iflt, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifge, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifgt, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifle, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmpeq, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmpne, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmplt, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmpge, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmpgt, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_icmple, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_acmpeq, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._if_acmpne, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifnull, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ifnonnull, net.endofcosmos.sword.hotspot.interpreter.BytecodeIf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._iinc, net.endofcosmos.sword.hotspot.interpreter.BytecodeIinc.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._instanceof, net.endofcosmos.sword.hotspot.interpreter.BytecodeInstanceOf.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._invokevirtual, net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._invokestatic, net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._invokespecial, net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._invokeinterface, net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._invokedynamic, net.endofcosmos.sword.hotspot.interpreter.BytecodeInvoke.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._jsr, net.endofcosmos.sword.hotspot.interpreter.BytecodeJsr.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._jsr_w, net.endofcosmos.sword.hotspot.interpreter.BytecodeJsrW.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._iload, net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._lload, net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._fload, net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._dload, net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._aload, net.endofcosmos.sword.hotspot.interpreter.BytecodeLoad.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ldc,   BytecodeLoadConstant.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ldc_w, BytecodeLoadConstant.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ldc2_w, BytecodeLoadConstant.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._lookupswitch, BytecodeLookupswitch.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._multianewarray, BytecodeMultiANewArray.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._new, net.endofcosmos.sword.hotspot.interpreter.BytecodeNew.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._newarray, net.endofcosmos.sword.hotspot.interpreter.BytecodeNewArray.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._putfield, net.endofcosmos.sword.hotspot.interpreter.BytecodePutField.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._putstatic, net.endofcosmos.sword.hotspot.interpreter.BytecodePutStatic.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._ret, net.endofcosmos.sword.hotspot.interpreter.BytecodeRet.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._sipush, net.endofcosmos.sword.hotspot.interpreter.BytecodeSipush.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._istore, net.endofcosmos.sword.hotspot.interpreter.BytecodeStore.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._lstore, net.endofcosmos.sword.hotspot.interpreter.BytecodeStore.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._fstore, net.endofcosmos.sword.hotspot.interpreter.BytecodeStore.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._dstore, net.endofcosmos.sword.hotspot.interpreter.BytecodeStore.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._astore, net.endofcosmos.sword.hotspot.interpreter.BytecodeStore.class);
      addBytecodeClass(net.endofcosmos.sword.hotspot.interpreter.Bytecodes._tableswitch, net.endofcosmos.sword.hotspot.interpreter.BytecodeTableswitch.class);
   }

   public BytecodeDisassembler(Method method) {
      this.method = method;
   }

   public Method getMethod() {
      return method;
   }

   public void decode(net.endofcosmos.sword.hotspot.interpreter.BytecodeVisitor visitor) {
      visitor.prologue(method);

      net.endofcosmos.sword.hotspot.interpreter.BytecodeStream stream = new net.endofcosmos.sword.hotspot.interpreter.BytecodeStream(method);
      int javacode = net.endofcosmos.sword.hotspot.interpreter.Bytecodes._illegal;
      while ( (javacode = stream.next()) != net.endofcosmos.sword.hotspot.interpreter.Bytecodes._illegal) {
         // look for special Bytecode class
         int bci = stream.bci();
         int hotspotcode = method.getBytecodeOrBPAt(bci);
         Class<?> clazz = getBytecodeClass(javacode);
         if (clazz == null) {
            // check for fast_(i|a)_access_0
            clazz = getBytecodeClass(hotspotcode);
            if (clazz == null) {
               // use generic bytecode class
               clazz = net.endofcosmos.sword.hotspot.interpreter.Bytecode.class;
            }
         }

         // All bytecode classes must have a constructor with signature
         // (Lsun/jvm/hotspot/oops/Method;I)V

         Constructor cstr = null;
         try {
            cstr = clazz.getDeclaredConstructor(new Class[] { Method.class, Integer.TYPE });
         } catch(NoSuchMethodException nomethod) {
            if (Assert.ASSERTS_ENABLED) {
               Assert.that(false, "Bytecode class without proper constructor!");
            }
         }

         net.endofcosmos.sword.hotspot.interpreter.Bytecode bytecodeObj = null;
         try {
            bytecodeObj = (net.endofcosmos.sword.hotspot.interpreter.Bytecode)cstr.newInstance(new Object[] { method, bci});
         } catch (Exception exp) {
            if (Assert.ASSERTS_ENABLED) {
               Assert.that(false, "Bytecode instance of class "
                           + clazz.getName() + " can not be created!");
            }
         }

         if (stream.isWide()) {
            visitor.visit(new net.endofcosmos.sword.hotspot.interpreter.Bytecode(method, bci - 1));
         }

         try {
            visitor.visit(bytecodeObj);
         } catch(ClassCastException castfail) {
             castfail.printStackTrace();
             System.err.println(method.getAddress() + " " + bci);
         }
      }

      visitor.epilogue();
   }
}
