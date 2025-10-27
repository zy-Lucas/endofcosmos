package net.endofcosmos.sword;

import net.endofcosmos.sword.core.EmptyTransformer;
import net.endofcosmos.sword.natives.Native;
import net.endofcosmos.sword.util.JavassistUtil;
import net.endofcosmos.sword.util.TestImpl;
import net.endofcosmos.sword.util.Utils;
import net.endofcosmos.sword.util.music.LrcDisplayer;
import net.endofcosmos.sword.util.music.LrcParser;
import net.endofcosmos.sword.util.music.LrcWindow;

import javax.sound.sampled.*;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Throwable {
        //System.out.println(JavassistUtil.emptyImpl(TestImpl.class, "net.endofcosmos.sword.util.a").getExecutor());
//        Utils.createHiddenThread(() -> {
//            try {
//                TreeMap<Integer, List<String>> lrc = LrcParser.parse(
//                        new FileInputStream(
//                                Utils.copyFileFromJar("/assets/endofcosmos/sound/Emily Bindiger - everytime you kissed me.lrc")
//                        )
//                );
//
//                AudioInputStream ais = AudioSystem.getAudioInputStream(
//                        Utils.copyFileFromJar("/assets/endofcosmos/sound/Emily Bindiger - everytime you kissed me.wav"));
//
//                AudioFormat format = ais.getFormat();
//                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
//
//                try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
//                    line.open(format);
//                    line.start();
//
//                    long startTime = System.currentTimeMillis();
//
//                    // 歌词窗口
//                    LrcWindow window = new LrcWindow();
//
//                    Thread lrcThread = new Thread(new LrcDisplayer(lrc, startTime, window));
//                    lrcThread.setDaemon(true);
//                    lrcThread.start();
//
//                    byte[] buf = new byte[4096];
//                    int bytesRead;
//                    while ((bytesRead = ais.read(buf)) != -1) {
//                        line.write(buf, 0, bytesRead);
//                    }
//
//                    line.drain();
//                    lrcThread.interrupt();
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }, "");
//        readVmIntConstants();
//        readVmLongConstants();
//        readVmTypes(readVmStructs());
//        readVmCIAddresses();
//        readVmCIIntConstants();
//        readVmCILongConstants();
//        readVmCITypes(readVmCIStructs());
//        System.out.println(ProcessHandle.current().pid());
//        for (;;) {}
//        long addr = (long) Utils.find.invoke(native_library_impl_o, "JVM_DefineClass");
//        System.out.println("JVM_DefineClass: 0x" + Long.toHexString(addr));
//
//        final int BL_MASK   = 0xFC000000;
//        final int BL_PATTERN= 0x94000000;
//
//        final int B_MASK    = 0xFC000000;   // 31..26
//        final int B_PATTERN = 0x14000000;   // 0b000101 << 26
//
//        int blCount = 0;
//        long target = 0;                 // 第 5 条 BL 的跳转目标
//        outer:
//        for (int i = 0; i < 512; i++) {
//            long pc = addr + i * 4;
//            int ins = Utils.UNSAFE.getInt(pc);
//            if ((ins & BL_MASK) == BL_PATTERN) {
//                blCount++;
//                if (blCount == 5) {      // 第 5 条
//                    int imm26 = (ins & 0x03FFFFFF) << 2;
//                    if ((imm26 & 0x08000000) != 0) imm26 |= 0xF0000000;
//                    target = pc + imm26;
//                    System.out.printf("5th BL = 0x%08x  target=0x%x%n", ins, target);
//                    break outer;
//                }
//            }
//        }
//        if (blCount < 5)
//            throw new IllegalStateException("5th BL not found");
//        System.out.println(Long.toHexString(Native.lookupInSelf("_ZL23jvm_define_class_commonPKcP8_jobjectPKaiS2_S0_P10JavaThread")));
//
//        blCount = 0;
//        long target9 = 0;
//        outer2:
//        for (int i = 0; i < 512; i++) {
//            long pc = target + i * 4;
//            int ins = Utils.UNSAFE.getInt(pc);
//            if ((ins & BL_MASK) == BL_PATTERN) {
//                blCount++;
//                if (blCount == 9) {      // 第 9 条
//                    int imm26 = (ins & 0x03FFFFFF) << 2;
//                    if ((imm26 & 0x08000000) != 0) imm26 |= 0xF0000000;
//                    target9 = pc + imm26;
//                    System.out.printf("9th BL = 0x%08x  target=0x%x%n", ins, target9);
//                    break outer2;
//                }
//            }
//        }
//        if (blCount < 9)
//            throw new IllegalStateException("9th BL not found in target function");
//
//        System.out.println(Long.toHexString(Native.lookupInSelf("_ZN16SystemDictionary19resolve_from_streamEP15ClassFileStreamP6Symbol6HandleRK13ClassLoadInfoP10JavaThread")));
//
//        int bCount = 0;
//        long targetB2 = 0;
//        outer3:
//        for (int i = 0; i < 512; i++) {
//            long pc = target9 + i * 4;
//            int ins = Utils.UNSAFE.getInt(pc);
//            if ((ins & B_MASK) == B_PATTERN) {   // 只认无条件 B
//                bCount++;
//                if (bCount == 2) {               // 第 2 条 B
//                    int imm26 = (ins & 0x03FFFFFF) << 2;
//                    if ((imm26 & 0x08000000) != 0) imm26 |= 0xF0000000; // 符号扩展
//                    targetB2 = pc + imm26;
//                    System.out.printf("2nd B = 0x%08x  target=0x%x%n", ins, targetB2);
//                    break outer3;
//                }
//            }
//        }
//        if (bCount < 2)
//            throw new IllegalStateException("2nd B not found in target9 function");
//
//        System.out.println(Long.toHexString(Native.lookupInSelf("_ZN16SystemDictionary25resolve_class_from_streamEP15ClassFileStreamP6Symbol6HandleRK13ClassLoadInfoP10JavaThread")));
//
//        // 起始地址
//        long startPc = targetB2;          // 你自己之前算好的基地址
//        long len   = 512;          // 512 KB
//        long endPc = startPc + len;
//
//        for (long pc = startPc; pc < endPc; pc += 4) {
//            int ins = Utils.UNSAFE.getInt(pc);
//
//            // 格式化：地址 + 指令
//            System.out.printf("%08x", ins);
//
//            // 每行打印 4 条指令，方便肉眼对齐
//            if (((pc - startPc) / 4 + 1) % 4 == 0) {
//                System.out.println();
//            } else {
//                System.out.print("  ");
//            }
//        }
//
//        System.out.println(Long.toHexString(Native.lookupInSelf("_ZN12KlassFactory18create_from_streamEP15ClassFileStreamP6SymbolP15ClassLoaderDataRK13ClassLoadInfoP10JavaThread")));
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
            System.out.println("name: " + name + " value: " + value);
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

    private static Map<String, Set<Field>> readVmCIStructs() {
        long entry = Utils.find0("jvmciHotSpotVMStructs");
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

    private static void readVmTypes(Map<String, Set<Field>> structs) {
        long entry = Utils.find0("gHotSpotVMTypes");
        long typeNameOffset = Utils.find0("gHotSpotVMTypeEntryTypeNameOffset");
        long superclassNameOffset = Utils.find0("gHotSpotVMTypeEntrySuperclassNameOffset");
        long isOopTypeOffset = Utils.find0("gHotSpotVMTypeEntryIsOopTypeOffset");
        long isIntegerTypeOffset = Utils.find0("gHotSpotVMTypeEntryIsIntegerTypeOffset");
        long isUnsignedOffset = Utils.find0("gHotSpotVMTypeEntryIsUnsignedOffset");
        long sizeOffset = Utils.find0("gHotSpotVMTypeEntrySizeOffset");
        long arrayStride = Utils.find0("gHotSpotVMTypeEntryArrayStride");

        while(true) {
            String typeName = getStringRef(entry + typeNameOffset);
            if (typeName == null) {
                return;
            }

            String superclassName = getStringRef(entry + superclassNameOffset);
            boolean isOop = Utils.UNSAFE.getInt(entry + isOopTypeOffset) != 0;
            boolean isInt = Utils.UNSAFE.getInt(entry + isIntegerTypeOffset) != 0;
            boolean isUnsigned = Utils.UNSAFE.getInt(entry + isUnsignedOffset) != 0;
            int size = Utils.UNSAFE.getInt(entry + sizeOffset);
            Set<Field> fields = (Set)structs.get(typeName);
            System.out.println("typeName: " + typeName + " superclassName: " + superclassName + " size: " + size + " isOop: " + isOop + " isInt: " + isInt + " isUnsigned: " + isUnsigned + " fields: " + fields);
            entry += arrayStride;
        }
    }

    private static void readVmCITypes(Map<String, Set<Field>> structs) {
        long entry = Utils.find0("jvmciHotSpotVMTypes");
        long typeNameOffset = Utils.find0("gHotSpotVMTypeEntryTypeNameOffset");
        long superclassNameOffset = Utils.find0("gHotSpotVMTypeEntrySuperclassNameOffset");
        long isOopTypeOffset = Utils.find0("gHotSpotVMTypeEntryIsOopTypeOffset");
        long isIntegerTypeOffset = Utils.find0("gHotSpotVMTypeEntryIsIntegerTypeOffset");
        long isUnsignedOffset = Utils.find0("gHotSpotVMTypeEntryIsUnsignedOffset");
        long sizeOffset = Utils.find0("gHotSpotVMTypeEntrySizeOffset");
        long arrayStride = Utils.find0("gHotSpotVMTypeEntryArrayStride");

        while(true) {
            String typeName = getStringRef(entry + typeNameOffset);
            if (typeName == null) {
                return;
            }

            String superclassName = getStringRef(entry + superclassNameOffset);
            boolean isOop = Utils.UNSAFE.getInt(entry + isOopTypeOffset) != 0;
            boolean isInt = Utils.UNSAFE.getInt(entry + isIntegerTypeOffset) != 0;
            boolean isUnsigned = Utils.UNSAFE.getInt(entry + isUnsignedOffset) != 0;
            int size = Utils.UNSAFE.getInt(entry + sizeOffset);
            Set<Field> fields = (Set)structs.get(typeName);
            System.out.println("typeName: " + typeName + " superclassName: " + superclassName + " size: " + size + " isOop: " + isOop + " isInt: " + isInt + " isUnsigned: " + isUnsigned + " fields: " + fields);
            entry += arrayStride;
        }
    }

    private static void readVmLongConstants() {
        long entry = Utils.find0("gHotSpotVMLongConstants");
        long nameOffset = Utils.find0("gHotSpotVMLongConstantEntryNameOffset");
        long valueOffset = Utils.find0("gHotSpotVMLongConstantEntryValueOffset");
        long arrayStride = Utils.find0("gHotSpotVMLongConstantEntryArrayStride");

        while(true) {
            String name = getStringRef(entry + nameOffset);
            if (name == null) {
                return;
            }

            long value = Utils.UNSAFE.getLong(entry + valueOffset);
            System.out.println("name: " + name + " value: " + value);
            entry += arrayStride;
        }
    }

    private static void readVmCIAddresses() {
        long entry = Utils.find0("jvmciHotSpotVMAddresses");
        long nameOffset = 0L;
        long valueOffset = (long)8;
        long arrayStride = 2L * (long)8;

        while(true) {
            String name = getStringRef(entry + nameOffset);
            if (name == null) {
                return;
            }

            long value = Utils.UNSAFE.getAddress(entry + valueOffset);
            System.out.println("name: " + name + " value: " + value);

            entry += arrayStride;
        }
    }

    private static void readVmCIIntConstants() {
        long entry = Utils.find0("jvmciHotSpotVMIntConstants");
        long nameOffset = Utils.find0("gHotSpotVMIntConstantEntryNameOffset");
        long valueOffset = Utils.find0("gHotSpotVMIntConstantEntryValueOffset");
        long arrayStride = Utils.find0("gHotSpotVMIntConstantEntryArrayStride");

        while(true) {
            String name = getStringRef(entry + nameOffset);
            if (name == null) {
                return;
            }

            int value = Utils.UNSAFE.getInt(entry + valueOffset);
            System.out.println("name: " + name + " value: " + value);

            entry += arrayStride;
        }
    }

    private static void readVmCILongConstants() {
        long entry = Utils.find0("jvmciHotSpotVMLongConstants");
        long nameOffset = Utils.find0("gHotSpotVMLongConstantEntryNameOffset");
        long valueOffset = Utils.find0("gHotSpotVMLongConstantEntryValueOffset");
        long arrayStride = Utils.find0("gHotSpotVMLongConstantEntryArrayStride");

        while(true) {
            String name = getStringRef(entry + nameOffset);
            if (name == null) {
                return;
            }

            long value = Utils.UNSAFE.getLong(entry + valueOffset);
            System.out.println("name: " + name + " value: " + value);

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

    public static void victim() {
        System.out.println("[Java] victim(): 原始实现");
    }

    public static void target() {
        System.out.println("[Java] target(): 钩子函数被执行！");
    }
}