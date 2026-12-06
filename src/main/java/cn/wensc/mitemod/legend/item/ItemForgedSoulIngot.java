package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;

public class ItemForgedSoulIngot extends Item {
    public ItemForgedSoulIngot(int id) {
        super(id, LegendMaterials.SOUL, LegendInit.RESOURCE_PREFIX + "ingots/soul");
        this.setUnlocalizedName("ingotSoul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setMaxStackSize(8);
        this.setCraftingDifficultyAsComponent(LegendMaterials.SOUL_DURABILITY * 100.0F);
        this.setXPReward(150);
    }
}
