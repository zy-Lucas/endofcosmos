/*
 * Copyright (c) 2003, 2020, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.gc.parallel;

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.gc.shared.CollectedHeap;
import net.endofcosmos.sword.hotspot.gc.shared.CollectedHeapName;
import net.endofcosmos.sword.hotspot.gc.shared.LiveRegionsClosure;
import net.endofcosmos.sword.hotspot.gc.shared.LiveRegionsProvider;
import net.endofcosmos.sword.hotspot.memory.MemRegion;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.runtime.VMObjectFactory;
import net.endofcosmos.sword.hotspot.types.AddressField;
import net.endofcosmos.sword.hotspot.types.Type;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

import java.io.PrintStream;
import java.util.List;

public class ParallelScavengeHeap extends CollectedHeap {
   static {
      VM.registerVMInitializedObserver(new Observer() {
         public void update(Observable o, Object data) {
            initialize(VM.getVM().getTypeDataBase());
         }
      });
   }

   private static synchronized void initialize(TypeDataBase db) {
      Type type = db.lookupType("ParallelScavengeHeap");
      youngGenField = type.getAddressField("_young_gen");
      oldGenField    = type.getAddressField("_old_gen");
   }

   public ParallelScavengeHeap(Address addr) {
      super(addr);
   }

   // Fields
   private static AddressField youngGenField;
   private static AddressField oldGenField;

   // Accessors
   public net.endofcosmos.sword.hotspot.gc.parallel.PSYoungGen youngGen() {
      return (net.endofcosmos.sword.hotspot.gc.parallel.PSYoungGen) VMObjectFactory.newObject(net.endofcosmos.sword.hotspot.gc.parallel.PSYoungGen.class, youngGenField.getValue());
   }

   public net.endofcosmos.sword.hotspot.gc.parallel.PSOldGen oldGen() {
      return (net.endofcosmos.sword.hotspot.gc.parallel.PSOldGen) VMObjectFactory.newObject(net.endofcosmos.sword.hotspot.gc.parallel.PSOldGen.class, oldGenField.getValue());
   }

   public long capacity() {
      return youngGen().capacity() + oldGen().capacity();
   }

   public long used() {
      return youngGen().used() + oldGen().used();
   }

   public boolean isIn(Address a) {
      if (youngGen().isIn(a)) {
         return true;
      }

      if (oldGen().isIn(a)) {
         return true;
      }

      return false;
   }

   public CollectedHeapName kind() {
      return CollectedHeapName.PARALLEL;
   }

   // Simple wrapper to provide toString() usable for debugging.
   private class LiveRegionProviderImpl implements LiveRegionsProvider {
      private String name;
      private net.endofcosmos.sword.hotspot.gc.parallel.MutableSpace space;

      public LiveRegionProviderImpl(String name, net.endofcosmos.sword.hotspot.gc.parallel.MutableSpace space) {
         this.name = name;
         this.space = space;
      }

      @Override
      public List<MemRegion> getLiveRegions() {
         return space.getLiveRegions();
      }
      @Override
      public String toString() {
         return name;
      }
   }

   public void liveRegionsIterate(LiveRegionsClosure closure) {
      // Add eden space
      closure.doLiveRegions(new LiveRegionProviderImpl("eden", youngGen().edenSpace()));
      // Add from-space but not to-space
      closure.doLiveRegions(new LiveRegionProviderImpl("from", youngGen().fromSpace()));

      closure.doLiveRegions(new LiveRegionProviderImpl("old ", oldGen().objectSpace()));
   }

   public void printOn(PrintStream tty) {
      tty.print("ParallelScavengeHeap [ ");
      youngGen().printOn(tty);
      oldGen().printOn(tty);
      tty.print(" ] ");
   }
}
