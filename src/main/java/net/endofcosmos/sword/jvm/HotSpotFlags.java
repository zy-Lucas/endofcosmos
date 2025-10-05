package net.endofcosmos.sword.jvm;

public final class HotSpotFlags {

    private HotSpotFlags() {}

    private HotSpotFlags(int flagss) {
        flags = flagss;
    }
    // flags actually put in .class file
    public static final int JVM_ACC_WRITTEN_FLAGS           = 0x00007FFF;

    // Method* flags
    public static final int JVM_ACC_MONITOR_MATCH           = 0x10000000;
    public static final int JVM_ACC_HAS_MONITOR_BYTECODES   = 0x20000000;
    public static final int JVM_ACC_HAS_LOOPS               = 0x40000000;
    public static final int JVM_ACC_LOOPS_FLAG_INIT         = 0x80000000;
    public static final int JVM_ACC_QUEUED                  = 0x01000000;
    public static final int JVM_ACC_NOT_C2_COMPILABLE       = 0x02000000;
    public static final int JVM_ACC_NOT_C1_COMPILABLE       = 0x04000000;
    public static final int JVM_ACC_NOT_C2_OSR_COMPILABLE   = 0x08000000;
    public static final int JVM_ACC_HAS_LINE_NUMBER_TABLE   = 0x00100000;
    public static final int JVM_ACC_HAS_CHECKED_EXCEPTIONS  = 0x00400000;
    public static final int JVM_ACC_HAS_JSRS                = 0x00800000;
    public static final int JVM_ACC_IS_OLD                  = 0x00010000;
    public static final int JVM_ACC_IS_OBSOLETE             = 0x00020000;
    public static final int JVM_ACC_IS_PREFIXED_NATIVE      = 0x00040000;
    public static final int JVM_ACC_ON_STACK                = 0x00080000;
    public static final int JVM_ACC_IS_DELETED              = 0x00008000;

    // Klass* flags
    public static final int JVM_ACC_HAS_MIRANDA_METHODS     = 0x10000000;
    public static final int JVM_ACC_HAS_VANILLA_CONSTRUCTOR = 0x20000000;
    public static final int JVM_ACC_HAS_FINALIZER           = 0x40000000;
    public static final int JVM_ACC_IS_CLONEABLE_FAST       = 0x80000000;
    public static final int JVM_ACC_HAS_FINAL_METHOD        = 0x01000000;
    public static final int JVM_ACC_IS_SHARED_CLASS         = 0x02000000;
    public static final int JVM_ACC_IS_HIDDEN_CLASS         = 0x04000000;
    public static final int JVM_ACC_IS_VALUE_BASED_CLASS    = 0x08000000;
    public static final int JVM_ACC_IS_BEING_REDEFINED      = 0x00100000;

    // Klass* and Method* flags
    public static final int JVM_ACC_HAS_LOCAL_VARIABLE_TABLE = 0x00200000;

    public static final int JVM_ACC_PROMOTED_FLAGS          = 0x00200000;

    // field flags (low 16 bits)
    public static final int JVM_ACC_FIELD_ACCESS_WATCHED            = 0x00002000;
    public static final int JVM_ACC_FIELD_MODIFICATION_WATCHED      = 0x00008000;
    public static final int JVM_ACC_FIELD_INTERNAL                  = 0x00000400;
    public static final int JVM_ACC_FIELD_STABLE                    = 0x00000020;
    public static final int JVM_ACC_FIELD_INITIALIZED_FINAL_UPDATE  = 0x00000100;
    public static final int JVM_ACC_FIELD_HAS_GENERIC_SIGNATURE     = 0x00000800;

    public static final int JVM_ACC_FIELD_INTERNAL_FLAGS =
            JVM_ACC_FIELD_ACCESS_WATCHED |
                    JVM_ACC_FIELD_MODIFICATION_WATCHED |
                    JVM_ACC_FIELD_INTERNAL |
                    JVM_ACC_FIELD_STABLE |
                    JVM_ACC_FIELD_HAS_GENERIC_SIGNATURE;

    private volatile int flags;

    public static HotSpotFlags of(int flags) {
        return new HotSpotFlags(flags);
    }

    public int asInt()     { return flags; }
    public short asShort() { return (short) flags; }

    public boolean isMonitorMatching()          { return (flags & JVM_ACC_MONITOR_MATCH) != 0; }
    public boolean hasMonitorBytecodes()        { return (flags & JVM_ACC_HAS_MONITOR_BYTECODES) != 0; }
    public boolean hasLoops()                   { return (flags & JVM_ACC_HAS_LOOPS) != 0; }
    public boolean loopsFlagInit()              { return (flags & JVM_ACC_LOOPS_FLAG_INIT) != 0; }
    public boolean queuedForCompilation()       { return (flags & JVM_ACC_QUEUED) != 0; }
    public boolean isNotC1Compilable()          { return (flags & JVM_ACC_NOT_C1_COMPILABLE) != 0; }
    public boolean isNotC2Compilable()          { return (flags & JVM_ACC_NOT_C2_COMPILABLE) != 0; }
    public boolean isNotC2OsrCompilable()       { return (flags & JVM_ACC_NOT_C2_OSR_COMPILABLE) != 0; }
    public boolean hasLineNumberTable()         { return (flags & JVM_ACC_HAS_LINE_NUMBER_TABLE) != 0; }
    public boolean hasCheckedExceptions()       { return (flags & JVM_ACC_HAS_CHECKED_EXCEPTIONS) != 0; }
    public boolean hasJsrs()                    { return (flags & JVM_ACC_HAS_JSRS) != 0; }
    public boolean isOld()                      { return (flags & JVM_ACC_IS_OLD) != 0; }
    public boolean isObsolete()                 { return (flags & JVM_ACC_IS_OBSOLETE) != 0; }
    public boolean isDeleted()                  { return (flags & JVM_ACC_IS_DELETED) != 0; }
    public boolean isPrefixedNative()           { return (flags & JVM_ACC_IS_PREFIXED_NATIVE) != 0; }

    public boolean hasMirandaMethods()          { return (flags & JVM_ACC_HAS_MIRANDA_METHODS) != 0; }
    public boolean hasVanillaConstructor()      { return (flags & JVM_ACC_HAS_VANILLA_CONSTRUCTOR) != 0; }
    public boolean hasFinalizer()               { return (flags & JVM_ACC_HAS_FINALIZER) != 0; }
    public boolean hasFinalMethod()             { return (flags & JVM_ACC_HAS_FINAL_METHOD) != 0; }
    public boolean isCloneableFast()            { return (flags & JVM_ACC_IS_CLONEABLE_FAST) != 0; }
    public boolean isSharedClass()              { return (flags & JVM_ACC_IS_SHARED_CLASS) != 0; }
    public boolean isHiddenClass()              { return (flags & JVM_ACC_IS_HIDDEN_CLASS) != 0; }
    public boolean isValueBasedClass()          { return (flags & JVM_ACC_IS_VALUE_BASED_CLASS) != 0; }
    public boolean isBeingRedefined()           { return (flags & JVM_ACC_IS_BEING_REDEFINED) != 0; }

    public boolean hasLocalVariableTable()      { return (flags & JVM_ACC_HAS_LOCAL_VARIABLE_TABLE) != 0; }

    public boolean isFieldAccessWatched()       { return (flags & JVM_ACC_FIELD_ACCESS_WATCHED) != 0; }
    public boolean isFieldModificationWatched() { return (flags & JVM_ACC_FIELD_MODIFICATION_WATCHED) != 0; }
    public boolean hasFieldInitializedFinalUpdate() { return (flags & JVM_ACC_FIELD_INITIALIZED_FINAL_UPDATE) != 0; }
    public boolean onStack()                    { return (flags & JVM_ACC_ON_STACK) != 0; }
    public boolean isInternal()                 { return (flags & JVM_ACC_FIELD_INTERNAL) != 0; }
    public boolean isStable()                   { return (flags & JVM_ACC_FIELD_STABLE) != 0; }
    public boolean fieldHasGenericSignature()   { return (flags & JVM_ACC_FIELD_HAS_GENERIC_SIGNATURE) != 0; }

    public synchronized void setBits(int bits)   { flags |= bits; }
    public synchronized void clearBits(int bits) { flags &= ~bits; }

    public int getWrittenFlags()                 { return flags & JVM_ACC_WRITTEN_FLAGS; }
    public void addPromotedFlags(int flags1)     { flags |= (flags1 & JVM_ACC_PROMOTED_FLAGS); }
}
