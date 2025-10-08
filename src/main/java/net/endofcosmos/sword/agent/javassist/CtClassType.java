/*
 * Javassist, a Java-bytecode translator toolkit.
 * Copyright (C) 1999- Shigeru Chiba. All Rights Reserved.
 *
 * The contents of this file are subject to the Mozilla Public License Version
 * 1.1 (the "License"); you may not use this file except in compliance with
 * the License.  Alternatively, the contents of this file may be used under
 * the terms of the GNU Lesser General Public License Version 2.1 or later,
 * or the Apache License Version 2.0.
 *
 * Software distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 * for the specific language governing rights and limitations under the
 * License.
 */

package net.endofcosmos.sword.agent.javassist;

import net.endofcosmos.sword.agent.javassist.bytecode.*;
import net.endofcosmos.sword.agent.javassist.bytecode.annotation.Annotation;
import net.endofcosmos.sword.agent.javassist.compiler.AccessorMaker;
import net.endofcosmos.sword.agent.javassist.compiler.CompileError;
import net.endofcosmos.sword.agent.javassist.compiler.Javac;
import net.endofcosmos.sword.agent.javassist.expr.ExprEditor;

import java.io.*;
import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.util.*;

/**
 * Class<?> types.
 */
class CtClassType extends net.endofcosmos.sword.agent.javassist.CtClass {
    net.endofcosmos.sword.agent.javassist.ClassPool classPool;
    boolean wasChanged;
    private boolean wasFrozen;
    boolean wasPruned;
    boolean gcConstPool;    // if true, the constant pool entries will be garbage collected. 
    ClassFile classfile;
    byte[] rawClassfile;    // backup storage

    private Reference<net.endofcosmos.sword.agent.javassist.CtMember.Cache> memberCache;
    private AccessorMaker accessors;

    private FieldInitLink fieldInitializers;
    private Map<net.endofcosmos.sword.agent.javassist.CtMethod,String> hiddenMethods;    // must be synchronous
    private int uniqueNumberSeed;

    private boolean doPruning = net.endofcosmos.sword.agent.javassist.ClassPool.doPruning;
    private int getCount;
    private static final int GET_THRESHOLD = 2;     // see compress()

    CtClassType(String name, net.endofcosmos.sword.agent.javassist.ClassPool cp) {
        super(name);
        classPool = cp;
        wasChanged = wasFrozen = wasPruned = gcConstPool = false;
        classfile = null;
        rawClassfile = null;
        memberCache = null;
        accessors = null;
        fieldInitializers = null;
        hiddenMethods = null;
        uniqueNumberSeed = 0;
        getCount = 0;
    }

    CtClassType(InputStream ins, net.endofcosmos.sword.agent.javassist.ClassPool cp) throws IOException {
        this((String)null, cp);
        classfile = new ClassFile(new DataInputStream(ins));
        qualifiedName = classfile.getName();
    }

    CtClassType(ClassFile cf, net.endofcosmos.sword.agent.javassist.ClassPool cp) {
        this((String)null, cp);
        classfile = cf;
        qualifiedName = classfile.getName();
    }

    @Override
    protected void extendToString(StringBuilder buffer) {
        if (wasChanged)
            buffer.append("changed ");

        if (wasFrozen)
            buffer.append("frozen ");

        if (wasPruned)
            buffer.append("pruned ");

        buffer.append(net.endofcosmos.sword.agent.javassist.Modifier.toString(getModifiers()));
        buffer.append(" class ");
        buffer.append(getName());

        try {
            net.endofcosmos.sword.agent.javassist.CtClass ext = getSuperclass();
            if (ext != null) {
                String name = ext.getName();
                if (!name.equals("java.lang.Object"))
                    buffer.append(" extends ").append(ext.getName());
            }
        }
        catch (NotFoundException e) {
            buffer.append(" extends ??");
        }

        try {
            net.endofcosmos.sword.agent.javassist.CtClass[] intf = getInterfaces();
            if (intf.length > 0)
                buffer.append(" implements ");

            for (int i = 0; i < intf.length; ++i) {
                buffer.append(intf[i].getName());
                buffer.append(", ");
            }
        }
        catch (NotFoundException e) {
            buffer.append(" extends ??");
        }

        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        exToString(buffer, " fields=",
                memCache.fieldHead(), memCache.lastField());
        exToString(buffer, " constructors=",
                memCache.consHead(), memCache.lastCons());
        exToString(buffer, " methods=",
                   memCache.methodHead(), memCache.lastMethod());
    }

    private void exToString(StringBuilder buffer, String msg,
                            net.endofcosmos.sword.agent.javassist.CtMember head, net.endofcosmos.sword.agent.javassist.CtMember tail) {
        buffer.append(msg);
        while (head != tail) {
            head = head.next();
            buffer.append(head);
            buffer.append(", ");
        }
    }

    @Override
    public AccessorMaker getAccessorMaker() {
        if (accessors == null)
            accessors = new AccessorMaker(this);

        return accessors;
    }

    @Override
    public ClassFile getClassFile2() {
        return getClassFile3(true);
    }

    public ClassFile getClassFile3(boolean doCompress) {
        // quick path - no locking
        ClassFile cfile = classfile;
        if (cfile != null)
            return cfile;

        if (doCompress)
            classPool.compress();

        byte[] rcfile;
        synchronized (this) {
            // repeat under lock to make sure we get a consistent result (classfile might have been set by another thread)
            cfile = classfile;
            if (cfile != null)
                return cfile;

            rcfile = rawClassfile;
        }

        if (rcfile != null) {
            final ClassFile cf;
            try {
                cf = new ClassFile(new DataInputStream(new ByteArrayInputStream(rcfile)));
            }
            catch (IOException e) {
                throw new RuntimeException(e.toString(), e);
            }
            getCount = GET_THRESHOLD;
            synchronized (this) {
                rawClassfile = null;
                return setClassFile(cf);
            }
        }

        InputStream fin = null;
        try {
            fin = classPool.openClassfile(getName());
            if (fin == null)
                throw new NotFoundException(getName());

            fin = new BufferedInputStream(fin);
            ClassFile cf = new ClassFile(new DataInputStream(fin));
            if (!cf.getName().equals(qualifiedName))
                throw new RuntimeException("cannot find " + qualifiedName + ": " 
                        + cf.getName() + " found in "
                        + qualifiedName.replace('.', '/') + ".class");

            return setClassFile(cf);
        }
        catch (NotFoundException e) {
            throw new RuntimeException(e.toString(), e);
        }
        catch (IOException e) {
            throw new RuntimeException(e.toString(), e);
        }
        finally {
            if (fin != null)
                try {
                    fin.close();
                }
                catch (IOException e) {}
        }
    }

   /* Inherited from CtClass.  Called by get() in ClassPool.
    *
    * @see net.endofcosmos.sword.agent.javassist.CtClass#incGetCounter()
    * @see #toBytecode(DataOutputStream)
    */
    @Override
   final void incGetCounter() { ++getCount; }

   /**
    * Invoked from ClassPool#compress().
    * It releases the class files that have not been recently used
    * if they are unmodified. 
    */
    @Override
   void compress() {
       if (getCount < GET_THRESHOLD)
           if (!isModified() && net.endofcosmos.sword.agent.javassist.ClassPool.releaseUnmodifiedClassFile)
               removeClassFile();
           else if (isFrozen() && !wasPruned)
               saveClassFile();

       getCount = 0;
   }

   /**
     * Converts a ClassFile object into a byte array
     * for saving memory space.
     */
    private synchronized void saveClassFile() {
        /* getMembers() and removeClassFile() are also synchronized.
         */
        if (classfile == null || hasMemberCache() != null)
            return;

        ByteArrayOutputStream barray = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(barray);
        try {
            classfile.write(out);
            barray.close();
            rawClassfile = barray.toByteArray();
            classfile = null;
        }
        catch (IOException e) {}
    }

    private synchronized void removeClassFile() {
        if (classfile != null && !isModified() && hasMemberCache() == null)
            classfile = null;
    }

    /**
     * Updates {@code classfile} if it is null.
     */
    private synchronized ClassFile setClassFile(ClassFile cf) {
        if (classfile == null)
            classfile = cf;

        return classfile;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.ClassPool getClassPool() { return classPool; }

    void setClassPool(net.endofcosmos.sword.agent.javassist.ClassPool cp) { classPool = cp; }

    @Override
    public URL getURL() throws NotFoundException {
        URL url = classPool.find(getName());
        if (url == null)
            throw new NotFoundException(getName());
        return url;
    }

    @Override
    public boolean isModified() { return wasChanged; }

    @Override
    public boolean isFrozen() { return wasFrozen; }

    @Override
    public void freeze() { wasFrozen = true; }

    @Override
    void checkModify() throws RuntimeException {
        if (isFrozen()) {
            String msg = getName() + " class is frozen";
            if (wasPruned)
                msg += " and pruned";

            throw new RuntimeException(msg);
        }

        wasChanged = true;
    }

    @Override
    public void defrost() {
        checkPruned("defrost");
        wasFrozen = false;
    }

    @Override
    public boolean subtypeOf(net.endofcosmos.sword.agent.javassist.CtClass clazz) throws NotFoundException {
        int i;
        String cname = clazz.getName();
        if (this == clazz || getName().equals(cname))
            return true;

        ClassFile file = getClassFile2();
        String supername = file.getSuperclass();
        if (supername != null && supername.equals(cname))
            return true;

        String[] ifs = file.getInterfaces();
        int num = ifs.length;
        for (i = 0; i < num; ++i)
            if (ifs[i].equals(cname))
                return true;

        if (supername != null && classPool.get(supername).subtypeOf(clazz))
            return true;

        for (i = 0; i < num; ++i)
            if (classPool.get(ifs[i]).subtypeOf(clazz))
                return true;

        return false;
    }

    @Override
    public void setName(String name) throws RuntimeException {
        String oldname = getName();
        if (name.equals(oldname))
            return;

        // check this in advance although classNameChanged() below does.
        classPool.checkNotFrozen(name);
        ClassFile cf = getClassFile2();
        super.setName(name);
        cf.setName(name);
        nameReplaced();
        classPool.classNameChanged(oldname, this);
    }

    @Override
    public String getGenericSignature() {
        SignatureAttribute sa
            = (SignatureAttribute)getClassFile2().getAttribute(SignatureAttribute.tag);
        return sa == null ? null : sa.getSignature();
    }

    @Override
    public void setGenericSignature(String sig) {
        ClassFile cf = getClassFile();
        SignatureAttribute sa = new SignatureAttribute(cf.getConstPool(), sig);
        cf.addAttribute(sa);
    }

    @Override
    public void replaceClassName(ClassMap classnames)
        throws RuntimeException
    {
        String oldClassName = getName();
        String newClassName
            = classnames.get(Descriptor.toJvmName(oldClassName));
        if (newClassName != null) {
            newClassName = Descriptor.toJavaName(newClassName);
            // check this in advance although classNameChanged() below does.
            classPool.checkNotFrozen(newClassName);
        }

        super.replaceClassName(classnames);
        ClassFile cf = getClassFile2();
        cf.renameClass(classnames);
        nameReplaced();

        if (newClassName != null) {
            super.setName(newClassName);
            classPool.classNameChanged(oldClassName, this);
        }
    }

    @Override
    public void replaceClassName(String oldname, String newname)
        throws RuntimeException
    {
        String thisname = getName();
        if (thisname.equals(oldname))
            setName(newname);
        else {
            super.replaceClassName(oldname, newname);
            getClassFile2().renameClass(oldname, newname);
            nameReplaced();
        }
    }

    @Override
    public boolean isInterface() {
        return net.endofcosmos.sword.agent.javassist.Modifier.isInterface(getModifiers());
    }

    @Override
    public boolean isAnnotation() {
        return net.endofcosmos.sword.agent.javassist.Modifier.isAnnotation(getModifiers());
    }

    @Override
    public boolean isEnum() {
       return net.endofcosmos.sword.agent.javassist.Modifier.isEnum(getModifiers());
    }

    @Override
    public int getModifiers() {
        ClassFile cf = getClassFile2();
        int acc = cf.getAccessFlags();
        acc = AccessFlag.clear(acc, AccessFlag.SUPER);
        int inner = cf.getInnerAccessFlags();
        if (inner != -1) {
            if ((inner & AccessFlag.STATIC) != 0)
                acc |= AccessFlag.STATIC;
            if ((inner & AccessFlag.PUBLIC) != 0)
                acc |= AccessFlag.PUBLIC;
            else {
                acc &= ~AccessFlag.PUBLIC; //clear PUBLIC
                if ((inner & AccessFlag.PROTECTED) != 0)
                    acc |= AccessFlag.PROTECTED;
                else if ((inner & AccessFlag.PRIVATE) != 0)
                    acc |= AccessFlag.PRIVATE;
            }
        }
        return AccessFlag.toModifier(acc);
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtClass[] getNestedClasses() throws NotFoundException {
        ClassFile cf = getClassFile2();
        InnerClassesAttribute ica
            = (InnerClassesAttribute)cf.getAttribute(InnerClassesAttribute.tag);
        if (ica == null)
            return new net.endofcosmos.sword.agent.javassist.CtClass[0];

        String thisName = cf.getName() + "$";
        int n = ica.tableLength();
        List<net.endofcosmos.sword.agent.javassist.CtClass> list = new ArrayList<net.endofcosmos.sword.agent.javassist.CtClass>(n);
        for (int i = 0; i < n; i++) {
            String name = ica.innerClass(i);
            if (name != null)
                if (name.startsWith(thisName)) {
                    // if it is an immediate nested class
                    if (name.lastIndexOf('$') < thisName.length())
                        list.add(classPool.get(name));
                }
        }

        return list.toArray(new net.endofcosmos.sword.agent.javassist.CtClass[list.size()]);
    }

    @Override
    public void setModifiers(int mod) {
        checkModify();
        updateInnerEntry(mod, getName(), this, true);
        ClassFile cf = getClassFile2();
        cf.setAccessFlags(AccessFlag.of(mod & ~net.endofcosmos.sword.agent.javassist.Modifier.STATIC));
    }

    private static void updateInnerEntry(int newMod, String name, net.endofcosmos.sword.agent.javassist.CtClass clazz, boolean outer) {
        ClassFile cf = clazz.getClassFile2();
        InnerClassesAttribute ica
            = (InnerClassesAttribute)cf.getAttribute(InnerClassesAttribute.tag);
        if (ica != null) {
            // If the class is a static inner class, its modifier
            // does not contain the static bit.  Its inner class attribute
            // contains the static bit.
            int mod = newMod & ~net.endofcosmos.sword.agent.javassist.Modifier.STATIC;
            int i = ica.find(name);
            if (i >= 0) {
                int isStatic = ica.accessFlags(i) & AccessFlag.STATIC;
                if (isStatic != 0 || !net.endofcosmos.sword.agent.javassist.Modifier.isStatic(newMod)) {
                    clazz.checkModify();
                    ica.setAccessFlags(i, AccessFlag.of(mod) | isStatic);
                    String outName = ica.outerClass(i);
                    if (outName != null && outer)
                        try {
                            net.endofcosmos.sword.agent.javassist.CtClass parent = clazz.getClassPool().get(outName);
                            updateInnerEntry(mod, name, parent, false);
                        }
                        catch (NotFoundException e) {
                            throw new RuntimeException("cannot find the declaring class: "
                                                       + outName);
                        }

                    return;
                }
            }
        }

        if (net.endofcosmos.sword.agent.javassist.Modifier.isStatic(newMod))
            throw new RuntimeException("cannot change " + Descriptor.toJavaName(name)
                                       + " into a static class");
    }

    @Override
    public boolean hasAnnotation(String annotationName) {
        ClassFile cf = getClassFile2();
        AnnotationsAttribute ainfo = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.invisibleTag);
        AnnotationsAttribute ainfo2 = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.visibleTag);
        return hasAnnotationType(annotationName, getClassPool(), ainfo, ainfo2);
    }

    /**
     * @deprecated
     */
    @Deprecated
    static boolean hasAnnotationType(Class<?> clz, net.endofcosmos.sword.agent.javassist.ClassPool cp,
                                     AnnotationsAttribute a1,
                                     AnnotationsAttribute a2)
    {
        return hasAnnotationType(clz.getName(), cp, a1, a2);
    }

    static boolean hasAnnotationType(String annotationTypeName, net.endofcosmos.sword.agent.javassist.ClassPool cp,
                                     AnnotationsAttribute a1,
                                     AnnotationsAttribute a2)
    {
        Annotation[] anno1, anno2;

        if (a1 == null)
            anno1 = null;
        else
            anno1 = a1.getAnnotations();

        if (a2 == null)
            anno2 = null;
        else
            anno2 = a2.getAnnotations();

        if (anno1 != null)
            for (int i = 0; i < anno1.length; i++)
                if (anno1[i].getTypeName().equals(annotationTypeName))
                    return true;

        if (anno2 != null)
            for (int i = 0; i < anno2.length; i++)
                if (anno2[i].getTypeName().equals(annotationTypeName))
                    return true;

        return false;
    }

    @Override
    public Object getAnnotation(Class<?> clz) throws ClassNotFoundException {
        ClassFile cf = getClassFile2();
        AnnotationsAttribute ainfo = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.invisibleTag);  
        AnnotationsAttribute ainfo2 = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.visibleTag);  
        return getAnnotationType(clz, getClassPool(), ainfo, ainfo2);
    }

    static Object getAnnotationType(Class<?> clz, net.endofcosmos.sword.agent.javassist.ClassPool cp,
                                    AnnotationsAttribute a1, AnnotationsAttribute a2)
        throws ClassNotFoundException
    {
        Annotation[] anno1, anno2;

        if (a1 == null)
            anno1 = null;
        else
            anno1 = a1.getAnnotations();

        if (a2 == null)
            anno2 = null;
        else
            anno2 = a2.getAnnotations();

        String typeName = clz.getName();
        if (anno1 != null)
           for (int i = 0; i < anno1.length; i++)
              if (anno1[i].getTypeName().equals(typeName))
                  return toAnnoType(anno1[i], cp);

        if (anno2 != null)
           for (int i = 0; i < anno2.length; i++)
              if (anno2[i].getTypeName().equals(typeName))
                  return toAnnoType(anno2[i], cp);

        return null;
    }

    @Override
    public Object[] getAnnotations() throws ClassNotFoundException {
       return getAnnotations(false);
    }

    @Override
    public Object[] getAvailableAnnotations(){
       try {
           return getAnnotations(true);
       }
       catch (ClassNotFoundException e) {
           throw new RuntimeException("Unexpected exception ", e);
       }
    }

    private Object[] getAnnotations(boolean ignoreNotFound)
        throws ClassNotFoundException
    {
        ClassFile cf = getClassFile2();
        AnnotationsAttribute ainfo = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.invisibleTag);  
        AnnotationsAttribute ainfo2 = (AnnotationsAttribute)
                cf.getAttribute(AnnotationsAttribute.visibleTag);  
        return toAnnotationType(ignoreNotFound, getClassPool(), ainfo, ainfo2);
    }

    static Object[] toAnnotationType(boolean ignoreNotFound, net.endofcosmos.sword.agent.javassist.ClassPool cp,
                             AnnotationsAttribute a1, AnnotationsAttribute a2)
        throws ClassNotFoundException
    {
        Annotation[] anno1, anno2;
        int size1, size2;

        if (a1 == null) {
            anno1 = null;
            size1 = 0;
        }
        else {
            anno1 = a1.getAnnotations();
            size1 = anno1.length;
        }

        if (a2 == null) {
            anno2 = null;
            size2 = 0;
        }
        else {
            anno2 = a2.getAnnotations();
            size2 = anno2.length;
        }

        if (!ignoreNotFound){
           Object[] result = new Object[size1 + size2];
           for (int i = 0; i < size1; i++)
               result[i] = toAnnoType(anno1[i], cp);
   
           for (int j = 0; j < size2; j++)
               result[j + size1] = toAnnoType(anno2[j], cp);
   
           return result;
        }
       List<Object> annotations = new ArrayList<Object>();
       for (int i = 0 ; i < size1 ; i++)
          try{
             annotations.add(toAnnoType(anno1[i], cp));
          }
          catch(ClassNotFoundException e){}
       for (int j = 0; j < size2; j++)
          try{
             annotations.add(toAnnoType(anno2[j], cp));
          }
          catch(ClassNotFoundException e){}

       return annotations.toArray();
    }

    static Object[][] toAnnotationType(boolean ignoreNotFound, net.endofcosmos.sword.agent.javassist.ClassPool cp,
                                       ParameterAnnotationsAttribute a1,
                                       ParameterAnnotationsAttribute a2,
                                       MethodInfo minfo)
        throws ClassNotFoundException
    {
        int numParameters = 0;
        if (a1 != null) 
            numParameters = a1.numParameters();
        else if (a2 != null)
            numParameters = a2.numParameters();
        else
            numParameters = Descriptor.numOfParameters(minfo.getDescriptor());

        Object[][] result = new Object[numParameters][];
        for (int i = 0; i < numParameters; i++) {
            Annotation[] anno1, anno2;
            int size1, size2;

            if (a1 == null) {
                anno1 = null;
                size1 = 0;
            }
            else {
                anno1 = a1.getAnnotations()[i];
                size1 = anno1.length;
            }

            if (a2 == null) {
                anno2 = null;
                size2 = 0;
            }
            else {
                anno2 = a2.getAnnotations()[i];
                size2 = anno2.length;
            }

            if (!ignoreNotFound){
                result[i] = new Object[size1 + size2];
                for (int j = 0; j < size1; ++j)
                    result[i][j] = toAnnoType(anno1[j], cp);
   
                for (int j = 0; j < size2; ++j)
                    result[i][j + size1] = toAnnoType(anno2[j], cp);
            }
            else{
                List<Object> annotations = new ArrayList<Object>();
                for (int j = 0 ; j < size1 ; j++){
                    try{
                        annotations.add(toAnnoType(anno1[j], cp));
                    }
                    catch(ClassNotFoundException e){}
                }
                for (int j = 0; j < size2; j++){
                    try{
                        annotations.add(toAnnoType(anno2[j], cp));
                    }
                    catch(ClassNotFoundException e){}
                }

                result[i] = annotations.toArray();
            }
        }

        return result;
    }

    private static Object toAnnoType(Annotation anno, ClassPool cp)
        throws ClassNotFoundException
    {
        try {
            ClassLoader cl = cp.getClassLoader();
            return anno.toAnnotationType(cl, cp);
        }
        catch (ClassNotFoundException e) {
            ClassLoader cl2 = cp.getClass().getClassLoader();
            try {
                return anno.toAnnotationType(cl2, cp);
            }
            catch (ClassNotFoundException e2){
                try {
                    Class<?> clazz = cp.get(anno.getTypeName()).toClass();
                    return net.endofcosmos.sword.agent.javassist.bytecode.annotation.AnnotationImpl.make(
                                            clazz.getClassLoader(),
                                            clazz, cp, anno);
                }
                catch (Throwable e3) {
                    throw new ClassNotFoundException(anno.getTypeName());
                }
            }
        }
    }

    @Override
    public boolean subclassOf(net.endofcosmos.sword.agent.javassist.CtClass superclass) {
        if (superclass == null)
            return false;

        String superName = superclass.getName();
        net.endofcosmos.sword.agent.javassist.CtClass curr = this;
        try {
            while (curr != null) {
                if (curr.getName().equals(superName))
                    return true;

                curr = curr.getSuperclass();
            }
        }
        catch (Exception ignored) {}
        return false;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtClass getSuperclass() throws NotFoundException {
        String supername = getClassFile2().getSuperclass();
        if (supername == null)
            return null;
        return classPool.get(supername);
    }

    @Override
    public void setSuperclass(net.endofcosmos.sword.agent.javassist.CtClass clazz) throws CannotCompileException {
        checkModify();
        if (isInterface())
            addInterface(clazz);
        else
            getClassFile2().setSuperclass(clazz.getName());
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtClass[] getInterfaces() throws NotFoundException {
        String[] ifs = getClassFile2().getInterfaces();
        int num = ifs.length;
        net.endofcosmos.sword.agent.javassist.CtClass[] ifc = new net.endofcosmos.sword.agent.javassist.CtClass[num];
        for (int i = 0; i < num; ++i)
            ifc[i] = classPool.get(ifs[i]);

        return ifc;
    }

    @Override
    public void setInterfaces(net.endofcosmos.sword.agent.javassist.CtClass[] list) {
        checkModify();
        String[] ifs;
        if (list == null)
            ifs = new String[0];
        else {
            int num = list.length;
            ifs = new String[num];
            for (int i = 0; i < num; ++i)
                ifs[i] = list[i].getName();
        }

        getClassFile2().setInterfaces(ifs);
    }

    @Override
    public void addInterface(net.endofcosmos.sword.agent.javassist.CtClass anInterface) {
        checkModify();
        if (anInterface != null)
            getClassFile2().addInterface(anInterface.getName());
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtClass getDeclaringClass() throws NotFoundException {
        ClassFile cf = getClassFile2();
        InnerClassesAttribute ica = (InnerClassesAttribute)cf.getAttribute(
                                                InnerClassesAttribute.tag);
        if (ica == null)
            return null;

        String name = getName();
        int n = ica.tableLength();
        for (int i = 0; i < n; ++i)
            if (name.equals(ica.innerClass(i))) {
                String outName = ica.outerClass(i);
                if (outName != null)
                    return classPool.get(outName);
                
                // maybe anonymous or local class.
                EnclosingMethodAttribute ema
                    = (EnclosingMethodAttribute)cf.getAttribute(
                                                EnclosingMethodAttribute.tag);
                if (ema != null)
                    return classPool.get(ema.className());
                
            }

        return null;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtBehavior getEnclosingBehavior() throws NotFoundException
    {
        ClassFile cf = getClassFile2();
        EnclosingMethodAttribute ema
                = (EnclosingMethodAttribute)cf.getAttribute(
                                                EnclosingMethodAttribute.tag);
        if (ema == null)
            return null;
        net.endofcosmos.sword.agent.javassist.CtClass enc = classPool.get(ema.className());
        String name = ema.methodName();
        if (MethodInfo.nameInit.equals(name))
            return enc.getConstructor(ema.methodDescriptor());
        else if(MethodInfo.nameClinit.equals(name))
            return enc.getClassInitializer();
        else
            return enc.getMethod(name, ema.methodDescriptor());
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtClass makeNestedClass(String name, boolean isStatic)
    {
        if (!isStatic)
            throw new RuntimeException(
                        "sorry, only nested static class is supported");

        checkModify();
        net.endofcosmos.sword.agent.javassist.CtClass c = classPool.makeNestedClass(getName() + "$" + name);
        ClassFile cf = getClassFile2();
        ClassFile cf2 = c.getClassFile2();
        InnerClassesAttribute ica = (InnerClassesAttribute)cf.getAttribute(
                                                InnerClassesAttribute.tag);
        InnerClassesAttribute ica2 = new InnerClassesAttribute(cf2.getConstPool());
        int flags = (cf2.getAccessFlags() & ~AccessFlag.SUPER) | AccessFlag.STATIC;

        if (ica == null) {
            ica = new InnerClassesAttribute(cf.getConstPool());
            cf.addAttribute(ica);
        }

        ica.append(c.getName(), this.getName(), name, flags);
        ica2.append(c.getName(), this.getName(), name, flags);
        cf2.addAttribute(ica2);
        return c;
    }

    /* flush cached names.
     */
    private void nameReplaced() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache cache = hasMemberCache();
        if (cache != null) {
            net.endofcosmos.sword.agent.javassist.CtMember mth = cache.methodHead();
            net.endofcosmos.sword.agent.javassist.CtMember tail = cache.lastMethod();
            while (mth != tail) {
                mth = mth.next();
                mth.nameReplaced();
            }
        }
    }

    /**
     * Returns null if members are not cached.
     */
    protected net.endofcosmos.sword.agent.javassist.CtMember.Cache hasMemberCache() {
        if (memberCache != null)
            return memberCache.get();
        return null;
    }

    protected synchronized net.endofcosmos.sword.agent.javassist.CtMember.Cache getMembers() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache cache = null;
        if (memberCache == null
            || (cache = memberCache.get()) == null) {
            cache = new net.endofcosmos.sword.agent.javassist.CtMember.Cache(this);
            makeFieldCache(cache);
            makeBehaviorCache(cache);
            memberCache = new WeakReference<net.endofcosmos.sword.agent.javassist.CtMember.Cache>(cache);
        }

        return cache;
    }

    private void makeFieldCache(net.endofcosmos.sword.agent.javassist.CtMember.Cache cache) {
        List<FieldInfo> fields = getClassFile3(false).getFields();
        for (FieldInfo finfo:fields)
            cache.addField(new net.endofcosmos.sword.agent.javassist.CtField(finfo, this));
    }

    private void makeBehaviorCache(net.endofcosmos.sword.agent.javassist.CtMember.Cache cache) {
        List<MethodInfo> methods = getClassFile3(false).getMethods();
        for (MethodInfo minfo:methods)
            if (minfo.isMethod())
                cache.addMethod(new net.endofcosmos.sword.agent.javassist.CtMethod(minfo, this));
            else
                cache.addConstructor(new CtConstructor(minfo, this));
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtField[] getFields() {
        List<net.endofcosmos.sword.agent.javassist.CtMember> alist = new ArrayList<net.endofcosmos.sword.agent.javassist.CtMember>();
        getFields(alist, this);
        return alist.toArray(new net.endofcosmos.sword.agent.javassist.CtField[alist.size()]);
    }

    private static void getFields(List<net.endofcosmos.sword.agent.javassist.CtMember> alist, net.endofcosmos.sword.agent.javassist.CtClass cc) {
        if (cc == null)
            return;

        try {
            getFields(alist, cc.getSuperclass());
        }
        catch (NotFoundException e) {}

        try {
            net.endofcosmos.sword.agent.javassist.CtClass[] ifs = cc.getInterfaces();
            for (net.endofcosmos.sword.agent.javassist.CtClass ctc : ifs)
                getFields(alist, ctc);
        }
        catch (NotFoundException e) {}

        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = ((CtClassType)cc).getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember field = memCache.fieldHead();
        net.endofcosmos.sword.agent.javassist.CtMember tail = memCache.lastField();
        while (field != tail) {
            field = field.next();
            if (!net.endofcosmos.sword.agent.javassist.Modifier.isPrivate(field.getModifiers()))
                alist.add(field);
        }
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtField getField(String name, String desc) throws NotFoundException {
        net.endofcosmos.sword.agent.javassist.CtField f = getField2(name, desc);
        return checkGetField(f, name, desc);
    }

    private net.endofcosmos.sword.agent.javassist.CtField checkGetField(net.endofcosmos.sword.agent.javassist.CtField f, String name, String desc)
        throws NotFoundException
    {
        if (f == null) {
            String msg = "field: " + name;
            if (desc != null)
                msg += " type " + desc;

            throw new NotFoundException(msg + " in " + getName());
        }
        return f;
    }

    @Override
    net.endofcosmos.sword.agent.javassist.CtField getField2(String name, String desc) {
        net.endofcosmos.sword.agent.javassist.CtField df = getDeclaredField2(name, desc);
        if (df != null)
            return df;

        try {
            net.endofcosmos.sword.agent.javassist.CtClass[] ifs = getInterfaces();
            for (net.endofcosmos.sword.agent.javassist.CtClass ctc : ifs) {
                net.endofcosmos.sword.agent.javassist.CtField f = ctc.getField2(name, desc);
                if (f != null)
                    return f;
            }

            net.endofcosmos.sword.agent.javassist.CtClass s = getSuperclass();
            if (s != null)
                return s.getField2(name, desc);
        }
        catch (NotFoundException e) {}
        return null;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtField[] getDeclaredFields() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember field = memCache.fieldHead();
        net.endofcosmos.sword.agent.javassist.CtMember tail = memCache.lastField();
        int num = net.endofcosmos.sword.agent.javassist.CtMember.Cache.count(field, tail);
        net.endofcosmos.sword.agent.javassist.CtField[] cfs = new net.endofcosmos.sword.agent.javassist.CtField[num];
        int i = 0;
        while (field != tail) {
            field = field.next();
            cfs[i++] = (net.endofcosmos.sword.agent.javassist.CtField)field;
        }

        return cfs;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtField getDeclaredField(String name) throws NotFoundException {
        return getDeclaredField(name, null);
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtField getDeclaredField(String name, String desc) throws NotFoundException {
        net.endofcosmos.sword.agent.javassist.CtField f = getDeclaredField2(name, desc);
        return checkGetField(f, name, desc);
    }

    private net.endofcosmos.sword.agent.javassist.CtField getDeclaredField2(String name, String desc) {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember field = memCache.fieldHead();
        net.endofcosmos.sword.agent.javassist.CtMember tail = memCache.lastField();
        while (field != tail) {
            field = field.next();
            if (field.getName().equals(name)
                && (desc == null || desc.equals(field.getSignature())))
                return (net.endofcosmos.sword.agent.javassist.CtField)field;
        }

        return null;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtBehavior[] getDeclaredBehaviors() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember cons = memCache.consHead();
        net.endofcosmos.sword.agent.javassist.CtMember consTail = memCache.lastCons();
        int cnum = net.endofcosmos.sword.agent.javassist.CtMember.Cache.count(cons, consTail);
        net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
        net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();
        int mnum = net.endofcosmos.sword.agent.javassist.CtMember.Cache.count(mth, mthTail);

        net.endofcosmos.sword.agent.javassist.CtBehavior[] cb = new net.endofcosmos.sword.agent.javassist.CtBehavior[cnum + mnum];
        int i = 0;
        while (cons != consTail) {
            cons = cons.next();
            cb[i++] = (net.endofcosmos.sword.agent.javassist.CtBehavior)cons;
        }

        while (mth != mthTail) {
            mth = mth.next();
            cb[i++] = (CtBehavior)mth;
        }

        return cb;
    }

    @Override
    public CtConstructor[] getConstructors() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember cons = memCache.consHead();
        net.endofcosmos.sword.agent.javassist.CtMember consTail = memCache.lastCons();

        int n = 0;
        net.endofcosmos.sword.agent.javassist.CtMember mem = cons;
        while (mem != consTail) {
            mem = mem.next();
            if (isPubCons((CtConstructor)mem))
                n++;
        }

        CtConstructor[] result = new CtConstructor[n];
        int i = 0;
        mem = cons;
        while (mem != consTail) {
            mem = mem.next();
            CtConstructor cc = (CtConstructor)mem;
            if (isPubCons(cc))
                result[i++] = cc;
        }

        return result;
    }

    private static boolean isPubCons(CtConstructor cons) {
        return !net.endofcosmos.sword.agent.javassist.Modifier.isPrivate(cons.getModifiers())
                && cons.isConstructor();
    }

    @Override
    public CtConstructor getConstructor(String desc)
        throws NotFoundException
    {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember cons = memCache.consHead();
        net.endofcosmos.sword.agent.javassist.CtMember consTail = memCache.lastCons();

        while (cons != consTail) {
            cons = cons.next();
            CtConstructor cc = (CtConstructor)cons;
            if (cc.getMethodInfo2().getDescriptor().equals(desc)
                && cc.isConstructor())
                return cc;
        }

        return super.getConstructor(desc);
    }

    @Override
    public CtConstructor[] getDeclaredConstructors() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember cons = memCache.consHead();
        net.endofcosmos.sword.agent.javassist.CtMember consTail = memCache.lastCons();

        int n = 0;
        net.endofcosmos.sword.agent.javassist.CtMember mem = cons;
        while (mem != consTail) {
            mem = mem.next();
            CtConstructor cc = (CtConstructor)mem;
            if (cc.isConstructor())
                n++;
        }

        CtConstructor[] result = new CtConstructor[n];
        int i = 0;
        mem = cons;
        while (mem != consTail) {
            mem = mem.next();
            CtConstructor cc = (CtConstructor)mem;
            if (cc.isConstructor())
                result[i++] = cc;
        }

        return result;
    }

    @Override
    public CtConstructor getClassInitializer() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember cons = memCache.consHead();
        net.endofcosmos.sword.agent.javassist.CtMember consTail = memCache.lastCons();

        while (cons != consTail) {
            cons = cons.next();
            CtConstructor cc = (CtConstructor)cons;
            if (cc.isClassInitializer())
                return cc;
        }

        return null;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod[] getMethods() {
        Map<String, net.endofcosmos.sword.agent.javassist.CtMember> h = new HashMap<String, net.endofcosmos.sword.agent.javassist.CtMember>();
        getMethods0(h, this);
        return h.values().toArray(new net.endofcosmos.sword.agent.javassist.CtMethod[h.size()]);
    }

    private static void getMethods0(Map<String, net.endofcosmos.sword.agent.javassist.CtMember> h, net.endofcosmos.sword.agent.javassist.CtClass cc) {
        try {
            net.endofcosmos.sword.agent.javassist.CtClass[] ifs = cc.getInterfaces();
            for (net.endofcosmos.sword.agent.javassist.CtClass ctc : ifs)
                getMethods0(h, ctc);
        }
        catch (NotFoundException e) {}

        try {
            net.endofcosmos.sword.agent.javassist.CtClass s = cc.getSuperclass();
            if (s != null)
                getMethods0(h, s);
        }
        catch (NotFoundException e) {}

        if (cc instanceof CtClassType) {
            net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = ((CtClassType)cc).getMembers();
            net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
            net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();

            while (mth != mthTail) {
                mth = mth.next();
                if (!net.endofcosmos.sword.agent.javassist.Modifier.isPrivate(mth.getModifiers()))
                    h.put(((net.endofcosmos.sword.agent.javassist.CtMethod)mth).getStringRep(), mth);
            }
        }
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod getMethod(String name, String desc)
        throws NotFoundException
    {
        net.endofcosmos.sword.agent.javassist.CtMethod m = getMethod0(this, name, desc);
        if (m != null)
            return m;
        throw new NotFoundException(name + "(..) is not found in "
                                    + getName());
    }

    private static net.endofcosmos.sword.agent.javassist.CtMethod getMethod0(net.endofcosmos.sword.agent.javassist.CtClass cc,
                                                 String name, String desc) {
        if (cc instanceof CtClassType) {
            net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = ((CtClassType)cc).getMembers();
            net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
            net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();

            while (mth != mthTail) {
                mth = mth.next();
                if (mth.getName().equals(name)
                        && ((net.endofcosmos.sword.agent.javassist.CtMethod)mth).getMethodInfo2().getDescriptor().equals(desc))
                    return (net.endofcosmos.sword.agent.javassist.CtMethod)mth;
            }
        }

        try {
            net.endofcosmos.sword.agent.javassist.CtClass s = cc.getSuperclass();
            if (s != null) {
                net.endofcosmos.sword.agent.javassist.CtMethod m = getMethod0(s, name, desc);
                if (m != null)
                    return m;
            }
        }
        catch (NotFoundException e) {}

        try {
            net.endofcosmos.sword.agent.javassist.CtClass[] ifs = cc.getInterfaces();
            for (net.endofcosmos.sword.agent.javassist.CtClass ctc : ifs) {
                net.endofcosmos.sword.agent.javassist.CtMethod m = getMethod0(ctc, name, desc);
                if (m != null)
                    return m;
            }
        }
        catch (NotFoundException e) {}
        return null;
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod[] getDeclaredMethods() {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
        net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();
        List<net.endofcosmos.sword.agent.javassist.CtMember> methods = new ArrayList<net.endofcosmos.sword.agent.javassist.CtMember>();
        while (mth != mthTail) {
            mth = mth.next();
            methods.add(mth);
        }

        return methods.toArray(new net.endofcosmos.sword.agent.javassist.CtMethod[methods.size()]);
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod[] getDeclaredMethods(String name) throws NotFoundException {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
        net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();
        List<net.endofcosmos.sword.agent.javassist.CtMember> methods = new ArrayList<net.endofcosmos.sword.agent.javassist.CtMember>();
        while (mth != mthTail) {
            mth = mth.next();
            if (mth.getName().equals(name))
                methods.add(mth);
        }

        return methods.toArray(new net.endofcosmos.sword.agent.javassist.CtMethod[methods.size()]);
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod getDeclaredMethod(String name) throws NotFoundException {
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
        net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();
        while (mth != mthTail) {
            mth = mth.next();
            if (mth.getName().equals(name))
                return (net.endofcosmos.sword.agent.javassist.CtMethod)mth;
        }

        throw new NotFoundException(name + "(..) is not found in "
                                    + getName());
    }

    @Override
    public net.endofcosmos.sword.agent.javassist.CtMethod getDeclaredMethod(String name, net.endofcosmos.sword.agent.javassist.CtClass[] params)
        throws NotFoundException
    {
        String desc = Descriptor.ofParameters(params);
        net.endofcosmos.sword.agent.javassist.CtMember.Cache memCache = getMembers();
        net.endofcosmos.sword.agent.javassist.CtMember mth = memCache.methodHead();
        net.endofcosmos.sword.agent.javassist.CtMember mthTail = memCache.lastMethod();

        while (mth != mthTail) {
            mth = mth.next();
            if (mth.getName().equals(name)
                    && ((net.endofcosmos.sword.agent.javassist.CtMethod)mth).getMethodInfo2().getDescriptor().startsWith(desc))
                return (net.endofcosmos.sword.agent.javassist.CtMethod)mth;
        }

        throw new NotFoundException(name + "(..) is not found in "
                                    + getName());
    }

    @Override
    public void addField(net.endofcosmos.sword.agent.javassist.CtField f, String init)
        throws CannotCompileException
    {
        addField(f, net.endofcosmos.sword.agent.javassist.CtField.Initializer.byExpr(init));
    }

    @Override
    public void addField(net.endofcosmos.sword.agent.javassist.CtField f, net.endofcosmos.sword.agent.javassist.CtField.Initializer init)
        throws CannotCompileException
    {
        checkModify();
        if (f.getDeclaringClass() != this)
            throw new CannotCompileException("cannot add");

        if (init == null)
            init = f.getInit();

        if (init != null) {
            init.check(f.getSignature());
            int mod = f.getModifiers();
            if (net.endofcosmos.sword.agent.javassist.Modifier.isStatic(mod) && net.endofcosmos.sword.agent.javassist.Modifier.isFinal(mod))
                try {
                    ConstPool cp = getClassFile2().getConstPool();
                    int index = init.getConstantValue(cp, f.getType());
                    if (index != 0) {
                        f.getFieldInfo2().addAttribute(new ConstantAttribute(cp, index));
                        init = null;
                    }
                }
                catch (NotFoundException e) {}
        }

        getMembers().addField(f);
        getClassFile2().addField(f.getFieldInfo2());

        if (init != null) {
            FieldInitLink fil = new FieldInitLink(f, init);
            FieldInitLink link = fieldInitializers;
            if (link == null)
                fieldInitializers = fil;
            else {
                while (link.next != null)
                    link = link.next;

                link.next = fil;
            }
        }
    }

    @Override
    public void removeField(net.endofcosmos.sword.agent.javassist.CtField f) throws NotFoundException {
        checkModify();
        FieldInfo fi = f.getFieldInfo2();
        ClassFile cf = getClassFile2();
        if (cf.getFields().remove(fi)) {
            getMembers().remove(f);
            gcConstPool = true;
        }
        else
            throw new NotFoundException(f.toString());
    }

    @Override
    public CtConstructor makeClassInitializer()
        throws CannotCompileException
    {
        CtConstructor clinit = getClassInitializer();
        if (clinit != null)
            return clinit;

        checkModify();
        ClassFile cf = getClassFile2();
        Bytecode code = new Bytecode(cf.getConstPool(), 0, 0);
        modifyClassConstructor(cf, code, 0, 0);
        return getClassInitializer();
    }

    @Override
    public void addConstructor(CtConstructor c)
        throws CannotCompileException
    {
        checkModify();
        if (c.getDeclaringClass() != this)
            throw new CannotCompileException("cannot add");

        getMembers().addConstructor(c);
        getClassFile2().addMethod(c.getMethodInfo2());
    }

    @Override
    public void removeConstructor(CtConstructor m) throws NotFoundException {
        checkModify();
        MethodInfo mi = m.getMethodInfo2();
        ClassFile cf = getClassFile2();
        if (cf.getMethods().remove(mi)) {
            getMembers().remove(m);
            gcConstPool = true;
        }
        else
            throw new NotFoundException(m.toString());
    }

    @Override
    public void addMethod(net.endofcosmos.sword.agent.javassist.CtMethod m) throws CannotCompileException {
        checkModify();
        if (m.getDeclaringClass() != this)
            throw new CannotCompileException("bad declaring class");

        int mod = m.getModifiers();
        if ((getModifiers() & net.endofcosmos.sword.agent.javassist.Modifier.INTERFACE) != 0) {
            if (net.endofcosmos.sword.agent.javassist.Modifier.isProtected(mod) || net.endofcosmos.sword.agent.javassist.Modifier.isPrivate(mod))
                throw new CannotCompileException(
                        "an interface method must be public: " + m.toString());

            m.setModifiers(mod | net.endofcosmos.sword.agent.javassist.Modifier.PUBLIC);
        }

        getMembers().addMethod(m);
        getClassFile2().addMethod(m.getMethodInfo2());
        if ((mod & net.endofcosmos.sword.agent.javassist.Modifier.ABSTRACT) != 0)
            setModifiers(getModifiers() | net.endofcosmos.sword.agent.javassist.Modifier.ABSTRACT);
    }

    @Override
    public void removeMethod(net.endofcosmos.sword.agent.javassist.CtMethod m) throws NotFoundException
    {
        checkModify();
        MethodInfo mi = m.getMethodInfo2();
        ClassFile cf = getClassFile2();
        if (cf.getMethods().remove(mi)) {
            getMembers().remove(m);
            gcConstPool = true;
        }
        else
            throw new NotFoundException(m.toString());
    }

    @Override
    public byte[] getAttribute(String name)
    {
        AttributeInfo ai = getClassFile2().getAttribute(name);
        if (ai == null)
            return null;
        return ai.get();
    }

    @Override
    public void setAttribute(String name, byte[] data)
    {
        checkModify();
        ClassFile cf = getClassFile2();
        cf.addAttribute(new AttributeInfo(cf.getConstPool(), name, data));
    }

    @Override
    public void instrument(CodeConverter converter)
        throws CannotCompileException
    {
        checkModify();
        ClassFile cf = getClassFile2();
        ConstPool cp = cf.getConstPool();
        List<MethodInfo> methods = cf.getMethods();
        for (MethodInfo minfo: methods.toArray(new MethodInfo[methods.size()]))
            converter.doit(this, minfo, cp);
    }

    @Override
    public void instrument(ExprEditor editor)
        throws CannotCompileException
    {
        checkModify();
        ClassFile cf = getClassFile2();
        List<MethodInfo> methods = cf.getMethods();
        for (MethodInfo minfo: methods.toArray(new MethodInfo[methods.size()]))
            editor.doit(this, minfo);
    }

    /**
     * @see net.endofcosmos.sword.agent.javassist.CtClass#prune()
     * @see net.endofcosmos.sword.agent.javassist.CtClass#stopPruning(boolean)
     */
    @Override
    public void prune()
    {
        if (wasPruned)
            return;

        wasPruned = wasFrozen = true;
        getClassFile2().prune();
    }

    @Override
    public void rebuildClassFile() { gcConstPool = true; }

    @Override
    public void toBytecode(DataOutputStream out)
        throws CannotCompileException, IOException
    {
        try {
            if (isModified()) {
                checkPruned("toBytecode");
                ClassFile cf = getClassFile2();
                if (gcConstPool) {
                    cf.compact();
                    gcConstPool = false;
                }

                modifyClassConstructor(cf);
                modifyConstructors(cf);
                if (debugDump != null)
                    dumpClassFile(cf);

                cf.write(out);
                out.flush();
                fieldInitializers = null;
                if (doPruning) {
                    // to save memory
                    cf.prune();
                    wasPruned = true;
                }
            }
            else {
                classPool.writeClassfile(getName(), out);
                // to save memory
                // classfile = null;
            }

            getCount = 0;
            wasFrozen = true;
        }
        catch (NotFoundException e) {
            throw new CannotCompileException(e);
        }
        catch (IOException e) {
            throw new CannotCompileException(e);
        }
    }

    private void dumpClassFile(ClassFile cf) throws IOException
    {
        DataOutputStream dump = makeFileOutput(debugDump);
        try {
            cf.write(dump);
        }
        finally {
            dump.close();
        }
    }

    /* See also checkModified()
     */
    private void checkPruned(String method)
    {
        if (wasPruned)
            throw new RuntimeException(method + "(): " + getName()
                                       + " was pruned.");
    }

    @Override
    public boolean stopPruning(boolean stop)
    {
        boolean prev = !doPruning;
        doPruning = !stop;
        return prev;
    }

    private void modifyClassConstructor(ClassFile cf)
        throws CannotCompileException, NotFoundException
    {
        if (fieldInitializers == null)
            return;

        Bytecode code = new Bytecode(cf.getConstPool(), 0, 0);
        Javac jv = new Javac(code, this);
        int stacksize = 0;
        boolean doInit = false;
        for (FieldInitLink fi = fieldInitializers; fi != null; fi = fi.next) {
            net.endofcosmos.sword.agent.javassist.CtField f = fi.field;
            if (net.endofcosmos.sword.agent.javassist.Modifier.isStatic(f.getModifiers())) {
                doInit = true;
                int s = fi.init.compileIfStatic(f.getType(), f.getName(),
                                                code, jv);
                if (stacksize < s)
                    stacksize = s;
            }
        }

        if (doInit)    // need an initializer for static fileds.
            modifyClassConstructor(cf, code, stacksize, 0);
    }

    private void modifyClassConstructor(ClassFile cf, Bytecode code,
                                        int stacksize, int localsize)
        throws CannotCompileException
    {
        MethodInfo m = cf.getStaticInitializer();
        if (m == null) {
            code.add(Bytecode.RETURN);
            code.setMaxStack(stacksize);
            code.setMaxLocals(localsize);
            m = new MethodInfo(cf.getConstPool(), "<clinit>", "()V");
            m.setAccessFlags(AccessFlag.STATIC);
            m.setCodeAttribute(code.toCodeAttribute());
            cf.addMethod(m);
            CtMember.Cache cache = hasMemberCache();
            if (cache != null)
                cache.addConstructor(new CtConstructor(m, this));
        }
        else {
            CodeAttribute codeAttr = m.getCodeAttribute();
            if (codeAttr == null)
                throw new CannotCompileException("empty <clinit>");

            try {
                CodeIterator it = codeAttr.iterator();
                int pos = it.insertEx(code.get());
                it.insert(code.getExceptionTable(), pos);
                int maxstack = codeAttr.getMaxStack();
                if (maxstack < stacksize)
                    codeAttr.setMaxStack(stacksize);

                int maxlocals = codeAttr.getMaxLocals();
                if (maxlocals < localsize)
                    codeAttr.setMaxLocals(localsize);
            }
            catch (BadBytecode e) {
                throw new CannotCompileException(e);
            }
        }

        try {
            m.rebuildStackMapIf6(classPool, cf);
        }
        catch (BadBytecode e) {
            throw new CannotCompileException(e);
        }
    }

    private void modifyConstructors(ClassFile cf)
        throws CannotCompileException, NotFoundException
    {
        if (fieldInitializers == null)
            return;

        ConstPool cp = cf.getConstPool();
        List<MethodInfo> methods = cf.getMethods();
        for (MethodInfo minfo:methods) {
            if (minfo.isConstructor()) {
                CodeAttribute codeAttr = minfo.getCodeAttribute();
                if (codeAttr != null)
                    try {
                        Bytecode init = new Bytecode(cp, 0,
                                                codeAttr.getMaxLocals());
                        net.endofcosmos.sword.agent.javassist.CtClass[] params
                            = Descriptor.getParameterTypes(
                                                minfo.getDescriptor(),
                                                classPool);
                        int stacksize = makeFieldInitializer(init, params);
                        insertAuxInitializer(codeAttr, init, stacksize);
                        minfo.rebuildStackMapIf6(classPool, cf);
                    }
                    catch (BadBytecode e) {
                        throw new CannotCompileException(e);
                    }
            }
        }
    }

    private static void insertAuxInitializer(CodeAttribute codeAttr,
                                             Bytecode initializer,
                                             int stacksize)
        throws BadBytecode
    {
        CodeIterator it = codeAttr.iterator();
        int index = it.skipSuperConstructor();
        if (index < 0) {
            index = it.skipThisConstructor();
            if (index >= 0)
                return;         // this() is called.

            // Neither this() or super() is called.
        }

        int pos = it.insertEx(initializer.get());
        it.insert(initializer.getExceptionTable(), pos);
        int maxstack = codeAttr.getMaxStack();
        codeAttr.setMaxStack(maxstack + stacksize);
    }

    private int makeFieldInitializer(Bytecode code, net.endofcosmos.sword.agent.javassist.CtClass[] parameters)
        throws CannotCompileException, NotFoundException
    {
        int stacksize = 0;
        Javac jv = new Javac(code, this);
        try {
            jv.recordParams(parameters, false);
        }
        catch (CompileError e) {
            throw new CannotCompileException(e);
        }

        for (FieldInitLink fi = fieldInitializers; fi != null; fi = fi.next) {
            net.endofcosmos.sword.agent.javassist.CtField f = fi.field;
            if (!net.endofcosmos.sword.agent.javassist.Modifier.isStatic(f.getModifiers())) {
                int s = fi.init.compile(f.getType(), f.getName(), code,
                                        parameters, jv);
                if (stacksize < s)
                    stacksize = s;
            }
        }

        return stacksize;
    }

    // Methods used by CtNewWrappedMethod

    Map<net.endofcosmos.sword.agent.javassist.CtMethod,String> getHiddenMethods() {
        if (hiddenMethods == null)
            hiddenMethods = new Hashtable<CtMethod,String>();

        return hiddenMethods;
    }

    int getUniqueNumber() { return uniqueNumberSeed++; }

    @Override
    public String makeUniqueName(String prefix) {
        Map<Object,CtClassType> table = new HashMap<Object,CtClassType>();
        makeMemberList(table);
        Set<Object> keys = table.keySet();
        String[] methods = new String[keys.size()];
        keys.toArray(methods);

        if (notFindInArray(prefix, methods))
            return prefix;

        int i = 100;
        String name;
        do {
            if (i > 999)
                throw new RuntimeException("too many unique name");

            name = prefix + i++;
        } while (!notFindInArray(name, methods));
        return name;
    }

    private static boolean notFindInArray(String prefix, String[] values) {
        int len = values.length;
        for (int i = 0; i < len; i++)
            if (values[i].startsWith(prefix))
                return false;

        return true;
    }

    private void makeMemberList(Map<Object,CtClassType> table) {
        int mod = getModifiers();
        if (net.endofcosmos.sword.agent.javassist.Modifier.isAbstract(mod) || Modifier.isInterface(mod))
            try {
                net.endofcosmos.sword.agent.javassist.CtClass[] ifs = getInterfaces();
                for (net.endofcosmos.sword.agent.javassist.CtClass ic : ifs)
                    if (ic != null && ic instanceof CtClassType)
                        ((CtClassType)ic).makeMemberList(table);
            }
            catch (NotFoundException e) {}

        try {
            CtClass s = getSuperclass();
            if (s != null && s instanceof CtClassType)
                ((CtClassType)s).makeMemberList(table);
        }
        catch (NotFoundException e) {}

        List<MethodInfo> methods = getClassFile2().getMethods();
        for (MethodInfo minfo:methods)
            table.put(minfo.getName(), this);

        List<FieldInfo> fields = getClassFile2().getFields();
        for (FieldInfo finfo:fields) 
            table.put(finfo.getName(), this);
    }
}

class FieldInitLink {
    FieldInitLink next;
    net.endofcosmos.sword.agent.javassist.CtField field;
    net.endofcosmos.sword.agent.javassist.CtField.Initializer init;

    FieldInitLink(net.endofcosmos.sword.agent.javassist.CtField f, CtField.Initializer i) {
        next = null;
        field = f;
        init = i;
    }
}
