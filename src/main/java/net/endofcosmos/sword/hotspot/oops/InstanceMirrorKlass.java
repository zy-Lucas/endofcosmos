/*
 * Copyright (c) 2011, 2020, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.oops;

import java.io.*;
import java.util.*;
import net.endofcosmos.sword.hotspot.debugger.*;
import net.endofcosmos.sword.hotspot.memory.*;
import net.endofcosmos.sword.hotspot.oops.InstanceKlass;
import net.endofcosmos.sword.hotspot.oops.Klass;
import net.endofcosmos.sword.hotspot.oops.Oop;
import net.endofcosmos.sword.hotspot.oops.OopVisitor;
import net.endofcosmos.sword.hotspot.oops.java_lang_Class;
import net.endofcosmos.sword.hotspot.runtime.*;
import net.endofcosmos.sword.hotspot.types.*;
import net.endofcosmos.sword.hotspot.utilities.*;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

// An InstanceKlass is the VM level representation of a Java class.

public class InstanceMirrorKlass extends net.endofcosmos.sword.hotspot.oops.InstanceKlass {
  static {
    VM.registerVMInitializedObserver(new Observer() {
        public void update(Observable o, Object data) {
          initialize(VM.getVM().getTypeDataBase());
        }
      });
  }

  private static synchronized void initialize(TypeDataBase db) throws WrongTypeException {
    // Just make sure it's there for now
    Type type = db.lookupType("InstanceMirrorKlass");
  }

  public InstanceMirrorKlass(Address addr) {
    super(addr);
  }

  public long getObjectSize(net.endofcosmos.sword.hotspot.oops.Oop o) {
    return net.endofcosmos.sword.hotspot.oops.java_lang_Class.getOopSize(o) * VM.getVM().getAddressSize();
  }

  public void iterateNonStaticFields(net.endofcosmos.sword.hotspot.oops.OopVisitor visitor, net.endofcosmos.sword.hotspot.oops.Oop obj) {
    super.iterateNonStaticFields(visitor, obj);
    // Fetch the real klass from the mirror object
    net.endofcosmos.sword.hotspot.oops.Klass klass = net.endofcosmos.sword.hotspot.oops.java_lang_Class.asKlass(obj);
    if (klass instanceof net.endofcosmos.sword.hotspot.oops.InstanceKlass) {
      ((net.endofcosmos.sword.hotspot.oops.InstanceKlass)klass).iterateStaticFields(visitor);
    }
  }
}
