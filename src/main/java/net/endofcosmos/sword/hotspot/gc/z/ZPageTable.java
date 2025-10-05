/*
 * Copyright (c) 2018, 2021, Oracle and/or its affiliates. All rights reserved.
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

import java.util.Iterator;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.gc.z.ZAddress;
import net.endofcosmos.sword.hotspot.gc.z.ZGranuleMapForPageTable;
import net.endofcosmos.sword.hotspot.gc.z.ZPage;
import net.endofcosmos.sword.hotspot.gc.z.ZPageTableEntry;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.runtime.VMObject;
import net.endofcosmos.sword.hotspot.runtime.VMObjectFactory;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;

public class ZPageTable extends VMObject {
    private static long mapFieldOffset;

    static {
        VM.registerVMInitializedObserver((o, d) -> initialize(VM.getVM().getTypeDataBase()));
    }

    static private synchronized void initialize(TypeDataBase db) {
        Type type = db.lookupType("ZPageTable");

        mapFieldOffset = type.getAddressField("_map").getOffset();
    }

    public ZPageTable(Address addr) {
        super(addr);
    }

    private ZGranuleMapForPageTable map() {
        return (ZGranuleMapForPageTable)VMObjectFactory.newObject(ZGranuleMapForPageTable.class, addr.addOffsetTo(mapFieldOffset));
    }

    private ZPageTableEntry getEntry(Address o) {
        return new ZPageTableEntry(map().get(o));
    }

    net.endofcosmos.sword.hotspot.gc.z.ZPage get(Address o) {
        return VMObjectFactory.newObject(net.endofcosmos.sword.hotspot.gc.z.ZPage.class, map().get(VM.getVM().getDebugger().newAddress(net.endofcosmos.sword.hotspot.gc.z.ZAddress.offset(o))));
    }

    boolean is_relocating(Address o) {
        return getEntry(o).relocating();
    }

    private class ZPagesIterator implements Iterator<net.endofcosmos.sword.hotspot.gc.z.ZPage> {
        private ZGranuleMapForPageTable.Iterator mapIter;
        private net.endofcosmos.sword.hotspot.gc.z.ZPage next;

        ZPagesIterator() {
            mapIter = map().new Iterator();
            positionToNext();
        }

        private net.endofcosmos.sword.hotspot.gc.z.ZPage positionToNext() {
            net.endofcosmos.sword.hotspot.gc.z.ZPage current = next;

            // Find next
            net.endofcosmos.sword.hotspot.gc.z.ZPage found = null;
            while (mapIter.hasNext()) {
                ZPageTableEntry entry = new ZPageTableEntry(mapIter.next());
                if (!entry.isEmpty()) {
                    net.endofcosmos.sword.hotspot.gc.z.ZPage page = entry.page();
                    // Medium pages have repeated entries for all covered slots,
                    // therefore we need to compare against the current page.
                    if (page != null && !page.equals(current)) {
                        found = page;
                        break;
                    }
                }
            }

            next = found;

            return current;
        }

        @Override
        public boolean hasNext() {
            return next != null;
        }

        @Override
        public net.endofcosmos.sword.hotspot.gc.z.ZPage next() {
            return positionToNext();
        }

        @Override
        public void remove() {
            /* not supported */
        }
    }

    abstract class ZPageFilter {
        public abstract boolean accept(net.endofcosmos.sword.hotspot.gc.z.ZPage page);
    }

    class ZPagesFilteredIterator implements Iterator<net.endofcosmos.sword.hotspot.gc.z.ZPage> {
        private net.endofcosmos.sword.hotspot.gc.z.ZPage next;
        private ZPagesIterator iter = new ZPagesIterator();
        private ZPageFilter filter;

        ZPagesFilteredIterator(ZPageFilter filter) {
            this.filter = filter;
            positionToNext();
        }

        public net.endofcosmos.sword.hotspot.gc.z.ZPage positionToNext() {
            net.endofcosmos.sword.hotspot.gc.z.ZPage current = next;

            // Find next
            net.endofcosmos.sword.hotspot.gc.z.ZPage found = null;
            while (iter.hasNext()) {
                net.endofcosmos.sword.hotspot.gc.z.ZPage page = iter.next();
                if (filter.accept(page)) {
                    found = page;
                    break;
                }
            }

            next = found;

            return current;
        }

        @Override
        public boolean hasNext() {
            return next != null;
        }

        @Override
        public net.endofcosmos.sword.hotspot.gc.z.ZPage next() {
            return positionToNext();
        }

        @Override
        public void remove() {
            /* not supported */
        }
    }

    public Iterator<net.endofcosmos.sword.hotspot.gc.z.ZPage> iterator() {
        return new ZPagesIterator();
    }

    public Iterator<net.endofcosmos.sword.hotspot.gc.z.ZPage> activePagesIterator() {
        return new ZPagesFilteredIterator(new ZPageFilter() {
            public boolean accept(net.endofcosmos.sword.hotspot.gc.z.ZPage page) {
                return page != null;
            }
        });
    }
}
