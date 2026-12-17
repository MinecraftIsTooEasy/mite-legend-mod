package cn.wensc.mitemod.legend.mixin.item;

import cn.wensc.mitemod.legend.block.LegendMaterials;
import net.minecraft.Item;
import net.minecraft.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MITE-Extreme 的 ContainerRepair 修复/附魔逻辑会直接读取 getHardestMetalMaterial().durability。
 * 锻魂/紫晶材质不是原版定义的 metal，这里在原本返回 null 时补上材质，
 * 避免紫晶装备（如紫晶镐）放入铁砧时 NPE，并让它们按最高等级计算附魔。
 */
@Mixin(Item.class)
public abstract class ItemSoulMetalMaterialMixin {
    @Inject(method = "getHardestMetalMaterial", at = @At("RETURN"), cancellable = true)
    private void legend$soulAsMetalMaterial(CallbackInfoReturnable<Material> cir) {
        if (cir.getReturnValue() != null) return;
        Item self = (Item) (Object) this;
        if (self.hasMaterial(LegendMaterials.PURPLE_SOUL)) {
            cir.setReturnValue(LegendMaterials.PURPLE_SOUL);
        } else if (self.hasMaterial(LegendMaterials.SOUL)) {
            cir.setReturnValue(LegendMaterials.SOUL);
        }
    }
}
