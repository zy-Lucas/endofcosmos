package net.endofcosmos.sword.util;

import net.endofcosmos.sword.agent.javassist.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.*;
import java.util.concurrent.Executor;

public class JavassistUtil {
    private static final ClassPool pool = ClassPool.getDefault();
    private static final MethodHandle lookupConstructor;

    static {
        try {
            lookupConstructor = Utils.getLookup().findConstructor(MethodHandles.Lookup.class, MethodType.methodType(void.class, Class.class));
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成一个基本的空壳类
     * @param lookupClass   传入的包名是什么就传入那个包下的类
     * @param fullClassName 包名+类名
     * @return 加载后的 Class 对象
     */
    public static Class<?> makeABaseClass(Class<?> lookupClass, String fullClassName) throws Exception {
        CtClass ct = pool.makeClass(fullClassName);
        try {
            return ct.toClass((MethodHandles.Lookup) lookupConstructor.invoke(lookupClass));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 动态生成并加载类
     * @param lookupClass    传入的包名是什么就传入那个包下的类
     * @param fullClassName  包名+类名
     * @param fields         字段列表，例如 Arrays.asList(new JavassistUtil.Field("public String name;"));
     * @param methods        方法列表，例如 Arrays.asList(new JavassistUtil.Method("public String getName(){return name;}"));
     * @param constructors   构造函数列表，可空；例如 Arrays.asList("public Example(String name,int age){this.name=name;this.age=age;}");
     * @return 加载后的 Class 对象
     */
    public static Class<?> buildClass(Class<?> lookupClass, String fullClassName, List<Field> fields, List<Method> methods, List<String> constructors) throws Exception {
        CtClass ct = pool.makeClass(fullClassName);

        for (Field f : fields) {
            ct.addField(CtField.make(f.src, ct));// 字段
        }

        if (constructors == null || constructors.isEmpty()) {
            ct.addConstructor(CtNewConstructor.defaultConstructor(ct));// 默认构造函数
        } else {
            for (String code : constructors) {
                ct.addConstructor(CtNewConstructor.make(code, ct));
            }
        }

        for (Method m : methods) {
            ct.addMethod(CtMethod.make(m.src, ct));// 方法
        }

        try {
            return ct.toClass((MethodHandles.Lookup) lookupConstructor.invoke(lookupClass));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成一个接口的空实现
     * @param interfaceClass 接口类
     * @param className      生成的实现类名
     * @return 实现类对象
     */
    public static <T> T emptyImpl(Class<T> interfaceClass, String className) throws Exception {
        CtClass ct = pool.makeClass(className);
        ct.addInterface(pool.get(interfaceClass.getName()));

        for (java.lang.reflect.Method m : interfaceClass.getMethods()) {
            boolean isVoid = m.getReturnType() == void.class;
            String body = isVoid ? "{}" : "{ return " + defaultValue(m.getReturnType()) + ";}";
            CtMethod cm = CtNewMethod.make(Modifier.PUBLIC, pool.get(m.getReturnType().getName()), m.getName(), toCtParams(m.getParameterTypes()), toCtExceptions(m.getExceptionTypes()), body, ct);
            ct.addMethod(cm);
        }

        Class<?> impl;
        try {
            impl = ct.toClass((MethodHandles.Lookup) lookupConstructor.invoke(interfaceClass));
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
        return interfaceClass.cast(impl.getDeclaredConstructor().newInstance());
    }

    private static CtClass[] toCtParams(Class<?>[] classes) throws NotFoundException {
        CtClass[] arr = new CtClass[classes.length];
        for (int i = 0; i < classes.length; i++) arr[i] = pool.get(classes[i].getName());
        return arr;
    }

    private static CtClass[] toCtExceptions(Class<?>[] classes) throws NotFoundException {
        return toCtParams(classes);
    }

    private static String defaultValue(Class<?> ret) {
        if (ret == boolean.class) return "false";// 17不支持用Class<?>写switch
        if (ret == char.class)    return "'\\0'";
        if (String.class.isAssignableFrom(ret))   return "\"\"";
        if (Map.class.isAssignableFrom(ret))      return "new java.util.HashMap()";
        if (Set.class.isAssignableFrom(ret))      return "new java.util.HashSet()";
        if (List.class.isAssignableFrom(ret))     return "new java.util.ArrayList()";
        if (Optional.class.isAssignableFrom(ret)) return "java.util.Optional.empty()";
        if (Runnable.class.isAssignableFrom(ret)) return "net.endofcosmos.sword.util.Utils.runnable";
        if (Executor.class.isAssignableFrom(ret)) return "net.endofcosmos.sword.util.Utils.executor";
        if (ret.isArray()) {
            Class<?> componentType = ret.getComponentType();
            int dims = 1;
            while (componentType.isArray()) {
                componentType = componentType.getComponentType();
                dims++;
            }

            StringBuilder sb = new StringBuilder("new ").append(componentType.getCanonicalName()).append("[0]");
            sb.append("[]".repeat(Math.max(0, dims - 1)));
            return sb.toString();
        }
        if (ret.isPrimitive()) return "0";
        return "null";
    }

    public static class Field {
        public String src;

        public Field(String src) {
            this.src = src;
        }
    }

    public static class Method {
        public String src;

        public Method(String src) {
            this.src = src;
        }
    }
}