/*
 * Copyright (c) 2000, 2021, Oracle and/or its affiliates. All rights reserved.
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
import net.endofcosmos.sword.hotspot.oops.BooleanField;
import net.endofcosmos.sword.hotspot.oops.ByteField;
import net.endofcosmos.sword.hotspot.oops.InstanceKlass;
import net.endofcosmos.sword.hotspot.oops.IntField;
import net.endofcosmos.sword.hotspot.oops.LongField;
import net.endofcosmos.sword.hotspot.oops.ObjArray;
import net.endofcosmos.sword.hotspot.oops.Oop;
import net.endofcosmos.sword.hotspot.oops.OopField;
import net.endofcosmos.sword.hotspot.oops.TypeArray;
import net.endofcosmos.sword.hotspot.runtime.*;
import net.endofcosmos.sword.hotspot.types.TypeDataBase;
import net.endofcosmos.sword.hotspot.utilities.*;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

/** A utility class encapsulating useful oop operations */

public class OopUtilities {

  // FIXME: access should be synchronized and cleared when VM is
  // resumed
  // String fields
  private static net.endofcosmos.sword.hotspot.oops.ByteField coderField;
  private static net.endofcosmos.sword.hotspot.oops.OopField valueField;
  // ThreadGroup fields
  private static net.endofcosmos.sword.hotspot.oops.OopField threadGroupParentField;
  private static net.endofcosmos.sword.hotspot.oops.OopField threadGroupNameField;
  private static net.endofcosmos.sword.hotspot.oops.IntField threadGroupNThreadsField;
  private static net.endofcosmos.sword.hotspot.oops.OopField threadGroupThreadsField;
  private static net.endofcosmos.sword.hotspot.oops.IntField threadGroupNGroupsField;
  private static net.endofcosmos.sword.hotspot.oops.OopField threadGroupGroupsField;
  // Thread fields
  private static net.endofcosmos.sword.hotspot.oops.OopField threadNameField;
  private static net.endofcosmos.sword.hotspot.oops.OopField threadGroupField;
  private static net.endofcosmos.sword.hotspot.oops.LongField threadEETopField;
  //tid field is new since 1.5
  private static net.endofcosmos.sword.hotspot.oops.LongField threadTIDField;
  // threadStatus field is new since 1.5
  private static net.endofcosmos.sword.hotspot.oops.IntField threadStatusField;
  // parkBlocker field is new since 1.6
  private static net.endofcosmos.sword.hotspot.oops.OopField threadParkBlockerField;

  private static net.endofcosmos.sword.hotspot.oops.IntField threadPriorityField;
  private static net.endofcosmos.sword.hotspot.oops.BooleanField threadDaemonField;

  // possible values of JavaThreadStatus
  public static int THREAD_STATUS_NEW;

  public static int THREAD_STATUS_RUNNABLE;
  public static int THREAD_STATUS_SLEEPING;
  public static int THREAD_STATUS_IN_OBJECT_WAIT;
  public static int THREAD_STATUS_IN_OBJECT_WAIT_TIMED;
  public static int THREAD_STATUS_PARKED;
  public static int THREAD_STATUS_PARKED_TIMED;
  public static int THREAD_STATUS_BLOCKED_ON_MONITOR_ENTER;
  public static int THREAD_STATUS_TERMINATED;

  // java.util.concurrent.locks.AbstractOwnableSynchronizer fields
  private static net.endofcosmos.sword.hotspot.oops.OopField absOwnSyncOwnerThreadField;

  private static final int JVMTI_THREAD_STATE_ALIVE = 0x0001;

  static {
    VM.registerVMInitializedObserver(new Observer() {
        public void update(Observable o, Object data) {
          initialize(VM.getVM().getTypeDataBase());
        }
      });
  }

  private static synchronized void initialize(TypeDataBase db) {
    // FIXME: don't need this observer; however, do need a VM resumed
    // and suspended observer to refetch fields
  }

  public static String charArrayToString(net.endofcosmos.sword.hotspot.oops.TypeArray charArray) {
    if (charArray == null) {
      return null;
    }
    int length = (int)charArray.getLength();
    StringBuilder buf = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      buf.append(charArray.getCharAt(i));
    }
    return buf.toString();
  }

  public static String byteArrayToString(net.endofcosmos.sword.hotspot.oops.TypeArray byteArray, byte coder) {
    if (byteArray == null) {
      return null;
    }
    int length = (int)byteArray.getLength() >> coder;
    StringBuilder buf = new StringBuilder(length);
    if (coder == 0) {
      // Latin1 encoded
      for (int i = 0; i < length; i++) {
        buf.append((char)(byteArray.getByteAt(i) & 0xff));
      }
    } else {
      // UTF16 encoded
      for (int i = 0; i < length; i++) {
        buf.append(byteArray.getCharAt(i));
      }
    }
    return buf.toString();
  }

  public static String escapeString(String s) {
    StringBuilder sb = null;
    for (int index = 0; index < s.length(); index++) {
      char value = s.charAt(index);
      if (value >= 32 && value < 127 || value == '\'' || value == '\\') {
        if (sb != null) {
          sb.append(value);
        }
      } else {
        if (sb == null) {
          sb = new StringBuilder(s.length() * 2);
          sb.append(s, 0, index);
        }
        sb.append("\\u");
        if (value < 0x10) sb.append("000");
        else if (value < 0x100) sb.append("00");
        else if (value < 0x1000) sb.append("0");
        sb.append(Integer.toHexString(value));
      }
    }
    if (sb != null) {
      return sb.toString();
    }
    return s;
  }

  public static String stringOopToString(net.endofcosmos.sword.hotspot.oops.Oop stringOop) {
    InstanceKlass k = (InstanceKlass) stringOop.getKlass();
    coderField  = (net.endofcosmos.sword.hotspot.oops.ByteField) k.findField("coder", "B");
    valueField  = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("value",  "[B");
    if (Assert.ASSERTS_ENABLED) {
       Assert.that(coderField != null, "Field \'coder\' of java.lang.String not found");
       Assert.that(valueField != null, "Field \'value\' of java.lang.String not found");
    }
    return byteArrayToString((net.endofcosmos.sword.hotspot.oops.TypeArray) valueField.getValue(stringOop), coderField.getValue(stringOop));
  }

  public static String stringOopToEscapedString(net.endofcosmos.sword.hotspot.oops.Oop stringOop) {
    return escapeString(stringOopToString(stringOop));
  }

  private static void initThreadGroupFields() {
    if (threadGroupParentField == null) {
      SystemDictionary sysDict = VM.getVM().getSystemDictionary();
      InstanceKlass k = sysDict.getThreadGroupKlass();
      threadGroupParentField   = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("parent",   "Ljava/lang/ThreadGroup;");
      threadGroupNameField     = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("name",     "Ljava/lang/String;");
      threadGroupNThreadsField = (net.endofcosmos.sword.hotspot.oops.IntField) k.findField("nthreads", "I");
      threadGroupThreadsField  = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("threads",  "[Ljava/lang/Thread;");
      threadGroupNGroupsField  = (net.endofcosmos.sword.hotspot.oops.IntField) k.findField("ngroups",  "I");
      threadGroupGroupsField   = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("groups",   "[Ljava/lang/ThreadGroup;");
      if (Assert.ASSERTS_ENABLED) {
        Assert.that(threadGroupParentField   != null &&
                    threadGroupNameField     != null &&
                    threadGroupNThreadsField != null &&
                    threadGroupThreadsField  != null &&
                    threadGroupNGroupsField  != null &&
                    threadGroupGroupsField   != null, "must find all java.lang.ThreadGroup fields");
      }
    }
  }

  public static net.endofcosmos.sword.hotspot.oops.Oop threadGroupOopGetParent(net.endofcosmos.sword.hotspot.oops.Oop threadGroupOop) {
    initThreadGroupFields();
    return threadGroupParentField.getValue(threadGroupOop);
  }

  public static String threadGroupOopGetName(net.endofcosmos.sword.hotspot.oops.Oop threadGroupOop) {
    initThreadGroupFields();
    return stringOopToString(threadGroupNameField.getValue(threadGroupOop));
  }

  public static net.endofcosmos.sword.hotspot.oops.Oop[] threadGroupOopGetThreads(net.endofcosmos.sword.hotspot.oops.Oop threadGroupOop) {
    initThreadGroupFields();
    int nthreads = threadGroupNThreadsField.getValue(threadGroupOop);
    net.endofcosmos.sword.hotspot.oops.Oop[] result = new net.endofcosmos.sword.hotspot.oops.Oop[nthreads];
    net.endofcosmos.sword.hotspot.oops.ObjArray threads = (net.endofcosmos.sword.hotspot.oops.ObjArray) threadGroupThreadsField.getValue(threadGroupOop);
    for (int i = 0; i < nthreads; i++) {
      result[i] = threads.getObjAt(i);
    }
    return result;
  }

  public static net.endofcosmos.sword.hotspot.oops.Oop[] threadGroupOopGetGroups(net.endofcosmos.sword.hotspot.oops.Oop threadGroupOop) {
    initThreadGroupFields();
    int ngroups = threadGroupNGroupsField.getValue(threadGroupOop);
    net.endofcosmos.sword.hotspot.oops.Oop[] result = new net.endofcosmos.sword.hotspot.oops.Oop[ngroups];
    net.endofcosmos.sword.hotspot.oops.ObjArray groups = (net.endofcosmos.sword.hotspot.oops.ObjArray) threadGroupGroupsField.getValue(threadGroupOop);
    for (int i = 0; i < ngroups; i++) {
      result[i] = groups.getObjAt(i);
    }
    return result;
  }

  private static void initThreadFields() {
    if (threadNameField == null) {
      SystemDictionary sysDict = VM.getVM().getSystemDictionary();
      InstanceKlass k = sysDict.getThreadKlass();
      threadNameField  = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("name", "Ljava/lang/String;");
      threadGroupField = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("group", "Ljava/lang/ThreadGroup;");
      threadEETopField = (net.endofcosmos.sword.hotspot.oops.LongField) k.findField("eetop", "J");
      threadTIDField = (net.endofcosmos.sword.hotspot.oops.LongField) k.findField("tid", "J");
      threadStatusField = (net.endofcosmos.sword.hotspot.oops.IntField) k.findField("threadStatus", "I");
      threadParkBlockerField = (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("parkBlocker",
                                     "Ljava/lang/Object;");
      threadPriorityField = (net.endofcosmos.sword.hotspot.oops.IntField) k.findField("priority", "I");
      threadDaemonField = (net.endofcosmos.sword.hotspot.oops.BooleanField) k.findField("daemon", "Z");
      TypeDataBase db = VM.getVM().getTypeDataBase();
      THREAD_STATUS_NEW = db.lookupIntConstant("JavaThreadStatus::NEW").intValue();

      THREAD_STATUS_RUNNABLE = db.lookupIntConstant("JavaThreadStatus::RUNNABLE").intValue();
      THREAD_STATUS_SLEEPING = db.lookupIntConstant("JavaThreadStatus::SLEEPING").intValue();
      THREAD_STATUS_IN_OBJECT_WAIT = db.lookupIntConstant("JavaThreadStatus::IN_OBJECT_WAIT").intValue();
      THREAD_STATUS_IN_OBJECT_WAIT_TIMED = db.lookupIntConstant("JavaThreadStatus::IN_OBJECT_WAIT_TIMED").intValue();
      THREAD_STATUS_PARKED = db.lookupIntConstant("JavaThreadStatus::PARKED").intValue();
      THREAD_STATUS_PARKED_TIMED = db.lookupIntConstant("JavaThreadStatus::PARKED_TIMED").intValue();
      THREAD_STATUS_BLOCKED_ON_MONITOR_ENTER = db.lookupIntConstant("JavaThreadStatus::BLOCKED_ON_MONITOR_ENTER").intValue();
      THREAD_STATUS_TERMINATED = db.lookupIntConstant("JavaThreadStatus::TERMINATED").intValue();

      if (Assert.ASSERTS_ENABLED) {
        // it is okay to miss threadStatusField, because this was
        // introduced only in 1.5 JDK.
        Assert.that(threadNameField   != null &&
                    threadGroupField  != null &&
                    threadEETopField  != null, "must find all java.lang.Thread fields");
      }
    }
  }

  public static net.endofcosmos.sword.hotspot.oops.Oop threadOopGetThreadGroup(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    return threadGroupField.getValue(threadOop);
  }

  public static String threadOopGetName(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    return stringOopToString(threadNameField.getValue(threadOop));
  }

  /** May return null if, e.g., thread was not started */
  public static JavaThread threadOopGetJavaThread(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    Address addr = threadOop.getHandle().getAddressAt(threadEETopField.getOffset());
    if (addr == null) {
      return null;
    }
    return VM.getVM().getThreads().createJavaThreadWrapper(addr);
  }

  public static long threadOopGetTID(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    if (threadTIDField != null) {
      return threadTIDField.getValue(threadOop);
    } else {
      return 0;
    }
  }

  /** returns value of java.lang.Thread.threadStatus field */
  public static int threadOopGetThreadStatus(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    // The threadStatus is only present starting in 1.5
    if (threadStatusField != null) {
      return (int) threadStatusField.getValue(threadOop);
    } else {
      // All we can easily figure out is if it is alive, but that is
      // enough info for a valid unknown status.
      JavaThread thr = threadOopGetJavaThread(threadOop);
      if (thr == null) {
        // the thread hasn't run yet or is in the process of exiting
        return THREAD_STATUS_NEW;
      } else {
        return JVMTI_THREAD_STATE_ALIVE;
      }
    }
  }

  /** returns value of java.lang.Thread.parkBlocker field */
  public static net.endofcosmos.sword.hotspot.oops.Oop threadOopGetParkBlocker(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    if (threadParkBlockerField != null) {
      return threadParkBlockerField.getValue(threadOop);
    }
    return null;
  }

  // initialize fields for j.u.c.l AbstractOwnableSynchornizer class
  private static void initAbsOwnSyncFields() {
    if (absOwnSyncOwnerThreadField == null) {
       SystemDictionary sysDict = VM.getVM().getSystemDictionary();
       InstanceKlass k = sysDict.getAbstractOwnableSynchronizerKlass();
       absOwnSyncOwnerThreadField =
           (net.endofcosmos.sword.hotspot.oops.OopField) k.findField("exclusiveOwnerThread",
                                  "Ljava/lang/Thread;");
    }
  }

  // return exclusiveOwnerThread field of AbstractOwnableSynchronizer class
  public static net.endofcosmos.sword.hotspot.oops.Oop abstractOwnableSynchronizerGetOwnerThread(net.endofcosmos.sword.hotspot.oops.Oop oop) {
    initAbsOwnSyncFields();
    if (absOwnSyncOwnerThreadField == null) {
      return null; // pre-1.6 VM?
    } else {
      return absOwnSyncOwnerThreadField.getValue(oop);
    }
  }

  public static int threadOopGetPriority(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    if (threadPriorityField != null) {
      return threadPriorityField.getValue(threadOop);
    } else {
      return 0;
    }
  }

  public static boolean threadOopGetDaemon(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    initThreadFields();
    if (threadDaemonField != null) {
      return threadDaemonField.getValue(threadOop);
    } else {
      return false;
    }
  }

  public static String threadOopGetThreadStatusName(net.endofcosmos.sword.hotspot.oops.Oop threadOop) {
    int status = OopUtilities.threadOopGetThreadStatus(threadOop);
    if(status == THREAD_STATUS_NEW){
      return "NEW";
    }else if(status == THREAD_STATUS_RUNNABLE){
      return "RUNNABLE";
    }else if(status == THREAD_STATUS_SLEEPING){
      return "TIMED_WAITING (sleeping)";
    }else if(status == THREAD_STATUS_IN_OBJECT_WAIT){
      return "WAITING (on object monitor)";
    }else if(status == THREAD_STATUS_IN_OBJECT_WAIT_TIMED){
      return "TIMED_WAITING (on object monitor)";
    }else if(status == THREAD_STATUS_PARKED){
      return "WAITING (parking)";
    }else if(status == THREAD_STATUS_PARKED_TIMED){
      return "TIMED_WAITING (parking)";
    }else if(status == THREAD_STATUS_BLOCKED_ON_MONITOR_ENTER){
      return "BLOCKED (on object monitor)";
    }else if(status == THREAD_STATUS_TERMINATED){
      return "TERMINATED";
    }
    return "UNKNOWN";
  }
}
