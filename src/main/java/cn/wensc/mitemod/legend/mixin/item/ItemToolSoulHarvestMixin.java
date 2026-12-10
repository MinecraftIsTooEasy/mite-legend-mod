package cn.wensc.mitemod.legend.mixin.item;

import cn.wensc.mitemod.legend.block.LegendMaterials;
import net.minecraft.ItemTool;
import net.minecraft.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemTool.class)
public abstract class ItemToolSoulHarvestMixin {
    @Shadow
    private Material effective_material;

    /** OLD ItemTool: Material.soul || Material.purple_soul -> 4.0F，其余材质由原方法处理。 */
    @Inject(method = "getMaterialHarvestEfficiency()F", at = @At("HEAD"), cancellable = true)
    private void legend$getSoulHarvestEfficiency(CallbackInfoReturnable<Float> cir) {
        if (this.effective_material == LegendMaterials.SOUL
                || this.effective_material == LegendMaterials.PURPLE_SOUL) {
            cir.setReturnValue(4.0F);
        }
    }
}
