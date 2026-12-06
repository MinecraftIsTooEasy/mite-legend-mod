package cn.wensc.mitemod.legend.recipes;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendItems;
import moddedmite.rustedironcore.property.ItemProperties;
import net.minecraft.FurnaceRecipes;
import net.minecraft.Item;
import net.minecraft.ItemStack;

public class LegendSmelting {
    public static void register() {
        FurnaceRecipes.smelting().addSmelting(LegendBlocks.oreSoul.blockID, new ItemStack(LegendItems.commonSoulIngot));
        FurnaceRecipes.smelting().addSmelting(LegendItems.soulCore.itemID, new ItemStack(LegendItems.burnSoulCore));
        // 照搬 OLD TileEntityFurnace.getHeatLevelRequired L332：魂矿与魂核都需 4 级热度
        ItemProperties.HeatLevelRequired.register(Item.getItem(LegendBlocks.oreSoul), 4);
        ItemProperties.HeatLevelRequired.register(LegendItems.soulCore, 4);
    }
}
