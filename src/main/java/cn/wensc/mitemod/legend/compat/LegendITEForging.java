package cn.wensc.mitemod.legend.compat;

import cn.wensc.mitemod.legend.block.LegendMaterials;
import net.minecraft.Material;
import net.xiaoyu233.mitemod.miteite.item.recipe.ForgingTableLevel;
import net.xiaoyu233.mitemod.miteite.item.recipe.ForgingTableRecipes;

/** 照搬 MITE-ITE ITEVanillaPlugin：为环刃的 8 种材料，以及魂/紫晶系列工具注册锻造升级配方。 */
public final class LegendITEForging {
    private LegendITEForging() {
    }

    public static void register() {
        register(Material.iron, ForgingTableLevel.IRON, 2);
        register(Material.copper, ForgingTableLevel.IRON, 2);
        register(Material.silver, ForgingTableLevel.IRON, 2);
        register(Material.gold, ForgingTableLevel.IRON, 2);
        register(Material.ancient_metal, ForgingTableLevel.MITHRIL, 2);
        register(Material.mithril, ForgingTableLevel.MITHRIL, 4);
        register(Material.adamantium, ForgingTableLevel.ADAMANTIUM, 6);
        register(LegendMaterials.SOUL, ForgingTableLevel.VIBRANIUM, 9);
        register(LegendMaterials.PURPLE_SOUL, ForgingTableLevel.VIBRANIUM, 9);
    }

    private static void register(Material material, ForgingTableLevel level, int maxLevel) {
        ForgingTableRecipes.registerForgingRecipe(material, level, maxLevel);
    }
}
