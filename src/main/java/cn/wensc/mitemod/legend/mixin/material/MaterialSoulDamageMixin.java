package cn.wensc.mitemod.legend.mixin.material;

import cn.wensc.mitemod.legend.block.LegendMaterials;
import net.minecraft.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Material.class)
public abstract class MaterialSoulDamageMixin {
    @Inject(method = "getDamageVsEntity()F", at = @At("HEAD"), cancellable = true)
    private void legend$getSoulDamageVsEntity(CallbackInfoReturnable<Float> cir) {
        if ((Object) this == LegendMaterials.SOUL) {
            cir.setReturnValue(7.0F);
        }
    }
}
