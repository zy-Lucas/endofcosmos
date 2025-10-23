package net.endofcosmos.sword.mc.fake.die;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL45;
import org.lwjgl.system.MemoryUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static net.endofcosmos.sword.EndOfCosmos.MODID;

public class FakeDeadGameRenderer extends GameRenderer {
    private static final ResourceLocation CUSTOM_IMAGE = new ResourceLocation(MODID, "textures/dead.png");
    private static int prog = -1;

    public FakeDeadGameRenderer(Minecraft p_234219_, ItemInHandRenderer p_234220_, ResourceManager p_234221_, RenderBuffers p_234222_) {
        super(p_234219_, p_234220_, p_234221_, p_234222_);
    }

    @Override
    public void render(float p_109094_, long p_109095_, boolean p_109096_) {
        try {
            blitFullScreen(CUSTOM_IMAGE, Minecraft.instance.window);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void blitFullScreen(ResourceLocation image, Window window) throws IOException {
        blitFullScreen(Minecraft.getInstance().getResourceManager().getResource(image).get().open(), window);
    }

    private static void blitFullScreen(InputStream image, Window window) {
        if (prog == -1) {
            prog = createShader();   // 只执行一次
        }

        int prevVao               = GL45.glGetInteger(GL45.GL_VERTEX_ARRAY_BINDING);

        GL45.glPixelStorei(3316, 0);
        GL45.glPixelStorei(3315, 0);

        BufferedImage bufferedImage;
        try (InputStream is = image) {
            bufferedImage = ImageIO.read(is);
        } catch (IOException e) { throw new RuntimeException(e); }
        int imgWidth  = bufferedImage.getWidth();
        int imgHeight = bufferedImage.getHeight();
        int[] pixels  = bufferedImage.getRGB(0, 0, imgWidth, imgHeight, null, 0, imgWidth);

        ByteBuffer pixelsRaw = MemoryUtil.memAlloc(imgWidth * imgHeight * 4);
        for (int y = 0; y < imgHeight; y++) {
            for (int x = 0; x < imgWidth; x++) {
                int argb = pixels[y * imgWidth + x];
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8)  & 0xFF;
                int b =  argb        & 0xFF;
                pixelsRaw.put((byte) r).put((byte) g).put((byte) b).put((byte) a);
            }
        }
        pixelsRaw.flip();

        int textureId = GL45.glGenTextures();
        GL45.glBindTexture(GL45.GL_TEXTURE_2D, textureId);
        GL45.glTexParameteri(GL45.GL_TEXTURE_2D, GL45.GL_TEXTURE_MIN_FILTER, GL45.GL_LINEAR);
        GL45.glTexParameteri(GL45.GL_TEXTURE_2D, GL45.GL_TEXTURE_MAG_FILTER, GL45.GL_LINEAR);
        GL45.glTexParameteri(GL45.GL_TEXTURE_2D, GL45.GL_TEXTURE_WRAP_S, GL45.GL_CLAMP_TO_EDGE);
        GL45.glTexParameteri(GL45.GL_TEXTURE_2D, GL45.GL_TEXTURE_WRAP_T, GL45.GL_CLAMP_TO_EDGE);
        GL45.glPixelStorei(GL45.GL_UNPACK_ALIGNMENT, 1);
        GL45.glTexImage2D(GL45.GL_TEXTURE_2D, 0, GL45.GL_RGBA8, imgWidth, imgHeight, 0, GL45.GL_RGBA, GL45.GL_UNSIGNED_BYTE, pixelsRaw);
        MemoryUtil.memFree(pixelsRaw);

        int screenWidth  = window.getWidth();
        int screenHeight = window.getHeight();
        float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
        int drawWidth  = (int) (imgWidth  * scale);
        int drawHeight = (int) (imgHeight * scale);
        int x = (screenWidth  - drawWidth)  / 2;
        int y = (screenHeight - drawHeight) / 2;

        float[] vertices = {
                x,             y + drawHeight, 0f, 1f,
                x + drawWidth, y + drawHeight, 1f, 1f,
                x + drawWidth, y,              1f, 0f,
                x,             y,              0f, 0f
        };
        int[] indices = { 0, 1, 2, 2, 3, 0 };

        int vao = GL45.glGenVertexArrays();
        int vbo = GL45.glGenBuffers();
        int ebo = GL45.glGenBuffers();

        GL45.glBindVertexArray(vao);
        FloatBuffer vBuf = MemoryUtil.memAllocFloat(vertices.length).put(vertices).flip();
        GL45.glBindBuffer(GL45.GL_ARRAY_BUFFER, vbo);
        GL45.glBufferData(GL45.GL_ARRAY_BUFFER, vBuf, GL45.GL_STATIC_DRAW);
        MemoryUtil.memFree(vBuf);

        IntBuffer iBuf = MemoryUtil.memAllocInt(indices.length).put(indices).flip();
        GL45.glBindBuffer(GL45.GL_ELEMENT_ARRAY_BUFFER, ebo);
        GL45.glBufferData(GL45.GL_ELEMENT_ARRAY_BUFFER, iBuf, GL45.GL_STATIC_DRAW);
        MemoryUtil.memFree(iBuf);

        GL45.glEnableVertexAttribArray(0);
        GL45.glVertexAttribPointer(0, 2, GL45.GL_FLOAT, false, 4 * 4, 0);
        GL45.glEnableVertexAttribArray(1);
        GL45.glVertexAttribPointer(1, 2, GL45.GL_FLOAT, false, 4 * 4, 2 * 4);

        GL45.glUseProgram(prog);
        Matrix4f ortho = new Matrix4f().setOrtho(0, screenWidth, screenHeight, 0, -1, 1);
        GL45.glUniformMatrix4fv(GL45.glGetUniformLocation(prog, "uMVP"), false, ortho.get(new float[16]));
        GL45.glUniform1i(GL45.glGetUniformLocation(prog, "uTex"), 0);

        GL45.glDisable(GL45.GL_DEPTH_TEST);
        GL45.glDisable(GL45.GL_CULL_FACE);
        GL45.glEnable(GL45.GL_BLEND);
        GL45.glBlendFunc(GL45.GL_SRC_ALPHA, GL45.GL_ONE_MINUS_SRC_ALPHA);

        GL45.glActiveTexture(GL45.GL_TEXTURE0);
        GL45.glBindTexture(GL45.GL_TEXTURE_2D, textureId);
        GL45.glBindVertexArray(vao);
        GL45.glDrawElements(GL45.GL_TRIANGLES, 6, GL45.GL_UNSIGNED_INT, 0);

        GL45.glDeleteVertexArrays(vao);
        GL45.glDeleteBuffers(vbo);
        GL45.glDeleteBuffers(ebo);
        GL45.glDeleteTextures(textureId);

        GL45.glBindVertexArray(prevVao);
    }

    private static void checkShader(int shader, int type) {
        if (GL45.glGetShaderi(shader, GL45.GL_COMPILE_STATUS) == GL45.GL_FALSE) {
            String log = GL45.glGetShaderInfoLog(shader);
            throw new RuntimeException((type == GL45.GL_VERTEX_SHADER ? "VERTEX" : "FRAGMENT")
                    + " shader compilation failed:\n" + log);
        }
    }

    private static void checkProgram(int prog) {
        if (GL45.glGetProgrami(prog, GL45.GL_LINK_STATUS) == GL45.GL_FALSE) {
            String log = GL45.glGetProgramInfoLog(prog);
            throw new RuntimeException("Program link failed:\n" + log);
        }
    }

    private static int createShader() {
        String vSrc = """
        #version 150 core
        in vec2 aPos; in vec2 aUV; out vec2 vUV;
        uniform mat4 uMVP;
        void main(){
            gl_Position = uMVP * vec4(aPos, 0.0, 1.0);
            vUV = aUV;
        }""";
        String fSrc = """
        #version 150 core
        in vec2 vUV; out vec4 outColor;
        uniform sampler2D uTex;
        void main(){
            outColor = texture(uTex, vUV);
        }""";
        int vsh = GL45.glCreateShader(GL45.GL_VERTEX_SHADER);
        GL45.glShaderSource(vsh, vSrc);
        GL45.glCompileShader(vsh);
        checkShader(vsh, GL45.GL_VERTEX_SHADER);

        int fsh = GL45.glCreateShader(GL45.GL_FRAGMENT_SHADER);
        GL45.glShaderSource(fsh, fSrc);
        GL45.glCompileShader(fsh);
        checkShader(fsh, GL45.GL_FRAGMENT_SHADER);

        int p = GL45.glCreateProgram();
        GL45.glAttachShader(p, vsh);
        GL45.glAttachShader(p, fsh);
        GL45.glLinkProgram(p);
        checkProgram(p);

        GL45.glDeleteShader(vsh);   // 链接完就能删 shader 对象
        GL45.glDeleteShader(fsh);
        return p;
    }

    private static void shutdown() {
        if (prog != -1) {
            GL45.glDeleteProgram(prog);
            prog = -1;
        }
    }
}