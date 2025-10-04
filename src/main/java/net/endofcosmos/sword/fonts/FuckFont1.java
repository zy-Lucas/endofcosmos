package net.endofcosmos.sword.fonts;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class FuckFont1 extends Font {
    public static List<String> tips = new ArrayList<>();
    static {
        tips.add("如果不曾知晓生离死别的伤痛，");
        tips.add("又该将什么铭记于心？");
        tips.add("不再自绝望中编织传说");
        tips.add("于最炽烈的代码中『重生』");
        tips.add("『寰宇终焉』");
        tips.add("在心中时:");
        tips.add(" +寰宇终焉 守护");
    }

    public FuckFont1(Function<ResourceLocation, FontSet> p_243253_, boolean p_243245_) {
        super(p_243253_, p_243245_);
    }

    public static FuckFont1 getFont() {
        return new FuckFont1(Minecraft.getInstance().font.fonts, false);
    }

    public int drawInBatch(@NotNull FormattedCharSequence formattedCharSequence, float x, float y, int rgb, boolean b1, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource multiBufferSource, @NotNull DisplayMode mode, int i, int i1) {
        StringBuilder builder = new StringBuilder();
        formattedCharSequence.accept((p_13746_, p_13747_, p_13748_) -> {
            builder.appendCodePoint(p_13748_);
            return true;
        });
        return renderFont(builder.toString(), x, y, rgb, b1, matrix4f, multiBufferSource, mode, i, i1, this.isBidirectional());
    }

    public int drawInBatch(@NotNull String text, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull DisplayMode mode, int i, int i1) {
        return renderFont(text, x, y, rgb, b, matrix4f, source, mode, i, i1, this.isBidirectional());
    }

    public int drawInBatch(@NotNull Component component, float x, float y, int rgb, boolean b, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource source, @NotNull DisplayMode mode, int i, int i1) {
        return renderFont(component.getString(), x, y, rgb, b, matrix4f, source, mode, i, i1, this.isBidirectional());
    }

    public int renderFont(@NotNull String text, float x, float y, int rgb, boolean dropShadow, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource multiBufferSource, @NotNull DisplayMode mode, int i, int i1, boolean isText) {
        float hueOffset = (float) Util.getMillis() / 800.0F;
        for (int index = 0; index < text.length(); index++) {
            String s = String.valueOf(text.charAt(index));
            float offset_y = (float) (y + Math.sin(((float) Util.getMillis() / 500.0F + index / 5.0F)) * 3.0D);
            float hue = (hueOffset + (float) index / text.length()) % 1.0F;
            int c = rgb & 0xFF000000 | Mth.hsvToRgb(hue, 0.8F, 1.0F);

            //Diexv Font Start
            long time = Util.getMillis();
            float cycleSpeed = 0.0009f; // 过渡速度（值越小越慢）

            float xOffset = (float)(Math.sin((time / 200.0F + index)) * 1.0F); // 微弱的晃动
            float yOffset = (float)(Math.cos((time / 200.0F + index)) * 1.0F);

            // 修改颜色计算：浅粉(饱和度0.6) → 白(饱和度0)
            float progress = (time * cycleSpeed + index * 0.05f) % 1.0f; // 0~1循环
            float saturation = 0.6f * (1.0f - progress); // 饱和度从0.6线性降到0
            int color = Mth.hsvToRgb(0.95f, saturation, 1.0f); // 色调H=0.95（浅粉色）

            // 主文本 + 半透明残影（增强立体感）
            if (tips.contains(text)) {
                super.drawInBatch(s, x, y + yOffset, color | 0xFF000000, dropShadow, matrix4f, multiBufferSource, mode, i, i1);
                super.drawInBatch(s, x + 0.2F, y + 0.2F, (color & 0x00FFFFFF) | 0x33000000, dropShadow, matrix4f, multiBufferSource, mode, i, i1);
                //Diexv Font End
            }else {
                //starlight Code
                super.drawInBatch(s, x, y, c, dropShadow, matrix4f, multiBufferSource, mode, i, i1);
                super.drawInBatch(s, x + 0.852F, y, c, dropShadow, matrix4f, multiBufferSource, mode, i, i1);
            }
            x += width(s);
            if (text.contains("starlight/Endofcosmos/ZY/Arisen"))
                multiBufferSource.getBuffer(RenderType.glint());
        }
        return (int) x;
    }
}