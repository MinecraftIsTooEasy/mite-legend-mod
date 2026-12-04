package cn.wensc.mitemod.legend.entity;

import cn.wensc.mitemod.legend.soul.LegendLivingData;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.EntityThrowable;
import net.minecraft.EntityLivingBase;
import net.minecraft.Item;
import net.minecraft.RaycastCollision;
import net.minecraft.World;

public class EntitySoulSkillHealthAbsorb extends EntityThrowable
{
    public EntitySoulSkillHealthAbsorb(World par1World)
    {
        super(par1World);
    }

    public EntitySoulSkillHealthAbsorb(World par1World, EntityLivingBase par2EntityLivingBase)
    {
        super(par1World, par2EntityLivingBase);
    }

    public EntitySoulSkillHealthAbsorb(World par1World, double par2, double par4, double par6)
    {
        super(par1World, par2, par4, par6);
    }

    @Override
    public void onImpact(RaycastCollision rc)
    {
        if (rc.isEntity())
        {
            rc.getEntityHit().attackEntityFrom((new Damage(DamageSource.causeThrownDamage(this, this.getThrower()), 1.0F)).setKnockbackOnly());
            if (!this.worldObj.isRemote)
            {
                if(rc.getEntityHit() instanceof EntityLivingBase) {
                    EntityLivingBase entityLivingBase = (EntityLivingBase) rc.getEntityHit();
                    float num = Math.max(Math.min(entityLivingBase.getHealth(), (float) LegendLivingData.getSoulRingRateSum(this.getThrower())), 1f);
                    entityLivingBase.attackEntityFrom(new Damage(DamageSource.causeThrownDamage(this, this.getThrower()), num));
                    if (this.getThrower() != null)
                    {
                        this.getThrower().heal(num);
                    }
                    this.setDead();
                }
            }
        }
    }

    public Item getModelItem()
    {
        return Item.snowball;
    }
}
