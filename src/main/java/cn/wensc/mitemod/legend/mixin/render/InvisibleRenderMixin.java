package cn.wensc.mitemod.legend.mixin.render;

import net.minecraft.EntityLivingBase;
import net.minecraft.Minecraft;
import net.minecraft.RendererLivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 照搬 OLD RendererLivingEntity.passSpecialRender L536-541：
 * 对本地玩家隐身的实体不再渲染名称与额外信息。
 */
@Mixin(RendererLivingEntity.class)
public abstract class InvisibleRenderMixin {
    @Inject(method = "passSpecialRender", at = @At("HEAD"), cancellable = true)
    private void legend$cancelInvisible(EntityLivingBase entity, double x, double y, double z,
                                        CallbackInfo ci) {
        if (entity.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)) {
            ci.cancel();
        }
    }
}
