package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.entity.EntityLegendSkeleton;
import cn.wensc.mitemod.legend.entity.LegendSkeletonType;
import cn.wensc.mitemod.legend.model.ModelLegendSkeleton;

import com.google.gson.JsonParser;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModelLoader;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchTextureResolver;

import net.minecraft.OpenGlHelper;
import net.minecraft.Tessellator;
import net.minecraft.TessellatorMITE;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextAttribs;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.Pbuffer;
import org.lwjgl.opengl.PixelFormat;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Map;

import javax.imageio.ImageIO;

/** Real GPU regression for the actual ModelBase bridge, without starting a Minecraft client. */
public final class SkeletonRenderingTest {

    private static final int WIDTH = 128;
    private static final int HEIGHT = 160;

    public static void main(String[] args) throws Exception {
        Pbuffer surface = new Pbuffer(WIDTH, HEIGHT,
                new PixelFormat().withDepthBits(24).withAlphaBits(8), null, null,
                new ContextAttribs(3, 2).withProfileCompatibility(true));
        Tessellator previous = Tessellator.instance;
        try {
            surface.makeCurrent();
            OpenGlHelper.initializeTextures();
            Tessellator.instance = new TessellatorMITE();
            GL11.glViewport(0, 0, WIDTH, HEIGHT);
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glOrtho(-2, 2, -0.5, 3, -4, 4);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glClearColor(0, 0, 0, 1);
            var bridge = new ModelLegendSkeleton();
            // Only replace the client resource/texture service. Geometry, animation, native
            // tessellation, model placement and GL color reading use the production path.
            var cacheField = LegendSkeletonModels.class.getDeclaredField("models");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            var cache = (Map<LegendSkeletonType, SkeletonModelInstance>)
                    cacheField.get(LegendSkeletonModels.INSTANCE);
            var texturesField = SkeletonModelInstance.class.getDeclaredField("textures");
            texturesField.setAccessible(true);
            var backFaceFailures = new ArrayList<String>();
            for (LegendSkeletonType type : LegendSkeletonType.values()) {
                try (var stream = SkeletonRenderingTest.class.getResourceAsStream(
                        "/assets/mite_legend/" + type.resourcePath())) {
                    if (stream == null) throw new AssertionError("Missing skeleton " + type);
                    var model = BlockbenchModelLoader.read(new JsonParser().parse(
                            new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject());
                    int[] textures = new int[model.textures().size()];
                    try {
                        for (var texture : model.textures()) {
                            var image = ImageIO.read(new ByteArrayInputStream(
                                    Base64.getDecoder().decode(texture.source().substring(
                                            texture.source().indexOf(',') + 1))));
                            ByteBuffer pixels = BufferUtils.createByteBuffer(
                                    image.getWidth() * image.getHeight() * 4);
                            for (int y = 0; y < image.getHeight(); y++) {
                                for (int x = 0; x < image.getWidth(); x++) {
                                    int color = image.getRGB(x, y);
                                    pixels.put((byte) (color >> 16)).put((byte) (color >> 8))
                                            .put((byte) color).put((byte) (color >> 24));
                                }
                            }
                            pixels.flip();
                            textures[texture.index()] = GL11.glGenTextures();
                            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[texture.index()]);
                            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8,
                                    image.getWidth(), image.getHeight(), 0, GL11.GL_RGBA,
                                    GL11.GL_UNSIGNED_BYTE, pixels);
                            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER,
                                    GL11.GL_NEAREST);
                            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER,
                                    GL11.GL_NEAREST);
                        }
                        var instance = new SkeletonModelInstance(model);
                        BlockbenchTextureResolver resolver = texture -> GL11.glBindTexture(
                                GL11.GL_TEXTURE_2D, textures[texture.index()]);
                        texturesField.set(instance, resolver);
                        cache.put(type, instance);
                        var entity = new PreviewSkeleton(type);
                        for (int yaw = 0; yaw < 360; yaw += 45) {
                            ByteBuffer reference = render(bridge, entity, yaw, false, 1, false);
                            ByteBuffer actual = render(bridge, entity, yaw, false, 1, true);
                            if (!actual.equals(reference))
                                backFaceFailures.add(type + " at yaw " + yaw);
                        }
                        // Native untextured red hurt pass and entity opacity must reach vertices.
                        render(bridge, entity, 0, true, 0.4F, true);
                        render(bridge, entity, 0, false, 0.15F, true);
                    } finally {
                        cache.remove(type);
                        for (int texture : textures) GL11.glDeleteTextures(texture);
                    }
                }
            }
            if (!backFaceFailures.isEmpty())
                throw new AssertionError("Native back-face policy draws both UV sides of original"
                        + " planes: " + backFaceFailures);
            System.out.println("Skeleton GPU: all 5 original models/textures, eight tilted views,"
                    + " native back-face policy, color query, hurt tint and opacity passed");
        } finally {
            Tessellator.instance = previous;
            surface.destroy();
        }
    }

    private static ByteBuffer render(ModelLegendSkeleton bridge, PreviewSkeleton entity, int yaw,
            boolean hurt, float alpha, boolean nativeFacePolicy) {
        // RendererLivingEntity chooses this state from Entity.drawBackFaces() on every draw.
        if (nativeFacePolicy && entity.drawBackFaces()) GL11.glDisable(GL11.GL_CULL_FACE);
        else GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(true);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glLoadIdentity();
        GL11.glRotatef(25, 1, 0, 0);
        GL11.glRotatef(yaw, 0, 1, 0);
        // RendererLivingEntity's actual model-space transform (scale is 1/16).
        GL11.glScalef(-1, -1, 1);
        GL11.glTranslatef(0, -24 * 0.0625F - 0.0078125F, 0);
        if (hurt) GL11.glDisable(GL11.GL_TEXTURE_2D);
        else GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1, hurt ? 0 : 1, hurt ? 0 : 1, alpha);
        bridge.setLivingAnimations(entity, 0, 0, 0.5F);
        bridge.render(entity, 0, 0, 0, 0, 0, 0.0625F);
        ByteBuffer pixels = BufferUtils.createByteBuffer(WIDTH * HEIGHT * 4);
        GL11.glReadPixels(0, 0, WIDTH, HEIGHT, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
        int visible = 0;
        for (int i = 0; i < pixels.limit(); i += 4) {
            int red = pixels.get(i) & 255;
            int green = pixels.get(i + 1) & 255;
            int blue = pixels.get(i + 2) & 255;
            if (red + green + blue > 8) visible++;
            if (hurt && (green != 0 || blue != 0))
                throw new AssertionError("Native hurt color lost for " + entity.modelType());
        }
        if (visible < 100) throw new AssertionError("Invisible skeleton: " + entity.modelType()
                + ", yaw=" + yaw + ", hurt=" + hurt + ", alpha=" + alpha);
        int error = GL11.glGetError();
        if (error != GL11.GL_NO_ERROR)
            throw new AssertionError("OpenGL error " + Integer.toHexString(error));
        return pixels;
    }

    private static final class PreviewSkeleton extends EntityLegendSkeleton {

        private final LegendSkeletonType type;

        private PreviewSkeleton(LegendSkeletonType type) {
            super(null);
            this.type = type;
        }

        @Override
        public LegendSkeletonType modelType() {
            return this.type;
        }

        @Override
        public int getBrightnessForRender(float partialTick) {
            return 0xF000F0;
        }
    }
}
