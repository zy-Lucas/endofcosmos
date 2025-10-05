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

import java.io.*;
import java.util.*;
import net.endofcosmos.sword.hotspot.debugger.*;
import net.endofcosmos.sword.hotspot.oops.*;
import net.endofcosmos.sword.hotspot.oops.BitData;
import net.endofcosmos.sword.hotspot.oops.BranchData;
import net.endofcosmos.sword.hotspot.oops.CIntField;
import net.endofcosmos.sword.hotspot.oops.DataLayout;
import net.endofcosmos.sword.hotspot.oops.JumpData;
import net.endofcosmos.sword.hotspot.oops.Klass;
import net.endofcosmos.sword.hotspot.oops.Metadata;
import net.endofcosmos.sword.hotspot.oops.Method;
import net.endofcosmos.sword.hotspot.oops.RetData;
import net.endofcosmos.sword.hotspot.runtime.*;
import net.endofcosmos.sword.hotspot.types.*;
import net.endofcosmos.sword.hotspot.utilities.*;
import net.endofcosmos.sword.hotspot.utilities.Observable;
import net.endofcosmos.sword.hotspot.utilities.Observer;

// A MethodData provides interpreter profiling information

public class MethodData extends net.endofcosmos.sword.hotspot.oops.Metadata implements MethodDataInterface<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> {
  static int TypeProfileWidth = 2;
  static int BciProfileWidth = 2;
  static int CompileThreshold;

  static int Reason_many;                 // indicates presence of several reasons
  static int Reason_none;                 // indicates absence of a relevant deopt.
  static int Reason_LIMIT;
  static int Reason_RECORDED_LIMIT;       // some are not recorded per bc

  private static String[] trapReasonName;

  static String trapReasonName(int reason) {
    if (reason == Reason_many)  return "many";
    if (reason < Reason_LIMIT)
      return trapReasonName[reason];
    return "reason" + reason;
  }


  static int trapStateReason(int trapState) {
    // This assert provides the link between the width of DataLayout.trapBits
    // and the encoding of "recorded" reasons.  It ensures there are enough
    // bits to store all needed reasons in the per-BCI MDO profile.
    // assert(dsReasonMask >= reasonRecordedLimit, "enough bits");
    int recompileBit = (trapState & dsRecompileBit);
    trapState -= recompileBit;
    if (trapState == dsReasonMask) {
      return Reason_many;
    } else {
      // assert((int)reasonNone == 0, "state=0 => Reason_none");
      return trapState;
    }
  }


  static final int dsReasonMask   = net.endofcosmos.sword.hotspot.oops.DataLayout.trapMask >> 1;
  static final int dsRecompileBit = net.endofcosmos.sword.hotspot.oops.DataLayout.trapMask - dsReasonMask;

  static boolean trapStateIsRecompiled(int trapState) {
    return (trapState & dsRecompileBit) != 0;
  }

  static boolean reasonIsRecordedPerBytecode(int reason) {
    return reason > Reason_none && reason < Reason_RECORDED_LIMIT;
  }
  static int trapStateAddReason(int trapState, int reason) {
    // assert(reasonIsRecordedPerBytecode((DeoptReason)reason) || reason == reasonMany, "valid reason");
    int recompileBit = (trapState & dsRecompileBit);
    trapState -= recompileBit;
    if (trapState == dsReasonMask) {
      return trapState + recompileBit;     // already at state lattice bottom
    } else if (trapState == reason) {
      return trapState + recompileBit;     // the condition is already true
    } else if (trapState == 0) {
      return reason + recompileBit;          // no condition has yet been true
    } else {
      return dsReasonMask + recompileBit;  // fall to state lattice bottom
    }
  }
  static int trapStateSetRecompiled(int trapState, boolean z) {
    if (z)  return trapState |  dsRecompileBit;
    else    return trapState & ~dsRecompileBit;
  }

  static String formatTrapState(int trapState) {
    int reason      = trapStateReason(trapState);
    boolean     recompFlag = trapStateIsRecompiled(trapState);
    // Re-encode the state from its decoded components.
    int decodedState = 0;
    if (reasonIsRecordedPerBytecode(reason) || reason == Reason_many)
      decodedState = trapStateAddReason(decodedState, reason);
    if (recompFlag)
      decodedState = trapStateSetRecompiled(decodedState, recompFlag);
    // If the state re-encodes properly, format it symbolically.
    // Because this routine is used for debugging and diagnostics,
    // be robust even if the state is a strange value.
    if (decodedState != trapState) {
      // Random buggy state that doesn't decode??
      return "#" + trapState;
    } else {
      return trapReasonName(reason) + (recompFlag ? " recompiled" : "");
    }
  }



  static {
    VM.registerVMInitializedObserver(new Observer() {
        public void update(Observable o, Object data) {
          initialize(VM.getVM().getTypeDataBase());
        }
      });
  }

  private static synchronized void initialize(TypeDataBase db) throws WrongTypeException {
    Type type      = db.lookupType("MethodData");
    baseOffset     = type.getSize();

    size           = new net.endofcosmos.sword.hotspot.oops.CIntField(type.getCIntegerField("_size"), 0);
    method         = new MetadataField(type.getAddressField("_method"), 0);

    VM.Flag[] flags = VM.getVM().getCommandLineFlags();
    for (int f = 0; f < flags.length; f++) {
      VM.Flag flag = flags[f];
      if (flag.getName().equals("TypeProfileWidth")) {
        TypeProfileWidth = (int)flag.getIntx();
      } else if (flag.getName().equals("BciProfileWidth")) {
        BciProfileWidth = (int)flag.getIntx();
      } else if (flag.getName().equals("CompileThreshold")) {
        CompileThreshold = (int)flag.getIntx();
      }
    }

    cellSize = (int)VM.getVM().getAddressSize();

    dataSize     = new net.endofcosmos.sword.hotspot.oops.CIntField(type.getCIntegerField("_data_size"), 0);
    data         = type.getAddressField("_data[0]");

    parametersTypeDataDi = new net.endofcosmos.sword.hotspot.oops.CIntField(type.getCIntegerField("_parameters_type_data_di"), 0);

    sizeofMethodDataOopDesc = (int)type.getSize();

    Reason_many            = db.lookupIntConstant("Deoptimization::Reason_many").intValue();
    Reason_none            = db.lookupIntConstant("Deoptimization::Reason_none").intValue();
    Reason_LIMIT           = db.lookupIntConstant("Deoptimization::Reason_LIMIT").intValue();
    Reason_RECORDED_LIMIT  = db.lookupIntConstant("Deoptimization::Reason_RECORDED_LIMIT").intValue();

    trapReasonName = new String[Reason_LIMIT];

    // Find Deopt reasons
    Iterator i = db.getIntConstants();
    String prefix = "Deoptimization::Reason_";
    while (i.hasNext()) {
      String name = (String)i.next();
      if (name.startsWith(prefix)) {
        // Strip prefix
        if (!name.endsWith("Reason_many") &&
            !name.endsWith("Reason_LIMIT") &&
            !name.endsWith("Reason_RECORDED_LIMIT")) {
          String trimmed = name.substring(prefix.length());
          int value = db.lookupIntConstant(name).intValue();
          if (trapReasonName[value] != null) {
            throw new InternalError("duplicate reasons: " + trapReasonName[value] + " " + trimmed);
          }
          trapReasonName[value] = trimmed;
        }
      }
    }
    for (int index = 0; index < trapReasonName.length; index++) {
      if (trapReasonName[index] == null) {
        throw new InternalError("missing reason for " + index);
      }
    }
  }

  public MethodData(Address addr) {
    super(addr);
  }

  public net.endofcosmos.sword.hotspot.oops.Klass getKlassAtAddress(Address addr) {
    return (net.endofcosmos.sword.hotspot.oops.Klass) net.endofcosmos.sword.hotspot.oops.Metadata.instantiateWrapperFor(addr);
  }

  public net.endofcosmos.sword.hotspot.oops.Method getMethodAtAddress(Address addr) {
    return (net.endofcosmos.sword.hotspot.oops.Method) net.endofcosmos.sword.hotspot.oops.Metadata.instantiateWrapperFor(addr);
  }

  public void printKlassValueOn(net.endofcosmos.sword.hotspot.oops.Klass klass, PrintStream st) {
    klass.printValueOn(st);
  }

  public void printMethodValueOn(net.endofcosmos.sword.hotspot.oops.Method method, PrintStream st) {
    method.printValueOn(st);
  }

  public boolean isMethodData()        { return true; }

  private static long baseOffset;
  private static net.endofcosmos.sword.hotspot.oops.CIntField size;
  private static MetadataField  method;
  private static net.endofcosmos.sword.hotspot.oops.CIntField dataSize;
  private static AddressField data;
  private static net.endofcosmos.sword.hotspot.oops.CIntField parametersTypeDataDi;
  public static int sizeofMethodDataOopDesc;
  public static int cellSize;

  public net.endofcosmos.sword.hotspot.oops.Method getMethod() {
    return (net.endofcosmos.sword.hotspot.oops.Method) method.getValue(this);
  }

  public void printValueOn(PrintStream tty) {
    net.endofcosmos.sword.hotspot.oops.Method m = getMethod();
    tty.print("MethodData for " + m.getName().asString() + m.getSignature().asString());
  }

  public void iterateFields(MetadataVisitor visitor) {
    super.iterateFields(visitor);
    visitor.doMetadata(method, true);
    visitor.doCInt(size, true);
  }

  int dataSize() {
    if (dataSize == null) {
      return 0;
    } else {
      return (int)dataSize.getValue(getAddress());
    }
  }

  int sizeInBytes() {
    if (size == null) {
      return 0;
    } else {
      return (int)size.getValue(getAddress());
    }
  }

  int size() {
    return (int)alignSize(VM.getVM().alignUp(sizeInBytes(), VM.getVM().getBytesPerWord())/VM.getVM().getBytesPerWord());
  }

  ParametersTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> parametersTypeData() {
    int di = (int)parametersTypeDataDi.getValue(getAddress());
    if (di == -1 || di == -2) {
      return null;
    }
    net.endofcosmos.sword.hotspot.oops.DataLayout dataLayout = new net.endofcosmos.sword.hotspot.oops.DataLayout(this, di + (int)data.getOffset());
    return new ParametersTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
  }

  boolean outOfBounds(int dataIndex) {
    return dataIndex >= dataSize();
  }

  ProfileData dataAt(int dataIndex) {
    if (outOfBounds(dataIndex)) {
      return null;
    }
    net.endofcosmos.sword.hotspot.oops.DataLayout dataLayout = new net.endofcosmos.sword.hotspot.oops.DataLayout(this, dataIndex + (int)data.getOffset());

    switch (dataLayout.tag()) {
    case net.endofcosmos.sword.hotspot.oops.DataLayout.noTag:
    default:
      throw new InternalError(dataIndex + " " + dataSize() + " " + dataLayout.tag());
    case net.endofcosmos.sword.hotspot.oops.DataLayout.bitDataTag:
      return new net.endofcosmos.sword.hotspot.oops.BitData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.counterDataTag:
      return new CounterData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.jumpDataTag:
      return new net.endofcosmos.sword.hotspot.oops.JumpData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.receiverTypeDataTag:
      return new ReceiverTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.virtualCallDataTag:
      return new VirtualCallData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.retDataTag:
      return new net.endofcosmos.sword.hotspot.oops.RetData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.branchDataTag:
      return new net.endofcosmos.sword.hotspot.oops.BranchData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.multiBranchDataTag:
      return new MultiBranchData(dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.callTypeDataTag:
      return new CallTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.virtualCallTypeDataTag:
      return new VirtualCallTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
    case net.endofcosmos.sword.hotspot.oops.DataLayout.parametersTypeDataTag:
      return new ParametersTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dataLayout);
    }
  }

  int dpToDi(int dp) {
    // this in an offset from the base of the MDO, so convert to offset into _data
    return dp - (int)data.getOffset();
  }

  int firstDi() { return 0; }
  public ProfileData firstData() { return dataAt(firstDi()); }
  public ProfileData nextData(ProfileData current) {
    int currentIndex = dpToDi(current.dp());
    int nextIndex = currentIndex + current.sizeInBytes();
    return dataAt(nextIndex);
  }
  boolean isValid(ProfileData current) { return current != null; }

  net.endofcosmos.sword.hotspot.oops.DataLayout limitDataPosition() {
    return new net.endofcosmos.sword.hotspot.oops.DataLayout(this, dataSize() + (int)data.getOffset());
  }

  net.endofcosmos.sword.hotspot.oops.DataLayout extraDataBase() {
    return limitDataPosition();
  }

  net.endofcosmos.sword.hotspot.oops.DataLayout extraDataLimit() {
    return new net.endofcosmos.sword.hotspot.oops.DataLayout(this, sizeInBytes());
  }

  static public int extraNbCells(net.endofcosmos.sword.hotspot.oops.DataLayout dataLayout) {
    int nbCells = 0;
    switch(dataLayout.tag()) {
    case net.endofcosmos.sword.hotspot.oops.DataLayout.bitDataTag:
    case net.endofcosmos.sword.hotspot.oops.DataLayout.noTag:
      nbCells = net.endofcosmos.sword.hotspot.oops.BitData.staticCellCount();
      break;
    case net.endofcosmos.sword.hotspot.oops.DataLayout.speculativeTrapDataTag:
      nbCells = SpeculativeTrapData.staticCellCount();
      break;
    default:
      throw new InternalError("unexpected tag " +  dataLayout.tag());
    }
    return nbCells;
  }

  net.endofcosmos.sword.hotspot.oops.DataLayout nextExtra(net.endofcosmos.sword.hotspot.oops.DataLayout dataLayout) {
    return new net.endofcosmos.sword.hotspot.oops.DataLayout(this, dataLayout.dp() + net.endofcosmos.sword.hotspot.oops.DataLayout.computeSizeInBytes(extraNbCells(dataLayout)));
  }

  public void printDataOn(PrintStream st) {
    if (parametersTypeData() != null) {
      parametersTypeData().printDataOn(st);
    }
    ProfileData data = firstData();
    for ( ; isValid(data); data = nextData(data)) {
      st.print(dpToDi(data.dp()));
      st.print(" ");
      // st->fillTo(6);
      data.printDataOn(st);
    }
    st.println("--- Extra data:");
    net.endofcosmos.sword.hotspot.oops.DataLayout dp    = extraDataBase();
    net.endofcosmos.sword.hotspot.oops.DataLayout end   = extraDataLimit();
    for (;; dp = nextExtra(dp)) {
      switch(dp.tag()) {
      case net.endofcosmos.sword.hotspot.oops.DataLayout.noTag:
        continue;
      case net.endofcosmos.sword.hotspot.oops.DataLayout.bitDataTag:
        data = new net.endofcosmos.sword.hotspot.oops.BitData(dp);
        break;
      case net.endofcosmos.sword.hotspot.oops.DataLayout.speculativeTrapDataTag:
        data = new SpeculativeTrapData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dp);
        break;
      case net.endofcosmos.sword.hotspot.oops.DataLayout.argInfoDataTag:
        data = new ArgInfoData(dp);
        dp = end; // ArgInfoData is at the end of extra data section.
        break;
      default:
        throw new InternalError("unexpected tag " +  dp.tag());
      }
      st.print(dpToDi(data.dp()));
      st.print(" ");
      data.printDataOn(st);
      if (dp == end) return;
    }
  }

  private byte[] fetchDataAt(Address base, long offset, long size) {
    byte[] result = new byte[(int)size];
    for (int i = 0; i < size; i++) {
      result[i] = base.getJByteAt(offset + i);
    }
    return result;
  }

  public byte[] orig() {
    // fetch the orig MethodData data between header and dataSize
    return fetchDataAt(getAddress(), 0, sizeofMethodDataOopDesc);
  }

  public long[] data() {
    // Read the data as an array of intptr_t elements
    Address base = getAddress();
    long offset = data.getOffset();
    int elements = dataSize() / cellSize;
    long[] result = new long[elements];
    for (int i = 0; i < elements; i++) {
      Address value = base.getAddressAt(offset + i * MethodData.cellSize);
      if (value != null) {
        result[i] = value.minus(null);
      }
    }
    return result;
  }

  // Get a measure of how much mileage the method has on it.
  int mileageOf(net.endofcosmos.sword.hotspot.oops.Method method) {
    long mileage = 0;
    long iic = method.interpreterInvocationCount();
    if (mileage < iic)  mileage = iic;

    long ic = method.getInvocationCount();
    long bc = method.getBackedgeCount();

    long icval = ic >> 3;
    if ((ic & 4) != 0) icval += CompileThreshold;
    if (mileage < icval)  mileage = icval;
    long bcval = bc >> 3;
    if ((bc & 4) != 0) bcval += CompileThreshold;
    if (mileage < bcval)  mileage = bcval;
    return (int)mileage;
  }

  public int currentMileage() {
    return 20000;
  }

  int dumpReplayDataTypeHelper(PrintStream out, int round, int count, int index, ProfileData pdata, net.endofcosmos.sword.hotspot.oops.Klass k) {
    if (k != null) {
      if (round == 0) count++;
      else out.print(" " +
                     (dpToDi(pdata.dp() +
                             pdata.cellOffset(index)) / cellSize) + " " +
                     k.getName().asString());
    }
    return count;
  }

  int dumpReplayDataReceiverTypeHelper(PrintStream out, int round, int count, ReceiverTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> vdata) {
    for (int i = 0; i < vdata.rowLimit(); i++) {
      net.endofcosmos.sword.hotspot.oops.Klass k = vdata.receiver(i);
      count = dumpReplayDataTypeHelper(out, round, count, vdata.receiverCellIndex(i), vdata, k);
    }
    return count;
  }

  int dumpReplayDataCallTypeHelper(PrintStream out, int round, int count, CallTypeDataInterface<net.endofcosmos.sword.hotspot.oops.Klass> callTypeData) {
    if (callTypeData.hasArguments()) {
      for (int i = 0; i < callTypeData.numberOfArguments(); i++) {
        count = dumpReplayDataTypeHelper(out, round, count, callTypeData.argumentTypeIndex(i), (ProfileData)callTypeData, callTypeData.argumentType(i));
      }
    }
    if (callTypeData.hasReturn()) {
      count = dumpReplayDataTypeHelper(out, round, count, callTypeData.returnTypeIndex(), (ProfileData)callTypeData, callTypeData.returnType());
    }
    return count;
  }

  int dumpReplayDataExtraDataHelper(PrintStream out, int round, int count) {
    net.endofcosmos.sword.hotspot.oops.DataLayout dp    = extraDataBase();
    net.endofcosmos.sword.hotspot.oops.DataLayout end   = extraDataLimit();

    for (;dp != end; dp = nextExtra(dp)) {
      switch(dp.tag()) {
      case net.endofcosmos.sword.hotspot.oops.DataLayout.noTag:
      case net.endofcosmos.sword.hotspot.oops.DataLayout.argInfoDataTag:
        return count;
      case net.endofcosmos.sword.hotspot.oops.DataLayout.bitDataTag:
        break;
      case net.endofcosmos.sword.hotspot.oops.DataLayout.speculativeTrapDataTag: {
        SpeculativeTrapData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> data = new SpeculativeTrapData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>(this, dp);
        net.endofcosmos.sword.hotspot.oops.Method m = data.method();
        if (m != null) {
          if (round == 0) {
            count++;
          } else {
            out.print(" " +  (dpToDi(data.dp() + data.cellOffset(SpeculativeTrapData.methodIndex())) / cellSize) + " " +  m.nameAsAscii());
          }
        }
        break;
      }
      default:
        throw new InternalError("bad tag "  + dp.tag());
      }
    }
    return count;
  }

  public void dumpReplayData(PrintStream out) {
    net.endofcosmos.sword.hotspot.oops.Method method = getMethod();
    out.print("ciMethodData " + method.nameAsAscii()
              + " " + "2" + " " +
              currentMileage());
    byte[] orig = orig();
    out.print(" orig " + orig.length);
    for (int i = 0; i < orig.length; i++) {
      out.print(" " + (orig[i] & 0xff));
    }

    long[] data = data();
    out.print(" data " +  data.length);
    for (int i = 0; i < data.length; i++) {
      out.print(" 0x" + Long.toHexString(data[i]));
    }
    int count = 0;
    ParametersTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> parameters = parametersTypeData();
    for (int round = 0; round < 2; round++) {
      if (round == 1) out.print(" oops " + count);
      ProfileData pdata = firstData();
      for ( ; isValid(pdata); pdata = nextData(pdata)) {
        if (pdata instanceof ReceiverTypeData) {
          @SuppressWarnings("unchecked")
          ReceiverTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method> receiverTypeData = (ReceiverTypeData<net.endofcosmos.sword.hotspot.oops.Klass, net.endofcosmos.sword.hotspot.oops.Method>)pdata;
          count = dumpReplayDataReceiverTypeHelper(out, round, count, receiverTypeData);
        }
        if (pdata instanceof CallTypeDataInterface) {
          @SuppressWarnings("unchecked")
          CallTypeDataInterface<net.endofcosmos.sword.hotspot.oops.Klass> callTypeData = (CallTypeDataInterface<net.endofcosmos.sword.hotspot.oops.Klass>)pdata;
          count = dumpReplayDataCallTypeHelper(out, round, count, callTypeData);
        }
      }
      if (parameters != null) {
        for (int i = 0; i < parameters.numberOfParameters(); i++) {
          count = dumpReplayDataTypeHelper(out, round, count, ParametersTypeData.typeIndex(i), parameters, parameters.type(i));
        }
      }
    }
    count = 0;
    for (int round = 0; round < 2; round++) {
      if (round == 1) out.print(" methods " + count);
      count = dumpReplayDataExtraDataHelper(out, round, count);
    }
    out.println();
  }
}
