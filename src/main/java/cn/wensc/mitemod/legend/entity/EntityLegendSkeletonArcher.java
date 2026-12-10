package cn.wensc.mitemod.legend.entity;

import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.EntityArrow;
import net.minecraft.EntityLivingBase;
import net.minecraft.Item;
import net.minecraft.World;

public class EntityLegendSkeletonArcher extends EntityLegendSkeleton {

    /** Skeleton_Archer.bbmodel 的放箭帧约在 1.45~1.55 秒，取中点 1.5 秒。 */
    private static final long ARROW_RELEASE_DELAY_TICKS = 30L;

    private EntityLivingBase pendingArrowTarget;
    private long pendingArrowTick;

    public EntityLegendSkeletonArcher(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.ARCHER;
    }

    /** 照搬 OLD EntitySkeletonArcher 的箭矢参数，但把实际放箭对齐到拉弓动画的放箭帧。 */
    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        this.recordAttackAnimation();
        if (!this.worldObj.isRemote) {
            this.pendingArrowTarget = target;
            this.pendingArrowTick = this.worldObj.getTotalWorldTime() + ARROW_RELEASE_DELAY_TICKS;
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote || this.pendingArrowTarget == null) return;

        EntityLivingBase target = this.pendingArrowTarget;
        if (this.isDead || target.isDead) {
            this.pendingArrowTarget = null;
            return;
        }

        if (this.worldObj.getTotalWorldTime() >= this.pendingArrowTick) {
            this.pendingArrowTarget = null;
            this.spawnPoisonArrow(target, this.getDistanceToEntity(target));
        }
    }

    private void spawnPoisonArrow(EntityLivingBase target, float distanceFactor) {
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

        this.alignArrowToBow(arrow);
        this.playSound("random.bow", 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        this.worldObj.spawnEntityInWorld(arrow);
    }

    /** 原生 EntityArrow 从眼高/身体中心生成；按箭矢朝向把起点移到弓口附近。 */
    private void alignArrowToBow(EntityArrow arrow) {
        float yaw = arrow.rotationYaw * 0.017453292F;
        double forwardX = Math.sin(yaw);
        double forwardZ = -Math.cos(yaw);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);
        double forward = 0.45D;
        double right = 0.30D;
        double down = 0.35D;
        arrow.setPosition(
                this.posX + forwardX * forward + rightX * right,
                this.posY + this.getEyeHeight() - 0.1D - down,
                this.posZ + forwardZ * forward + rightZ * right);
    }
}
