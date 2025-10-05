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

import java.util.*;

import net.endofcosmos.sword.hotspot.debugger.*;
import net.endofcosmos.sword.hotspot.memory.*;
import net.endofcosmos.sword.hotspot.oops.ArrayKlass;
import net.endofcosmos.sword.hotspot.oops.IntField;
import net.endofcosmos.sword.hotspot.oops.Klass;
import net.endofcosmos.sword.hotspot.oops.Metadata;
import net.endofcosmos.sword.hotspot.oops.NamedFieldIdentifier;
import net.endofcosmos.sword.hotspot.oops.Oop;
import net.endofcosmos.sword.hotspot.runtime.*;
import net.endofcosmos.sword.hotspot.types.AddressField;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;
import net.endofcosmos.sword.hotspot.utilities.*;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

/** A utility class encapsulating useful oop operations */

// initialize fields for java.lang.Class
public class java_lang_Class {

  // java.lang.Class fields
  static int klassOffset;
  static int arrayKlassOffset;
  static net.endofcosmos.sword.hotspot.oops.IntField oopSizeField;

  static {
    VM.registerVMInitializedObserver(new Observer() {
        public void update(Observable o, Object data) {
          initialize(VM.getVM().getTypeDataBase());
        }
      });
  }

  private static synchronized void initialize(TypeDataBase db) {
    // klass and oop_size are HotSpot magic fields and hence we can't
    // find them from InstanceKlass for java.lang.Class.
    Type jlc = db.lookupType("java_lang_Class");
    klassOffset = (int) jlc.getCIntegerField("_klass_offset").getValue();
    arrayKlassOffset = (int) jlc.getCIntegerField("_array_klass_offset").getValue();
    int oopSizeOffset = (int) jlc.getCIntegerField("_oop_size_offset").getValue();
    oopSizeField = new net.endofcosmos.sword.hotspot.oops.IntField(new NamedFieldIdentifier("oop_size"), oopSizeOffset, true);
  }

  /** get Klass* field at offset hc_klass_offset from a java.lang.Class object */
  public static net.endofcosmos.sword.hotspot.oops.Klass asKlass(net.endofcosmos.sword.hotspot.oops.Oop aClass) {
    return (net.endofcosmos.sword.hotspot.oops.Klass) net.endofcosmos.sword.hotspot.oops.Metadata.instantiateWrapperFor(aClass.getHandle().getAddressAt(klassOffset));
  }

  /** get oop_size field at offset oop_size_offset from a java.lang.Class object */
  public static long getOopSize(net.endofcosmos.sword.hotspot.oops.Oop aClass) {
    return java_lang_Class.oopSizeField.getValue(aClass);
  }

  /**
   * Returns the Java name for this Java mirror
   */
  public static String asExternalName(net.endofcosmos.sword.hotspot.oops.Oop aClass) {
    net.endofcosmos.sword.hotspot.oops.Klass k = java_lang_Class.asKlass(aClass);
    if (k == null) { // primitive array
      BasicType type = BasicType.T_VOID;
      net.endofcosmos.sword.hotspot.oops.ArrayKlass ak = (net.endofcosmos.sword.hotspot.oops.ArrayKlass) net.endofcosmos.sword.hotspot.oops.Metadata.instantiateWrapperFor(
                             aClass.getHandle().getAddressAt(arrayKlassOffset));
      if (ak != null) {
        type = BasicType.intToBasicType(ak.getElementType());
      }
      return type.getName();
    } else {
      return k.getName().asString();
    }
  }

}
