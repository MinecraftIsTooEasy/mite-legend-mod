package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.api.ILegendMob;
import cn.wensc.mitemod.legend.soul.LegendLivingData;
import cn.wensc.mitemod.legend.soul.LegendMobRings;
import cn.wensc.mitemod.legend.soul.SoulRingSkillType;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityLivingData;
import net.minecraft.EntityMob;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLiving.class)
public abstract class EntityLivingMixin extends EntityLivingBase {
    public EntityLivingMixin(World world) {
        super(world);
    }

    @Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
    private void legend$generateRings(EntityLivingData data, CallbackInfoReturnable<EntityLivingData> cir) {
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        if (entity instanceof EntityMob && !LegendMobRings.isBoss(entity)) LegendMobRings.generate(entity);
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void legend$tickMobSkills(CallbackInfo ci) {
        if (!((Object) this instanceof EntityMob mob) || worldObj.isRemote || ticksExisted % 20 != 0) return;
        SoulRingSkillType.tickRingCooldowns(((ILegendMob) mob).getLegendMobRings());
        EntityLivingBase target = mob.getTarget();
        if (target != null && mob.getDistanceToEntity(target) <= 8.0D && mob.canSeeTarget(true)
                && LegendLivingData.getSoulRingRateSum(mob) > 0) {
            LegendMobRings.castFirstReady(mob, target);
        }
    }
}
