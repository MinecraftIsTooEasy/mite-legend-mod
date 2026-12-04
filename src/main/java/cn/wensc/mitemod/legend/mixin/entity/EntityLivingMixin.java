package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.soul.LegendMobRings;
import net.minecraft.EntityLiving;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityLivingData;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLiving.class)
public abstract class EntityLivingMixin extends EntityLivingBase {
    public EntityLivingMixin(World world) {
        super(world);
    }

    @Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
    private void legend$generateRings(EntityLivingData data, CallbackInfoReturnable<EntityLivingData> cir) {
        LegendMobRings.generate((EntityLivingBase) (Object) this);
    }
}
