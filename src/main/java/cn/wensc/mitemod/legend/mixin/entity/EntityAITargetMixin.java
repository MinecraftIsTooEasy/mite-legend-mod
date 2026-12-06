package cn.wensc.mitemod.legend.mixin.entity;

import net.minecraft.EntityAITarget;
import net.minecraft.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 照搬 OLD EntityAITarget.isSuitableTarget L136-140：怪物索敌时跳过隐身目标。
 */
@Mixin(EntityAITarget.class)
public abstract class EntityAITargetMixin {
    @Inject(method = "isSuitableTarget", at = @At("HEAD"), cancellable = true)
    private void legend$skipInvisibleTarget(EntityLivingBase target, boolean par2,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (target != null && target.isInvisible()) {
            cir.setReturnValue(false);
        }
    }
}
