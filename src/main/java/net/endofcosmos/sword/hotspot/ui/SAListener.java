/*
 * Copyright (c) 2004, 2005, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.ui;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.oops.Oop;
import net.endofcosmos.sword.hotspot.runtime.JavaThread;
import net.endofcosmos.sword.hotspot.ui.tree.SimpleTreeNode;
import net.endofcosmos.sword.hotspot.utilities.LivenessPathList;


public interface SAListener {
    public void showThreadOopInspector(JavaThread thread);
    public void showInspector(SimpleTreeNode node);
    public void showThreadStackMemory(JavaThread thread);
    public void showThreadInfo(JavaThread thread);
    public void showJavaStackTrace(JavaThread thread);
    public void showCodeViewer(Address address);
    public void showLiveness(Oop oop, LivenessPathList liveness);
}
