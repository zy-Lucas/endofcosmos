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

package net.endofcosmos.sword.hotspot.ci;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.runtime.VMObject;
import net.endofcosmos.sword.hotspot.runtime.VirtualBaseConstructor;
import net.endofcosmos.sword.hotspot.types.AddressField;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;
import net.endofcosmos.sword.hotspot.types.WrongTypeException;
import net.endofcosmos.sword.hotspot.utilities.GrowableArray;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

public class ciObjectFactory extends VMObject {
  static {
    VM.registerVMInitializedObserver(new Observer() {
        public void update(Observable o, Object data) {
          initialize(VM.getVM().getTypeDataBase());
        }
      });
  }

  private static synchronized void initialize(TypeDataBase db) throws WrongTypeException {
    Type type      = db.lookupType("ciObjectFactory");
    ciMetadataField = type.getAddressField("_ci_metadata");
    symbolsField = type.getAddressField("_symbols");

    ciObjectConstructor = new VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciObject>(db, db.lookupType("ciObject"), "net.endofcosmos.sword.hotspot.ci", net.endofcosmos.sword.hotspot.ci.ciObject.class);
    ciMetadataConstructor = new VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciMetadata>(db, db.lookupType("ciMetadata"), "net.endofcosmos.sword.hotspot.ci", net.endofcosmos.sword.hotspot.ci.ciMetadata.class);
    ciSymbolConstructor = new VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciSymbol>(db, db.lookupType("ciSymbol"), "net.endofcosmos.sword.hotspot.ci", net.endofcosmos.sword.hotspot.ci.ciSymbol.class);
  }

  private static AddressField ciMetadataField;
  private static AddressField symbolsField;

  private static VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciObject> ciObjectConstructor;
  private static VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciMetadata> ciMetadataConstructor;
  private static VirtualBaseConstructor<net.endofcosmos.sword.hotspot.ci.ciSymbol> ciSymbolConstructor;

  public static net.endofcosmos.sword.hotspot.ci.ciObject get(Address addr) {
    if (addr == null) return null;

    return ciObjectConstructor.instantiateWrapperFor(addr);
  }

  public static net.endofcosmos.sword.hotspot.ci.ciMetadata getMetadata(Address addr) {
    if (addr == null) return null;

    return ciMetadataConstructor.instantiateWrapperFor(addr);
  }

  public GrowableArray<net.endofcosmos.sword.hotspot.ci.ciMetadata> objects() {
    Address addr = getAddress().addOffsetTo(ciMetadataField.getOffset());
    return GrowableArray.create(addr, ciMetadataConstructor);
  }

  public GrowableArray<net.endofcosmos.sword.hotspot.ci.ciSymbol> symbols() {
    Address addr = getAddress().addOffsetTo(symbolsField.getOffset());
    return GrowableArray.create(addr, ciSymbolConstructor);
  }

  public ciObjectFactory(Address addr) {
    super(addr);
  }
}
