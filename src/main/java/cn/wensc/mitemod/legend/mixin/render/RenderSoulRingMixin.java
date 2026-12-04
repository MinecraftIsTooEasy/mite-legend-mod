package cn.wensc.mitemod.legend.mixin.render;

import cn.wensc.mitemod.legend.render.LegendRender;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.Render;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Render.class)
public abstract class RenderSoulRingMixin {
    @Inject(method = "doRenderShadowAndFire", at = @At("RETURN"))
    private void legend$renderSoulRings(Entity entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (entity instanceof EntityLivingBase) {
            LegendRender.render((EntityLivingBase) entity, x, y, z);
        }
    }
}
