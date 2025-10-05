/*
 * Copyright (c) 2019, 2021, Oracle and/or its affiliates. All rights reserved.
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

import java.util.HashMap;

import net.endofcosmos.sword.hotspot.gc.z.ZCollectedHeap;
import net.endofcosmos.sword.hotspot.gc.z.ZGlobals;
import net.endofcosmos.sword.hotspot.gc.z.ZPage;
import net.endofcosmos.sword.hotspot.gc.z.ZPageTable;
import net.endofcosmos.sword.hotspot.gc.z.ZUtils;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.utilities.BitMap;
import net.endofcosmos.sword.hotspot.utilities.BitMapInterface;

/** Discontiguous bitmap for ZGC. */
public class ZExternalBitMap implements BitMapInterface {
    private net.endofcosmos.sword.hotspot.gc.z.ZPageTable pageTable;
    private final long oopSize;

    private HashMap<net.endofcosmos.sword.hotspot.gc.z.ZPage, BitMap> pageToBitMap = new HashMap<net.endofcosmos.sword.hotspot.gc.z.ZPage, BitMap>();

    public ZExternalBitMap(net.endofcosmos.sword.hotspot.gc.z.ZCollectedHeap collectedHeap) {
        pageTable = collectedHeap.heap().pageTable();
        oopSize = VM.getVM().getOopSize();
    }

    private net.endofcosmos.sword.hotspot.gc.z.ZPage getPage(long zOffset) {
        if (zOffset > net.endofcosmos.sword.hotspot.gc.z.ZGlobals.ZAddressOffsetMask()) {
            throw new RuntimeException("Not a Z offset: " + zOffset);
        }

        net.endofcosmos.sword.hotspot.gc.z.ZPage page = pageTable.get(net.endofcosmos.sword.hotspot.gc.z.ZUtils.longToAddress(zOffset));
        if (page == null) {
            throw new RuntimeException("Address not in pageTable: " + zOffset);
        }
        return page;
    }

    private BitMap getOrAddBitMap(net.endofcosmos.sword.hotspot.gc.z.ZPage page) {
        BitMap bitMap = pageToBitMap.get(page);
        if (bitMap == null) {
            long size = page.size();

            long maxNumObjects = size >>> page.object_alignment_shift();
            if (maxNumObjects > Integer.MAX_VALUE) {
                throw new RuntimeException("int overflow");
            }
            int intMaxNumObjects = (int)maxNumObjects;

            bitMap = new BitMap(intMaxNumObjects);
            pageToBitMap.put(page,  bitMap);
        }

        return bitMap;
    }

    private int pageLocalBitMapIndex(net.endofcosmos.sword.hotspot.gc.z.ZPage page, long zOffset) {
        long pageLocalZOffset = zOffset - page.start();
        return (int)(pageLocalZOffset >>> page.object_alignment_shift());
    }

    private long convertToZOffset(long offset) {
        long addr = oopSize * offset;
        return addr & net.endofcosmos.sword.hotspot.gc.z.ZGlobals.ZAddressOffsetMask();
    }

    @Override
    public boolean at(long offset) {
        long zOffset = convertToZOffset(offset);
        net.endofcosmos.sword.hotspot.gc.z.ZPage page = getPage(zOffset);
        BitMap bitMap = getOrAddBitMap(page);
        int index = pageLocalBitMapIndex(page, zOffset);

        return bitMap.at(index);
    }

    @Override
    public void atPut(long offset, boolean value) {
        long zOffset = convertToZOffset(offset);
        net.endofcosmos.sword.hotspot.gc.z.ZPage page = getPage(zOffset);
        BitMap bitMap = getOrAddBitMap(page);
        int index = pageLocalBitMapIndex(page, zOffset);

        bitMap.atPut(index, value);
    }

    @Override
    public void clear() {
        for (BitMap bitMap : pageToBitMap.values()) {
            bitMap.clear();
        }
    }
}
