package cn.wensc.mitemod.legend.model;

import cn.wensc.mitemod.legend.entity.EntityLegendSkeleton;
import cn.wensc.mitemod.legend.render.LegendSkeletonModels;

import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.ModelBase;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/** Bridges RendererLivingEntity's native placement, hurt/opacity passes and the BB pixel origin. */
public class ModelLegendSkeleton extends ModelBase {

    // LWJGL 2 requires 16 elements for glGetFloat, even though GL_CURRENT_COLOR returns four.
    private final FloatBuffer currentColor = BufferUtils.createFloatBuffer(16);
    private float partialTick;

    @Override
    public void setLivingAnimations(
            EntityLivingBase entity, float swing, float amount, float partialTick) {
        this.partialTick = partialTick;
    }

    @Override
    public void render(
            Entity entity,
            float swing,
            float amount,
            float age,
            float headYaw,
            float pitch,
            float scale) {
        EntityLegendSkeleton skeleton = (EntityLegendSkeleton) entity;
        this.currentColor.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, this.currentColor);
        int color = channel(3) << 24 | channel(0) << 16 | channel(1) << 8 | channel(2);
        GL11.glPushMatrix();
        try {
            // Invert exactly RendererLivingEntity's translate(-24/16-1/128) and scale(-1,-1,1).
            // The body yaw, riding transforms and shadow/name handling remain native.
            GL11.glTranslatef(0, 24 * scale + 0.0078125F, 0);
            GL11.glScalef(-1, -1, 1);
            LegendSkeletonModels.INSTANCE
                    .get(skeleton.modelType())
                    .render(skeleton, this.partialTick, amount, color);
        } finally {
            GL11.glPopMatrix();
        }
    }

    private int channel(int index) {
        return Math.round(Math.max(0, Math.min(1, this.currentColor.get(index))) * 255);
    }
}
