package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;

public class ItemCommonSoulIngot extends Item {
    public ItemCommonSoulIngot(int id) {
        super(id, LegendMaterials.SOUL, LegendInit.RESOURCE_PREFIX + "ingots/common_soul");
        this.setUnlocalizedName("ingotCommonSoul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setMaxStackSize(8);
        this.setCraftingDifficultyAsComponent(25.0F);
        this.setXPReward(150);
    }
}
