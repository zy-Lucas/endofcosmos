/*
 * Copyright (c) 2003, 2022, Oracle and/or its affiliates. All rights reserved.
 * Copyright (c) 2015, Red Hat Inc.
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

package net.endofcosmos.sword.hotspot.debugger.linux;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.debugger.DebuggerException;
import net.endofcosmos.sword.hotspot.debugger.ThreadContext;
import net.endofcosmos.sword.hotspot.debugger.ThreadProxy;
import net.endofcosmos.sword.hotspot.debugger.aarch64.AARCH64ThreadContext;
import net.endofcosmos.sword.hotspot.debugger.amd64.AMD64ThreadContext;
import net.endofcosmos.sword.hotspot.debugger.cdbg.CDebugger;
import net.endofcosmos.sword.hotspot.debugger.cdbg.CFrame;
import net.endofcosmos.sword.hotspot.debugger.cdbg.LoadObject;
import net.endofcosmos.sword.hotspot.debugger.cdbg.ProcessControl;
import net.endofcosmos.sword.hotspot.debugger.linux.aarch64.LinuxAARCH64CFrame;
import net.endofcosmos.sword.hotspot.debugger.linux.amd64.LinuxAMD64CFrame;
import net.endofcosmos.sword.hotspot.debugger.linux.ppc64.LinuxPPC64CFrame;
import net.endofcosmos.sword.hotspot.debugger.linux.riscv64.LinuxRISCV64CFrame;
import net.endofcosmos.sword.hotspot.debugger.linux.x86.LinuxX86CFrame;
import net.endofcosmos.sword.hotspot.debugger.ppc64.PPC64ThreadContext;
import net.endofcosmos.sword.hotspot.debugger.riscv64.RISCV64ThreadContext;
import net.endofcosmos.sword.hotspot.debugger.x86.X86ThreadContext;

import java.io.File;
import java.util.List;

class LinuxCDebugger implements CDebugger {
  private net.endofcosmos.sword.hotspot.debugger.linux.LinuxDebugger dbg;

  LinuxCDebugger(net.endofcosmos.sword.hotspot.debugger.linux.LinuxDebugger dbg) {
    this.dbg = dbg;
  }

  public List<ThreadProxy> getThreadList() throws DebuggerException {
    return dbg.getThreadList();
  }

  public List<LoadObject> getLoadObjectList() throws DebuggerException {
    return dbg.getLoadObjectList();
  }

  public LoadObject loadObjectContainingPC(Address pc) throws DebuggerException {
    if (pc == null) {
      return null;
    }

    /* Typically we have about ten loaded objects here. So no reason to do
      sort/binary search here. Linear search gives us acceptable performance.*/

    List<LoadObject> objs = getLoadObjectList();

    for (int i = 0; i < objs.size(); i++) {
      LoadObject ob = (LoadObject) objs.get(i);
      Address base = ob.getBase();
      long size = ob.getSize();
      if (pc.greaterThanOrEqual(base) && pc.lessThan(base.addOffsetTo(size))) {
        return ob;
      }
    }

    return null;
  }

  public CFrame topFrameForThread(ThreadProxy thread) throws DebuggerException {
    String cpu = dbg.getCPU();
    if (cpu.equals("x86")) {
       X86ThreadContext context = (X86ThreadContext) thread.getContext();
       Address ebp = context.getRegisterAsAddress(X86ThreadContext.EBP);
       if (ebp == null) return null;
       Address pc  = context.getRegisterAsAddress(X86ThreadContext.EIP);
       if (pc == null) return null;
       return new LinuxX86CFrame(dbg, ebp, pc);
    } else if (cpu.equals("amd64")) {
       AMD64ThreadContext context = (AMD64ThreadContext) thread.getContext();
       Address pc  = context.getRegisterAsAddress(AMD64ThreadContext.RIP);
       if (pc == null) return null;
       return LinuxAMD64CFrame.getTopFrame(dbg, pc, context);
    }  else if (cpu.equals("ppc64")) {
        PPC64ThreadContext context = (PPC64ThreadContext) thread.getContext();
        Address sp = context.getRegisterAsAddress(PPC64ThreadContext.SP);
        if (sp == null) return null;
        Address pc  = context.getRegisterAsAddress(PPC64ThreadContext.PC);
        if (pc == null) return null;
        return new LinuxPPC64CFrame(dbg, sp, pc, LinuxDebuggerLocal.getAddressSize());
    } else if (cpu.equals("aarch64")) {
       AARCH64ThreadContext context = (AARCH64ThreadContext) thread.getContext();
       Address fp = context.getRegisterAsAddress(AARCH64ThreadContext.FP);
       if (fp == null) return null;
       Address pc  = context.getRegisterAsAddress(AARCH64ThreadContext.PC);
       if (pc == null) return null;
       return new LinuxAARCH64CFrame(dbg, fp, pc);
    } else if (cpu.equals("riscv64")) {
       RISCV64ThreadContext context = (RISCV64ThreadContext) thread.getContext();
       Address fp = context.getRegisterAsAddress(RISCV64ThreadContext.FP);
       if (fp == null) return null;
       Address pc  = context.getRegisterAsAddress(RISCV64ThreadContext.PC);
       if (pc == null) return null;
       return new LinuxRISCV64CFrame(dbg, fp, pc);
    } else {
       // Runtime exception thrown by LinuxThreadContextFactory if unknown cpu
       ThreadContext context = (ThreadContext) thread.getContext();
       return context.getTopFrame(dbg);
    }
  }

  public String getNameOfFile(String fileName) {
    return new File(fileName).getName();
  }

  public ProcessControl getProcessControl() throws DebuggerException {
    // FIXME: after stabs parser
    return null;
  }

  public boolean canDemangle() {
    return true;
  }

  public String demangle(String sym) {
    return dbg.demangle(sym);
  }
}
