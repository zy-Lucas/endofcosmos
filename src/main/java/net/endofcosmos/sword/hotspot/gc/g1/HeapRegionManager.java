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

package net.endofcosmos.sword.hotspot.gc.g1;

import java.util.Iterator;

import net.endofcosmos.sword.hotspot.gc.g1.G1HeapRegionTable;
import net.endofcosmos.sword.hotspot.gc.g1.HeapRegion;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.runtime.VMObject;
import net.endofcosmos.sword.hotspot.runtime.VMObjectFactory;
import net.endofcosmos.sword.hotspot.types.AddressField;
import net.endofcosmos.sword.hotspot.types.CIntegerField;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;

// Mirror class for HeapRegionManager.

public class HeapRegionManager extends VMObject {
    // G1HeapRegionTable _regions
    static private long regionsFieldOffset;

    static {
        VM.registerVMInitializedObserver(new Observer() {
                public void update(Observable o, Object data) {
                    initialize(VM.getVM().getTypeDataBase());
                }
            });
    }

    static private synchronized void initialize(TypeDataBase db) {
        Type type = db.lookupType("HeapRegionManager");

        regionsFieldOffset = type.getField("_regions").getOffset();
    }

    private net.endofcosmos.sword.hotspot.gc.g1.G1HeapRegionTable regions() {
        Address regionsAddr = addr.addOffsetTo(regionsFieldOffset);
        return (net.endofcosmos.sword.hotspot.gc.g1.G1HeapRegionTable) VMObjectFactory.newObject(net.endofcosmos.sword.hotspot.gc.g1.G1HeapRegionTable.class,
                                                             regionsAddr);
    }

    public long capacity() {
        return length() * net.endofcosmos.sword.hotspot.gc.g1.HeapRegion.grainBytes();
    }

    public long length() {
        return regions().length();
    }

    public Iterator<net.endofcosmos.sword.hotspot.gc.g1.HeapRegion> heapRegionIterator() {
        return regions().heapRegionIterator(length());
    }

    public HeapRegionManager(Address addr) {
        super(addr);
    }

    public net.endofcosmos.sword.hotspot.gc.g1.HeapRegion getByAddress(Address addr) {
      return regions().getByAddress(addr);
    }
}
