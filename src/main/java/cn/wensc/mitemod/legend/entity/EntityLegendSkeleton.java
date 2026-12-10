package cn.wensc.mitemod.legend.entity;

import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntitySkeleton;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;

/** A real, saved and tracked native skeleton with a separate model identity. */
public abstract class EntityLegendSkeleton extends EntitySkeleton {

    private int attackTimeData;
    private int attackSequenceData;
    private int attackSequence;

    // WARRIOR 近战：伤害在攻击动画中段（0.5s=10tick）结算，而不是起手瞬间。
    private Entity pendingAttackTarget;
    private long pendingAttackTick;

    protected EntityLegendSkeleton(World world) {
        super(world);
    }

    public abstract LegendSkeletonType modelType();

    @Override
    public boolean drawBackFaces() {
        // BB planes already contain opposite faces with separate UVs. The native skeleton's
        // two-sided mode draws both at the same depth, making capes, brims and weapon fins fight.
        return false;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.attackTimeData = this.dataWatcher.getNextAvailableId();
        this.dataWatcher.addObject(this.attackTimeData, Integer.MIN_VALUE);
        this.attackSequenceData = this.dataWatcher.getNextAvailableId();
        this.dataWatcher.addObject(this.attackSequenceData, 0);
    }

    @Override
    public int getRandomSkeletonType(World world) {
        return 0;
    }

    @Override
    public void addRandomWeapon() {
        Item weapon =
                this.modelType().isRanged()
                        ? Item.bow
                        : this.modelType() == LegendSkeletonType.GIANT
                                ? Item.clubWood
                                : Item.swordIron;
        this.setCurrentItemOrArmor(0, new ItemStack(weapon));
    }

    @Override
    public EntityDamageResult attackEntityAsMob(Entity target) {
        this.recordAttackAnimation();
        // WARRIOR：动画起手只预约，伤害在中段（0.5s）结算；其他类型保持立即结算
        if (this.modelType() == LegendSkeletonType.WARRIOR && !this.worldObj.isRemote) {
            this.pendingAttackTarget = target;
            this.pendingAttackTick = this.worldObj.getTotalWorldTime() + 10L;
            return new EntityDamageResult(target);
        }
        return super.attackEntityAsMob(target);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.modelType() == LegendSkeletonType.WARRIOR && !this.worldObj.isRemote
                && this.pendingAttackTarget != null) {
            if (this.worldObj.getTotalWorldTime() >= this.pendingAttackTick) {
                Entity target = this.pendingAttackTarget;
                this.pendingAttackTarget = null;
                if (!target.isDead && this.getDistanceToEntity(target) <= 4.0D) {
                    super.attackEntityAsMob(target);
                }
            }
        }
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distance) {
        this.recordAttackAnimation();
        super.attackEntityWithRangedAttack(target, distance);
    }

    protected void recordAttackAnimation() {
        if (!this.worldObj.isRemote) {
            // 每次攻击都重新触发动画：WARRIOR 近战间隔 20tick，旧节流阈值 25tick(1.25s)
            // 导致每隔一次攻击动画被跳过（伤害照常结算），视觉与攻击脱节。
            // 动画被下次攻击提前打断是可接受的（表现为快速连击），比"隔次无动画"正确。
            this.dataWatcher.updateObject(this.attackSequenceData, this.attackSequence++);
            this.dataWatcher.updateObject(
                    this.attackTimeData, (int) this.worldObj.getTotalWorldTime());
        }
    }

    public int attackSequence() {
        return this.dataWatcher.getWatchableObjectInt(this.attackSequenceData);
    }

    public double attackAnimationSeconds(float partialTick) {
        int started = this.dataWatcher.getWatchableObjectInt(this.attackTimeData);
        if (started == Integer.MIN_VALUE) return -1;
        // Subtraction intentionally uses int wrap, matching the synchronized low world-time bits.
        return ((int) this.worldObj.getTotalWorldTime() - started + partialTick) / 20.0;
    }

    @Override
    protected void onDeathUpdate() {
        // Let the source 1.9-second death and 0.5-second resting clip finish. The native method
        // still owns the single XP payout, particles and removal at its original deathTime == 20.
        if (this.deathTime >= 19 && this.deathTime < 48) {
            ++this.deathTime;
            return;
        }
        if (this.deathTime >= 48) this.deathTime = 19;
        super.onDeathUpdate();
    }
}
