/*
 * Copyright (c) 2000, 2020, Oracle and/or its affiliates. All rights reserved.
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

package net.endofcosmos.sword.hotspot.code;

import java.util.*;

import net.endofcosmos.sword.hotspot.code.CompressedReadStream;
import net.endofcosmos.sword.hotspot.code.NMethod;
import net.endofcosmos.sword.hotspot.code.ObjectValue;
import net.endofcosmos.sword.hotspot.code.ScopeValue;
import net.endofcosmos.sword.hotspot.debugger.*;
import net.endofcosmos.sword.hotspot.runtime.VM;
import net.endofcosmos.sword.hotspot.utilities.*;
import net.endofcosmos.sword.hotspot.oops.Method;

public class DebugInfoReadStream extends CompressedReadStream {
  private net.endofcosmos.sword.hotspot.code.NMethod code;
  private int InvocationEntryBCI;
  private List<net.endofcosmos.sword.hotspot.code.ObjectValue> objectPool;

  public DebugInfoReadStream(net.endofcosmos.sword.hotspot.code.NMethod code, int offset) {
    super(code.scopesDataBegin(), offset);
    InvocationEntryBCI = VM.getVM().getInvocationEntryBCI();
    this.code = code;
    this.objectPool = null;
  }

  public DebugInfoReadStream(net.endofcosmos.sword.hotspot.code.NMethod code, int offset, List<net.endofcosmos.sword.hotspot.code.ObjectValue> objectPool) {
    super(code.scopesDataBegin(), offset);
    InvocationEntryBCI = VM.getVM().getInvocationEntryBCI();
    this.code = code;
    this.objectPool = objectPool;
  }

  public OopHandle readOopHandle() {
    return code.getOopAt(readInt());
  }

  public Method readMethod() {
    return code.getMethodAt(readInt());
  }

  net.endofcosmos.sword.hotspot.code.ScopeValue readObjectValue() {
    int id = readInt();
    if (Assert.ASSERTS_ENABLED) {
      Assert.that(objectPool != null, "object pool does not exist");
      for (Iterator itr = objectPool.iterator(); itr.hasNext();) {
        net.endofcosmos.sword.hotspot.code.ObjectValue ov = (net.endofcosmos.sword.hotspot.code.ObjectValue) itr.next();
        Assert.that(ov.id() != id, "should not be read twice");
      }
    }
    net.endofcosmos.sword.hotspot.code.ObjectValue result = new net.endofcosmos.sword.hotspot.code.ObjectValue(id);
    // Cache the object since an object field could reference it.
    objectPool.add(result);
    result.readObject(this);
    return result;
  }

  net.endofcosmos.sword.hotspot.code.ScopeValue getCachedObject() {
    int id = readInt();
    Assert.that(objectPool != null, "object pool does not exist");
    for (Iterator itr = objectPool.iterator(); itr.hasNext();) {
      net.endofcosmos.sword.hotspot.code.ObjectValue ov = (net.endofcosmos.sword.hotspot.code.ObjectValue) itr.next();
      if (ov.id() == id) {
        return ov;
      }
    }
    Assert.that(false, "should not reach here");
    return null;
  }

  public int readBCI() {
    return readInt() + InvocationEntryBCI;
  }
}
