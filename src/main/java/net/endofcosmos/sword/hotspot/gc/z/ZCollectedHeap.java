/*
 * Copyright (c) 2017, 2021, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.gc.z;

import java.io.PrintStream;
import java.util.Iterator;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.debugger.OopHandle;
import net.endofcosmos.sword.hotspot.gc.shared.CollectedHeap;
import net.endofcosmos.sword.hotspot.gc.shared.CollectedHeapName;
import net.endofcosmos.sword.hotspot.gc.shared.LiveRegionsClosure;
import net.endofcosmos.sword.hotspot.gc.z.*;
import net.endofcosmos.sword.hotspot.gc.z.ZBarrier;
import net.endofcosmos.sword.hotspot.gc.z.ZHeap;
import net.endofcosmos.sword.hotspot.gc.z.ZOop;
import net.endofcosmos.sword.hotspot.gc.z.ZPage;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.runtime.VMObjectFactory;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;
import net.endofcosmos.sword.hotspot.utilities.BitMapInterface;

// Mirror class for ZCollectedHeap.

public class ZCollectedHeap extends CollectedHeap {
    private static long zHeapFieldOffset;

    static {
        VM.registerVMInitializedObserver((o, d) -> initialize(VM.getVM().getTypeDataBase()));
    }

    private static synchronized void initialize(TypeDataBase db) {
        Type type = db.lookupType("ZCollectedHeap");

        zHeapFieldOffset = type.getAddressField("_heap").getOffset();
    }

    public net.endofcosmos.sword.hotspot.gc.z.ZHeap heap() {
        Address heapAddr = addr.addOffsetTo(zHeapFieldOffset);
        return (net.endofcosmos.sword.hotspot.gc.z.ZHeap)VMObjectFactory.newObject(net.endofcosmos.sword.hotspot.gc.z.ZHeap.class, heapAddr);
    }

    @Override
    public CollectedHeapName kind() {
        return CollectedHeapName.Z;
    }

    @Override
    public void printOn(PrintStream tty) {
        heap().printOn(tty);
    }

    public ZCollectedHeap(Address addr) {
        super(addr);
    }

    @Override
    public long capacity() {
        return heap().capacity();
    }

    @Override
    public long used() {
        return heap().used();
    }

    @Override
    public boolean isInReserved(Address a) {
        return heap().isIn(a);
    }

    private OopHandle oop_load_barrier(Address oopAddress) {
        oopAddress = net.endofcosmos.sword.hotspot.gc.z.ZBarrier.weak_barrier(oopAddress);
        if (oopAddress == null) {
            return null;
        }

        return oopAddress.addOffsetToAsOopHandle(0);
    }

    @Override
    public OopHandle oop_load_at(OopHandle handle, long offset) {
        assert(!VM.getVM().isCompressedOopsEnabled());

        Address oopAddress = handle.getAddressAt(offset);

        return oop_load_barrier(oopAddress);
    }

    // addr can be either in heap or in native
    @Override
    public OopHandle oop_load_in_native(Address addr) {
        Address oopAddress = addr.getAddressAt(0);
        return oop_load_barrier(oopAddress);
    }

    public String oopAddressDescription(OopHandle handle) {
        Address origOop = net.endofcosmos.sword.hotspot.gc.z.ZOop.to_address(handle);
        Address loadBarrieredOop = net.endofcosmos.sword.hotspot.gc.z.ZBarrier.weak_barrier(origOop);
        if (!origOop.equals(loadBarrieredOop)) {
            return origOop + " (" + loadBarrieredOop.toString() + ")";
        } else {
            return handle.toString();
        }
    }

    @Override
    public void liveRegionsIterate(LiveRegionsClosure closure) {
        Iterator<net.endofcosmos.sword.hotspot.gc.z.ZPage> iter = heap().pageTable().activePagesIterator();
        while (iter.hasNext()) {
            net.endofcosmos.sword.hotspot.gc.z.ZPage page = iter.next();
            closure.doLiveRegions(page);
        }
    }

    @Override
    public BitMapInterface createBitMap(long size) {
        // Ignores the size
        return new ZExternalBitMap(this);
    }
}
