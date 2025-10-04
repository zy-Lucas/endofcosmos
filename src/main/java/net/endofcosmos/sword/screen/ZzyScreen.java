package net.endofcosmos.sword.screen;

import net.endofcosmos.sword.fonts.ZzyFont2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

@OnlyIn(value=Dist.CLIENT)
public class ZzyScreen
        extends Screen {
    private final Font font;
    private final Minecraft mc = Minecraft.getInstance();
    private final int width;
    private final int height;
    public int[] colors = new int[]{100, 100};

    public ZzyScreen() {
        super((Component)Component.literal((String)"你死了！"));
        this.minecraft = this.mc;
        this.font = ZzyFont2.getFont();
        this.width = this.mc.getWindow().getGuiScaledWidth();
        this.height = this.mc.getWindow().getGuiScaledHeight();
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    private static long milliTime() {
        return System.nanoTime() / 150000000L;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        Random randCol = new Random(ZzyScreen.milliTime());
        int startColor = -16777216 + randCol.nextInt(0xFFFFFF);
        int endColor   = -16777216 + randCol.nextInt(0xFFFFFF);
        guiGraphics.fillGradient(0, 0, this.width, this.height, startColor, endColor);
        MutableComponent respawnBtnText = Component.translatable("deathScreen.respawn");
        this.addRenderableWidget(Button.builder(respawnBtnText, btn -> {}).bounds(this.width / 2 - 100, this.height / 4 + 72, 200, 20).build());
        MutableComponent titleBtnText = Component.translatable("deathScreen.titleScreen");
        this.addRenderableWidget(Button.builder(titleBtnText, btn -> {}).bounds(this.width / 2 - 100, this.height / 4 + 96, 200, 20).build());

        for (Renderable renderable : this.renderables) {
            renderable.render(guiGraphics, mouseX, mouseY, partialTicks);
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(2.0f, 2.0f, 2.0f);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2 / 2, 30, 0xFFFFFF);
        guiGraphics.pose().popPose();
    }

    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    public void tick() {
        this.mc.screen = this;
    }
}
