package net.endofcosmos.sword.fonts;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.function.Function;

public class ZzyFont2 extends Font {
    public ZzyFont2(Function<ResourceLocation, FontSet> p_243253_, boolean p_243245_) {
        super(p_243253_, p_243245_);
    }

    public static ZzyFont2 getFont() {
        return new ZzyFont2(Minecraft.getInstance().font.fonts, false);
    }

    public int drawInBatch(@NotNull FormattedCharSequence formattedCharSequence, float x, float y, int rgb, boolean b1, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource multiBufferSource, @NotNull Font.DisplayMode mode, int i, int i1) {
        StringBuilder stringBuilder = new StringBuilder();
        formattedCharSequence.accept((index, style, codePoint) -> {
            stringBuilder.appendCodePoint(codePoint);
            return true;
        });
        String text = ChatFormatting.stripFormatting(stringBuilder.toString());
        if (text != null) {
            float hueOffset = (float)Util.getMillis() / 3000.0f;
            int textLength = text.length();
            float hueIncrement = 1.0f / (float)textLength;
            for (int index2 = 0; index2 < textLength; ++index2) {
                String s = String.valueOf(text.charAt(index2));
                float hue = (hueOffset + hueIncrement * (float)index2) % 1.0f;
                int c = Mth.hsvToRgb(hue, 0.8f, 1.0f);
                int red = c >> 16 & 0xFF;
                int green = c >> 8 & 0xFF;
                int blue = c & 0xFF;
                int finalRGB = red << 16 | green << 8 | blue;
                super.drawInBatch(s, x, y, finalRGB * c, b1, matrix4f, multiBufferSource, mode, i, i1);
                super.drawInBatch(s, x, y + 1.0f, -finalRGB, b1, matrix4f, multiBufferSource, mode, i, i1);
                x += (float)this.width(s);
            }
        }
        return (int)x;
    }

    public int drawInBatch(@NotNull String string, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull Font.DisplayMode mode, int i, int i1) {
        return this.drawInBatch(Component.literal(string).getVisualOrderText(), x, y, rgb, b, matrix4f, source, mode, i, i1);
    }

    public int drawInBatch(@NotNull Component component, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull Font.DisplayMode mode, int i, int i1) {
        return this.drawInBatch(component.getVisualOrderText(), x, y, rgb, b, matrix4f, source, mode, i, i1);
    }

    public static long milliTime() {
        return System.nanoTime() / 1000000L;
    }
}