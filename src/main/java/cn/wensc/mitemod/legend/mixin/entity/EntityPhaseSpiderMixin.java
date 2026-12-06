package cn.wensc.mitemod.legend.mixin.entity;

import cn.wensc.mitemod.legend.config.LegendConfig;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPhaseSpider;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 照搬 OLD EntityPhaseSpider.attackEntityAsMob：难度 3 必附加负面药水，难度 2 仅下界附加。 */
@Mixin(EntityLivingBase.class)
public abstract class EntityPhaseSpiderMixin {
    private static final Potion[] LEGEND_POTIONS = {
            Potion.poison, Potion.moveSlowdown, Potion.blindness
    };

    @Inject(method = "attackEntityAsMob", at = @At("RETURN"))
    private void legend$applyDifficultyPotion(Entity target,
                                              CallbackInfoReturnable<EntityDamageResult> cir) {
        if (!((Object) this instanceof EntityPhaseSpider)) return;
        int difficulty = LegendConfig.difficulty();
        if (difficulty < 2) return;

        EntityPhaseSpider self = (EntityPhaseSpider) (Object) this;
        if (difficulty == 2 && !self.worldObj.isUnderworld()) return;

        EntityDamageResult result = cir.getReturnValue();
        if (result == null || result.entityWasDestroyed()) return;
        if (!(target instanceof EntityLivingBase)) return;

        Potion potion = LEGEND_POTIONS[self.worldObj.rand.nextInt(LEGEND_POTIONS.length)];
        ((EntityLivingBase) target).addPotionEffect(new PotionEffect(potion.id, 240, 0));
    }
}
