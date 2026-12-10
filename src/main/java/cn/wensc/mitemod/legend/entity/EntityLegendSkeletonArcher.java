package cn.wensc.mitemod.legend.entity;

import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.EntityArrow;
import net.minecraft.EntityLivingBase;
import net.minecraft.Item;
import net.minecraft.World;

public class EntityLegendSkeletonArcher extends EntityLegendSkeleton {

    public EntityLegendSkeletonArcher(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.ARCHER;
    }

    /** 照搬 OLD EntitySkeletonArcher：难度影响箭矢散布与伤害；毒箭等级在命中时按难度结算。 */
    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        this.recordAttackAnimation();

        EntityArrow arrow = new EntityArrow(
                this.worldObj,
                this,
                target,
                1.6F,
                (float) (14 - this.worldObj.difficultySetting * 4),
                this.isLongdead() ? Item.arrowAncientMetal : Item.arrowRustedIron,
                false);

        int power = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, this.getHeldItemStack());
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, this.getHeldItemStack());
        double damage = (double) (distanceFactor * 2.0F)
                + this.rand.nextGaussian() * 0.25D
                + (double) ((float) this.worldObj.difficultySetting * 0.11F);
        arrow.setDamage(damage);

        if (power > 0) {
            arrow.setDamage(arrow.getDamage() + (double) power * 0.5D + 0.5D);
        }
        if (punch > 0) {
            arrow.setKnockbackStrength(punch);
        }
        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, this.getHeldItemStack()) > 0
                || this.getSkeletonType() == 1
                || this.isBurning() && this.rand.nextInt(3) == 0) {
            arrow.setFire(100);
        }

        this.playSound("random.bow", 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        this.worldObj.spawnEntityInWorld(arrow);
    }
}
