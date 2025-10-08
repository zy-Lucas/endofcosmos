package net.endofcosmos.sword;

import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.Utils;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        readVmIntConstants();
        readVmStructs();
        long addr = Native.lookupInSelf("JVM_IsHiddenClass");
        System.out.println("JVM_IsHiddenClass at: 0x" + Long.toHexString(addr));

        Unsafe u = Utils.UNSAFE;

        final int LDR_MASK = 0xFFC00000;          // 31..22 = 0b1011100100
        final int LDR_PATTERN = 0xB9400000;       // ldr (unsigned immediate) 32-bit
        int ldrCount = 0;
        int offset = -1;
        outer:
        for (int i = 0; i < 512; i++) {
            int ins = u.getInt(addr + i * 4);
            if ((ins & LDR_MASK) == LDR_PATTERN) {
                ldrCount++;
                if (ldrCount == 6) {              // 第 6 条
                    offset = (ins >>> 10) & 0xFFF; // imm12 (bytes)
                    System.out.printf("6th ldr = 0x%08x  imm=+%d (0x%x)%n",
                            ins, offset, offset);
                    break outer;
                }
            }
        }
        if (offset == -1) throw new IllegalStateException("6th ldr not found");
    }

    private static void readVmIntConstants() {
        long entry = Utils.find0("gHotSpotVMLongConstants");
        long nameOffset = Utils.find0("gHotSpotVMLongConstantEntryNameOffset");
        long valueOffset = Utils.find0("gHotSpotVMLongConstantEntryValueOffset");
        long arrayStride = Utils.find0("gHotSpotVMLongConstantEntryArrayStride");

        while(true) {
            String name = getStringRef(entry + nameOffset);
            if (name == null) {
                return;
            }

            int value = Utils.UNSAFE.getInt(entry + valueOffset);
            System.out.println(name + " = " + value);
            entry += arrayStride;
        }
    }

    private static Map<String, Set<Field>> readVmStructs() {
        long entry = Utils.find0("gHotSpotVMStructs");
        long typeNameOffset = Utils.find0("gHotSpotVMStructEntryTypeNameOffset");
        long fieldNameOffset = Utils.find0("gHotSpotVMStructEntryFieldNameOffset");
        long typeStringOffset = Utils.find0("gHotSpotVMStructEntryTypeStringOffset");
        long isStaticOffset = Utils.find0("gHotSpotVMStructEntryIsStaticOffset");
        long offsetOffset = Utils.find0("gHotSpotVMStructEntryOffsetOffset");
        long addressOffset = Utils.find0("gHotSpotVMStructEntryAddressOffset");
        long arrayStride = Utils.find0("gHotSpotVMStructEntryArrayStride");
        Map<String, Set<Field>> structs = new HashMap();

        while(true) {
            String typeName = getStringRef(entry + typeNameOffset);
            String fieldName = getStringRef(entry + fieldNameOffset);
            if (fieldName == null) {
                return structs;
            }

            String typeString = getStringRef(entry + typeStringOffset);
            boolean isStatic = Utils.UNSAFE.getInt(entry + isStaticOffset) != 0;
            long offset = Utils.UNSAFE.getLong(entry + (isStatic ? addressOffset : offsetOffset));
            Set<Field> fields = (Set)structs.computeIfAbsent(typeName, (k) -> new TreeSet());
            System.out.println("fieldName: " + fieldName + " typeString: " + typeString + " offset: " + offset + " isStatic: " + isStatic);
            entry += arrayStride;
        }
    }

    public static String getString(long addr) {
        if (addr == 0L) {
            return null;
        } else {
            char[] chars = new char[40];

            int offset;
            byte b;
            for(offset = 0; (b = Utils.UNSAFE.getByte(addr + (long)offset)) != 0; chars[offset++] = (char)b) {
                if (offset >= chars.length) {
                    chars = Arrays.copyOf(chars, offset * 2);
                }
            }

            return new String(chars, 0, offset);
        }
    }

    public static String getStringRef(long addr) {
        return getString(Utils.UNSAFE.getAddress(addr));
    }
}