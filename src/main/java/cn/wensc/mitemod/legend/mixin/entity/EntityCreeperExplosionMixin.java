package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.EntityCreeper;
import net.minecraft.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 照搬 OLD EntityCreeper L163-164：爆炸半径与强度附加魂环强度和 gemDamage。
 */
@Mixin(EntityCreeper.class)
public abstract class EntityCreeperExplosionMixin {
    @Shadow
    protected float explosionRadius;

    private float legend$bonus() {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        return ((float) LegendLivingData.getSoulRingRateSum(self)
                + ((ILegendAttributes) self).getGemDamage()) * 0.25F;
    }

    @Redirect(method = "onUpdate",
            at = @At(value = "FIELD", target = "Lnet/minecraft/EntityCreeper;explosionRadius:F", ordinal = 0))
    private float legend$boostExplosionRadius(EntityCreeper creeper) {
        return this.explosionRadius + legend$bonus();
    }

    @Redirect(method = "onUpdate",
            at = @At(value = "FIELD", target = "Lnet/minecraft/EntityCreeper;explosionRadius:F", ordinal = 1))
    private float legend$boostExplosionPower(EntityCreeper creeper) {
        return this.explosionRadius + legend$bonus();
    }
}
