package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.block.BlockSoulRingStone;

import moddedmite.rustedironcore.api.model.BuiltInEntityRenderer;
import moddedmite.rustedironcore.api.model.JsonModelDisplayContext;

import net.minecraft.Block;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.OpenGlHelper;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.nio.FloatBuffer;

public final class SoulRingStoneItemRenderer implements BuiltInEntityRenderer {

    private final FloatBuffer lightmapCoordinates = BufferUtils.createFloatBuffer(16);

    @Override
    public void render(ItemStack stack, JsonModelDisplayContext context) {
        BlockSoulRingStone block = (BlockSoulRingStone) Block.blocksList[stack.itemID];
        Minecraft client = Minecraft.getMinecraft();
        double seconds =
                client.theWorld == null
                        ? 0
                        : LegendSoulRingModels.animationSeconds(
                                client.theWorld, client.timer.renderPartialTicks);
        int light = context == JsonModelDisplayContext.GUI ? 0xF000F0 : this.currentLight();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            // RIC has already applied the modern display transform and model-center translation.
            GL11.glColor4f(1, 1, 1, 1);
            LegendSoulRingModels.INSTANCE.render(
                    block.model(), stack.getItemSubtype(), seconds, light);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private int currentLight() {
        int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        try {
            GL13.glActiveTexture(OpenGlHelper.lightmapTexUnit);
            this.lightmapCoordinates.clear();
            GL11.glGetFloat(GL11.GL_CURRENT_TEXTURE_COORDS, this.lightmapCoordinates);
            return (int) this.lightmapCoordinates.get(0)
                    | (int) this.lightmapCoordinates.get(1) << 16;
        } finally {
            GL13.glActiveTexture(active);
        }
    }
}
