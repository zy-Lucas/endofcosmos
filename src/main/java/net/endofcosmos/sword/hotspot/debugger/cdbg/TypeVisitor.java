/*
 * Copyright (c) 2001, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.debugger.cdbg;

import net.endofcosmos.sword.hotspot.debugger.cdbg.*;
import net.endofcosmos.sword.hotspot.debugger.cdbg.ArrayType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.BitType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.DoubleType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.EnumType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.FloatType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.IntType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.PointerType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.RefType;
import net.endofcosmos.sword.hotspot.debugger.cdbg.VoidType;

public interface TypeVisitor {
  public void doBitType(net.endofcosmos.sword.hotspot.debugger.cdbg.BitType t);
  public void doIntType(net.endofcosmos.sword.hotspot.debugger.cdbg.IntType t);
  public void doEnumType(net.endofcosmos.sword.hotspot.debugger.cdbg.EnumType t);
  public void doFloatType(net.endofcosmos.sword.hotspot.debugger.cdbg.FloatType t);
  public void doDoubleType(net.endofcosmos.sword.hotspot.debugger.cdbg.DoubleType t);
  public void doPointerType(net.endofcosmos.sword.hotspot.debugger.cdbg.PointerType t);
  public void doArrayType(net.endofcosmos.sword.hotspot.debugger.cdbg.ArrayType t);
  public void doRefType(net.endofcosmos.sword.hotspot.debugger.cdbg.RefType t);
  public void doCompoundType(CompoundType t);
  public void doFunctionType(FunctionType t);
  public void doMemberFunctionType(MemberFunctionType t);
  public void doVoidType(net.endofcosmos.sword.hotspot.debugger.cdbg.VoidType t);
}
