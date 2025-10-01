package net.endofcosmos.sword.core;

import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;

import java.util.EnumSet;

public class EOCLaunchPluginService implements ILaunchPluginService {
    @Override
    public String name() {
        return "";
    }

    @Override
    public EnumSet<ILaunchPluginService.Phase> handlesClass(Type classType, boolean isEmpty) {
        return EnumSet.of(Phase.BEFORE);
    }

    @Override
    public boolean processClass(ILaunchPluginService.Phase phase, ClassNode classNode, Type classType) {
        return false;
    }

    @Override
    public boolean processClass(ILaunchPluginService.Phase phase, ClassNode classNode, Type classType, String reason) {
        return false;
    }

    @Override
    public int processClassWithFlags(ILaunchPluginService.Phase phase, ClassNode classNode, Type classType, String reason) {
        return 0;
    }
}
