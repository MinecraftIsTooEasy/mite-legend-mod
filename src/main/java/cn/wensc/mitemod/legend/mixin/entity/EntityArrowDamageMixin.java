package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendAttributes;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonArcher;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.Damage;
import net.minecraft.Entity;
import net.minecraft.EntityArrow;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 照搬 OLD EntityArrow L485-487：箭矢伤害附加射击者的魂环强度与 gemDamage。
 * 弓箭手的箭命中后按 OLD EntityArrow L614-618 附加中毒，等级依赖配置难度。
 */
@Mixin(EntityArrow.class)
public abstract class EntityArrowDamageMixin {
    @Shadow
    public Entity shootingEntity;

    @Redirect(method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Entity;attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;"))
    private EntityDamageResult legend$addSoulBonus(Entity target, Damage damage) {
        if (shootingEntity instanceof EntityLivingBase) {
            EntityLivingBase shooter = (EntityLivingBase) shootingEntity;
            float bonus = (float) LegendLivingData.getSoulRingRateSum(shooter)
                    + ((ILegendAttributes) shooter).getGemDamage();
            damage.setAmount(damage.getAmount() + bonus);
        }

        EntityDamageResult result = target.attackEntityFrom(damage);
        if (!target.worldObj.isRemote
                && shootingEntity instanceof EntityLegendSkeletonArcher
                && target instanceof EntityLivingBase
                && result != null
                && result.entityWasNegativelyAffected()) {
            EntityLivingBase shooter = (EntityLivingBase) shootingEntity;
            int duration = 100 + LegendLivingData.getSoulRingRateSum(shooter) * 10;
            ((EntityLivingBase) target).addPotionEffect(
                    new PotionEffect(Potion.poison.id, duration, LegendConfig.difficulty() + 1));
        }
        return result;
    }
}
