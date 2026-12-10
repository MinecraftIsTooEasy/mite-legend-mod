package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.potion.LegendPotions;
import net.minecraft.EntityLivingBase;
import net.minecraft.EnumParticle;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 照搬 OLD EntityLivingBase：无敌药水效果下致死伤害锁血为 1，
 * 并抑制 updatePotionEffects 产生的药水粒子。
 */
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

    @Redirect(method = "updatePotionEffects",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/World;spawnParticle(Lnet/minecraft/EnumParticle;DDDDDD)V"))
    private void legend$suppressInvinciblePotionParticles(World world, EnumParticle particle,
                                                          double x, double y, double z,
                                                          double velocityX, double velocityY, double velocityZ) {
        if (LegendPotions.invincible != null
                && ((EntityLivingBase) (Object) this)
                        .getActivePotionEffect(LegendPotions.invincible) != null) {
            return;
        }
        world.spawnParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
    }
}
