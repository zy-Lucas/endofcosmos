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

import java.awt.*;
import java.util.function.Function;

public class ZzyFont extends Font {
    public ZzyFont(Function<ResourceLocation, FontSet> p_243253_, boolean p_243245_) {
        super(p_243253_, p_243245_);
    }

    public static ZzyFont getFont() {
        return new ZzyFont(Minecraft.getInstance().font.fonts, false);
    }

    public int drawInBatch(@NotNull FormattedCharSequence formattedCharSequence, float x, float y, int rgb, boolean b1, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource multiBufferSource, @NotNull Font.DisplayMode mode, int i, int i1) {
        StringBuilder stringBuilder = new StringBuilder();
        formattedCharSequence.accept((index, style, codePoint) -> {
            stringBuilder.appendCodePoint(codePoint);
            return true;
        });
        float hueLength = 0.6f;
        String text = ChatFormatting.stripFormatting((String)stringBuilder.toString());
        if (text != null) {
            float hueOffset = (float)Util.getMillis() / 1000.0f;
            int textLength = text.length();
            float hueIncrement = hueLength / (float)textLength;
            for (int index2 = 0; index2 < textLength; ++index2) {
                String s = String.valueOf(text.charAt(index2));
                float hue = (hueOffset + hueIncrement * (float)index2) % 1.0f;
                float saturation = 1.0f;
                float value = 1.0f;
                int c = Mth.hsvToRgb((float)hue, (float)saturation, (float)value);
                int newRgb = rgb & 0xFF000000 | c;
                super.drawInBatch(s, x, (float)((double)y + Math.sin((float)Util.getMillis() / 500.0f + (float)index2 / 5.0f) * 3.0), newRgb, b1, matrix4f, multiBufferSource, mode, i, i1);
                super.drawInBatch(s, x, (float)((double)y + Math.sin((float)Util.getMillis() / 499.0f + (float)index2 / 5.0f) * 3.0), newRgb + c, b1, matrix4f, multiBufferSource, mode, i, i1);
                super.drawInBatch(s, x, (float)((double)y + Math.sin((float)Util.getMillis() / 501.0f + (float)index2 / 5.0f) * 3.0), -newRgb, b1, matrix4f, multiBufferSource, mode, i, i1);
                x += (float)this.width(s);
            }
        }
        return (int)x;
    }

    public int drawInBatch(@NotNull String string, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull Font.DisplayMode mode, int i, int i1) {
        return this.drawInBatch(Component.literal((String)string).getVisualOrderText(), x, y, rgb, b, matrix4f, source, mode, i, i1);
    }

    public int drawInBatch(@NotNull Component component, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull Font.DisplayMode mode, int i, int i1) {
        return this.drawInBatch(component.getVisualOrderText(), x, y, rgb, b, matrix4f, source, mode, i, i1);
    }

    public static long milliTime() {
        return System.nanoTime() / 1000000L;
    }

    public static int getColor(float index) {
        return Color.HSBtoRGB((float)ZzyFont.milliTime() / 700.0f % 1.0f, 0.8f, 0.8f);
    }
}