package net.endofcosmos.sword.mc.fake.die;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FakeDeadKeyboardHandler extends KeyboardHandler {
    public FakeDeadKeyboardHandler(Minecraft p_90875_) {
        super(p_90875_);
    }

    @Override
    public void keyPress(long p_90894_, int p_90895_, int p_90896_, int p_90897_, int p_90898_) {
    }

    @Override
    public void setup(long p_90888_) {
    }

    @Override
    public String getClipboard() {
        return "fake";
    }

    @Override
    public void setClipboard(String p_90912_) {
    }

    @Override
    public void tick() {
    }
}
