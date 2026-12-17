package cn.wensc.mitemod.legend.mixin.item;

import cn.wensc.mitemod.legend.block.BlockSoulRingStone;
import cn.wensc.mitemod.legend.item.ItemBagua;
import cn.wensc.mitemod.legend.item.ItemBaguaBox;
import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.Block;
import net.minecraft.IRecipe;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.RecipeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 让八卦与升灵祭坛系列配方按各自等级对应的材质判断工作台等级门槛。 */
@Mixin(RecipeHelper.class)
public abstract class RecipeHelperBaguaMixin {
    @Inject(method = "addRecipe", at = @At("RETURN"))
    private static void legend$setBaguaRecipeWorkbenchTier(IRecipe recipe, boolean include, CallbackInfo ci) {
        ItemStack output = recipe.getRecipeOutput();
        if (output == null) return;
        Item item = output.getItem();
        if (item instanceof ItemBaguaBox) {
            int level = output.getItemSubtype();
            if (level >= 0 && level < LegendItems.BAGUA_MATERIALS.length) {
                recipe.setMaterialToCheckToolBenchHardnessAgainst(LegendItems.BAGUA_MATERIALS[level]);
            }
        } else if (item instanceof ItemBagua) {
            recipe.setMaterialToCheckToolBenchHardnessAgainst(((ItemBagua) item).effective_material);
        } else if (item instanceof ItemBlock) {
            Block block = ((ItemBlock) item).getBlock();
            if (block instanceof BlockSoulRingStone) {
                int tier = output.getItemSubtype();
                if (tier >= 0 && tier < LegendItems.BAGUA_MATERIALS.length) {
                    recipe.setMaterialToCheckToolBenchHardnessAgainst(LegendItems.BAGUA_MATERIALS[tier]);
                }
            }
        }
    }
}
