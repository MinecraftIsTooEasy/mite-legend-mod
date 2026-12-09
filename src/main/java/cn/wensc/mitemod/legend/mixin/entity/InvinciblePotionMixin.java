package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.potion.LegendPotions;
import net.minecraft.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 照搬 OLD EntityLivingBase.setHealth L1475-1479：无敌药水效果下致死伤害锁血为 1。 */
@Mixin(EntityLivingBase.class)
public abstract class InvinciblePotionMixin {

    @ModifyVariable(
            method = "setHealth(FZLnet/minecraft/EnumEntityFX;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private float legend$invincibleLockHealth(float health) {
        if (health <= 0 && LegendPotions.invincible != null
                && ((EntityLivingBase) (Object) this).getActivePotionEffect(LegendPotions.invincible) != null) {
            return 1.0F;
        }
        return health;
    }
}
