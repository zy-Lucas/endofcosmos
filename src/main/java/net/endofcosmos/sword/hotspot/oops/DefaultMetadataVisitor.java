/*
 * Copyright (c) 2012, Oracle and/or its affiliates. All rights reserved.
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

import net.endofcosmos.sword.hotspot.debugger.Address;
import net.endofcosmos.sword.hotspot.oops.BooleanField;
import net.endofcosmos.sword.hotspot.oops.ByteField;
import net.endofcosmos.sword.hotspot.oops.CIntField;
import net.endofcosmos.sword.hotspot.oops.CharField;
import net.endofcosmos.sword.hotspot.oops.DoubleField;
import net.endofcosmos.sword.hotspot.oops.FloatField;
import net.endofcosmos.sword.hotspot.oops.IntField;
import net.endofcosmos.sword.hotspot.oops.LongField;
import net.endofcosmos.sword.hotspot.oops.Metadata;
import net.endofcosmos.sword.hotspot.oops.MetadataField;
import net.endofcosmos.sword.hotspot.oops.MetadataVisitor;
import net.endofcosmos.sword.hotspot.oops.NarrowOopField;
import net.endofcosmos.sword.hotspot.oops.OopField;
import net.endofcosmos.sword.hotspot.oops.ShortField;

/** A DefaultMetadataVisitor implements basic no-op MetadataVisitor
    functionality except that the setObj() and getObj() methods are
    implemented properly. */
abstract public class DefaultMetadataVisitor implements net.endofcosmos.sword.hotspot.oops.MetadataVisitor {
  private net.endofcosmos.sword.hotspot.oops.Metadata obj;

  public void prologue()                        {}

  // Called after visiting an object
  public void epilogue()                        {}

  public void setObj(net.endofcosmos.sword.hotspot.oops.Metadata obj) {
    this.obj = obj;
  }

  public net.endofcosmos.sword.hotspot.oops.Metadata getObj() {
    return obj;
  }

  // Callback methods for each field type in an object
  abstract public void doMetadata(net.endofcosmos.sword.hotspot.oops.MetadataField field, boolean isVMField);
  public void doOop(net.endofcosmos.sword.hotspot.oops.OopField field, boolean isVMField)         {}
  public void doOop(net.endofcosmos.sword.hotspot.oops.NarrowOopField field, boolean isVMField)   {}
  public void doByte(net.endofcosmos.sword.hotspot.oops.ByteField field, boolean isVMField)       {}
  public void doChar(net.endofcosmos.sword.hotspot.oops.CharField field, boolean isVMField)       {}
  public void doBoolean(net.endofcosmos.sword.hotspot.oops.BooleanField field, boolean isVMField) {}
  public void doShort(net.endofcosmos.sword.hotspot.oops.ShortField field, boolean isVMField)     {}
  public void doInt(net.endofcosmos.sword.hotspot.oops.IntField field, boolean isVMField)         {}
  public void doLong(net.endofcosmos.sword.hotspot.oops.LongField field, boolean isVMField)       {}
  public void doFloat(net.endofcosmos.sword.hotspot.oops.FloatField field, boolean isVMField)     {}
  public void doDouble(net.endofcosmos.sword.hotspot.oops.DoubleField field, boolean isVMField)   {}
  public void doCInt(net.endofcosmos.sword.hotspot.oops.CIntField field, boolean isVMField)       {}
}
