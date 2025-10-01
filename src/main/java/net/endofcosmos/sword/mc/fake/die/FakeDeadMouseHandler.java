package net.endofcosmos.sword.mc.fake.die;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FakeDeadMouseHandler extends MouseHandler {
    public FakeDeadMouseHandler(Minecraft p_91522_) {
        super(p_91522_);
    }

    @Override
    public void turnPlayer() {
    }

    @Override
    public boolean isLeftPressed() {
        return false;
    }

    @Override
    public boolean isMiddlePressed() {
        return false;
    }

    @Override
    public boolean isRightPressed() {
        return false;
    }

    @Override
    public double xpos() {
        return 0;
    }

    @Override
    public double ypos() {
        return 0;
    }

    @Override
    public double getXVelocity() {
        return 0;
    }

    @Override
    public double getYVelocity() {
        return 0;
    }

    @Override
    public void setIgnoreFirstMove() {
    }

    @Override
    public boolean isMouseGrabbed() {
        return false;
    }

    @Override
    public void grabMouse() {
    }

    @Override
    public void releaseMouse() {
    }

    @Override
    public void cursorEntered() {
    }
}