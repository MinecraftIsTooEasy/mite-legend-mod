package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.model.ModelLegendSkeleton;

import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.RenderLiving;
import net.minecraft.ResourceLocation;

public class RenderLegendSkeleton extends RenderLiving {

    public RenderLegendSkeleton() {
        super(new ModelLegendSkeleton(), 0.5F);
    }

    @Override
    protected void setTextures() {
        // The original model's embedded texture is bound by RIC per primitive.
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }

    @Override
    protected void bindEntityTexture(Entity entity) {
        // RIC binds the original embedded texture, so there is no standalone native texture.
    }

    @Override
    protected void renderModelGlowing(
            EntityLivingBase entity,
            float swing,
            float amount,
            float age,
            float headYaw,
            float pitch,
            float scale) {
        // These source projects do not declare a separate native glowing texture.
    }

    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        // The original death clip owns the fall; do not apply the native extra 90-degree roll.
        return 0;
    }
}
