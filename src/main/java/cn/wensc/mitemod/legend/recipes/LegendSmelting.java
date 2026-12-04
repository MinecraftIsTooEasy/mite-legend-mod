package cn.wensc.mitemod.legend.recipes;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendItems;
import net.minecraft.FurnaceRecipes;
import net.minecraft.ItemStack;

public class LegendSmelting {
    public static void register() {
        FurnaceRecipes.smelting().addSmelting(LegendBlocks.oreSoul.blockID, new ItemStack(LegendItems.commonSoulIngot));
        FurnaceRecipes.smelting().addSmelting(LegendItems.soulCore.itemID, new ItemStack(LegendItems.burnSoulCore));
    }
}
