/*
 * Copyright (c) 2001, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.runtime;

import net.endofcosmos.sword.hotspot.oops.*;
import net.endofcosmos.sword.hotspot.runtime.BasicType;
import net.endofcosmos.sword.hotspot.runtime.BasicTypeSize;
import net.endofcosmos.sword.hotspot.runtime.SignatureIterator;

public abstract class SignatureInfo extends SignatureIterator {
  protected boolean hasIterated; // need this because iterate cannot be called in constructor (set is virtual!)
  protected int     size;
  protected int     type;        // BasicType

  protected void lazyIterate() {
    if (!hasIterated) {
      iterate();
      hasIterated = true;
    }
  }

  protected abstract void set(int size, int /*BasicType*/ type);

  public void doBool()                     { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTBooleanSize(), net.endofcosmos.sword.hotspot.runtime.BasicType.getTBoolean()); }
  public void doChar()                     { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTCharSize(),    net.endofcosmos.sword.hotspot.runtime.BasicType.getTChar());    }
  public void doFloat()                    { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTFloatSize(),   net.endofcosmos.sword.hotspot.runtime.BasicType.getTFloat());   }
  public void doDouble()                   { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTDoubleSize(),  net.endofcosmos.sword.hotspot.runtime.BasicType.getTDouble());  }
  public void doByte()                     { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTByteSize(),    net.endofcosmos.sword.hotspot.runtime.BasicType.getTByte());    }
  public void doShort()                    { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTShortSize(),   net.endofcosmos.sword.hotspot.runtime.BasicType.getTShort());   }
  public void doInt()                      { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTIntSize(),     net.endofcosmos.sword.hotspot.runtime.BasicType.getTInt());     }
  public void doLong()                     { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTLongSize(),    net.endofcosmos.sword.hotspot.runtime.BasicType.getTLong());    }
  public void doVoid()                     { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTVoidSize(),    net.endofcosmos.sword.hotspot.runtime.BasicType.getTVoid());    }
  public void doObject(int begin, int end) { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTObjectSize(),  net.endofcosmos.sword.hotspot.runtime.BasicType.getTObject());  }
  public void doArray(int begin, int end)  { set(net.endofcosmos.sword.hotspot.runtime.BasicTypeSize.getTArraySize(),   net.endofcosmos.sword.hotspot.runtime.BasicType.getTArray());   }

  public SignatureInfo(Symbol signature) {
    super(signature);

    type = net.endofcosmos.sword.hotspot.runtime.BasicType.getTIllegal();
  }

  public int size() { lazyIterate(); return size; }
  public int type() { lazyIterate(); return type; }
}
