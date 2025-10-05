/*
 * Copyright (c) 2000, 2003, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.runtime;

import java.io.*;
import java.util.*;
import net.endofcosmos.sword.hotspot.debugger.*;
import net.endofcosmos.sword.hotspot.oops.*;
import net.endofcosmos.sword.hotspot.runtime.Frame;
import net.endofcosmos.sword.hotspot.runtime.JavaThread;
import net.endofcosmos.sword.hotspot.runtime.RegisterMap;
import net.endofcosmos.sword.hotspot.types.*;
import net.endofcosmos.sword.hotspot.utilities.*;

public interface JavaThreadPDAccess {
  public    Address getLastJavaFP(Address addr);
  public    Address getLastJavaPC(Address addr);
  public    Address getBaseOfStackPointer(Address addr);
  public net.endofcosmos.sword.hotspot.runtime.Frame getLastFramePD(net.endofcosmos.sword.hotspot.runtime.JavaThread thread, Address addr);
  public net.endofcosmos.sword.hotspot.runtime.RegisterMap newRegisterMap(net.endofcosmos.sword.hotspot.runtime.JavaThread thread, boolean updateMap);
  public net.endofcosmos.sword.hotspot.runtime.Frame getCurrentFrameGuess(net.endofcosmos.sword.hotspot.runtime.JavaThread thread, Address addr);
  public    void printThreadIDOn(Address addr, PrintStream tty);
  public    void printInfoOn(Address threadAddr, PrintStream tty);
  public    Address getLastSP(Address addr);
  public    ThreadProxy getThreadProxy(Address addr);
}
