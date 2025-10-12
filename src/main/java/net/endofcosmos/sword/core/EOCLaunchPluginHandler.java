package net.endofcosmos.sword.core;

import cpw.mods.jarhandling.SecureJar;
import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.ModuleLayerHandler;
import cpw.mods.modlauncher.TransformerAuditTrail;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class EOCLaunchPluginHandler extends LaunchPluginHandler {
    public EOCLaunchPluginHandler(ModuleLayerHandler layerHandler) {
        super(layerHandler);
    }

    int offerClassNodeToPlugins(final ILaunchPluginService.Phase phase, final List<ILaunchPluginService> plugins, @Nullable final ClassNode node, final Type className, TransformerAuditTrail auditTrail, final String reason) {
        return 0;
    }

    void offerScanResultsToPlugins(List<SecureJar> scanResults) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        EOCLaunchPluginService.class.getDeclaredConstructor().newInstance().addResources(scanResults);
    }
}
