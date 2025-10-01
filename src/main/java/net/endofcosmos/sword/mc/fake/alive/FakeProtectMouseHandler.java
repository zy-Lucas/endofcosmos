package net.endofcosmos.sword.mc.fake.alive;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

public class FakeProtectMouseHandler extends MouseHandler {
    public FakeProtectMouseHandler(Minecraft p_91522_) {
        super(p_91522_);
    }

    @Override
    public void releaseMouse() {
    }
}
