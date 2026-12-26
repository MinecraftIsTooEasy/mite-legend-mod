package cn.wensc.mitemod.legend.recipes;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendItems;
import moddedmite.rustedironcore.api.event.Handlers;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.TileEntityFurnace;

public class LegendSmelting {
    public static void register() {
        // 等方块物品注册完成后，再用实际的 ItemBlock 登记热度和配方。
        Handlers.Smelting.register(event -> {
            event.register(Item.getItem(LegendBlocks.oreSoul), new ItemStack(LegendItems.commonSoulIngot),
                    TileEntityFurnace.HEAT_LEVEL_BLAZE_ROD);
            event.register(LegendItems.soulCore, new ItemStack(LegendItems.burnSoulCore),
                    TileEntityFurnace.HEAT_LEVEL_BLAZE_ROD);
        });
    }
}
