package net.endofcosmos.sword.core;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.ModuleLayerHandler;
import cpw.mods.modlauncher.TransformStore;
import cpw.mods.modlauncher.TransformingClassLoader;
import net.endofcosmos.sword.natives.Native;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;

import java.io.File;
import java.io.IOException;
import java.net.URL;

import static org.objectweb.asm.Opcodes.ASM7;

public class MyClassLoader extends TransformingClassLoader {
    public MyClassLoader(TransformStore transformStore, LaunchPluginHandler pluginHandler, ModuleLayerHandler moduleLayerHandler) {
        super(transformStore, pluginHandler, moduleLayerHandler);
    }

    @Override
    protected byte[] maybeTransformClassBytes(byte[] bytes, String name, String context) {
        if (name.replace('.', '/').startsWith("net/endofcosmos") && !name.equals("net.endofcosmos.sword.mc.classes.MyItemInHandRenderer$1")) {
            byte[] mBytes = super.maybeTransformClassBytes(bytes, name, context);
            try {
                mBytes = Native.read(name, this);
            } catch (IOException ignored) {
            }
            return mBytes;
        }
//        String fileName = name.replace('.', '/').concat(".class");
//        URL resource = this.getResource(fileName);
//        boolean flag = false;
//        String path;
//        if (resource != null) {
//            path = resource.getPath();
//            int bang = path.lastIndexOf('!');
//            if (bang >= 0) path = path.substring(0, bang);
//            String parent = new File(path).getParentFile().getName();
//            flag = parent.equals("mods");
//        }
//        if (flag) {
//            try {
//                ClassReader classReader = new ClassReader(bytes);
//                ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
//                ClassVisitor classVisitor = new EmptyTransformer.ZyClassVisitor(ASM7, classWriter, name.replace('.', '/'));
//                classReader.accept(classVisitor, 0);
//                return super.maybeTransformClassBytes(classWriter.toByteArray(), name, context);
//            } catch (Throwable throwable) {
//                return super.maybeTransformClassBytes(bytes, name, context);
//            }
//        }
        return super.maybeTransformClassBytes(bytes, name, context);
    }
}
