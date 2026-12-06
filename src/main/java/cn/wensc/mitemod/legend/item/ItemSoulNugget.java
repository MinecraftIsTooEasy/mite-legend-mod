package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;

public class ItemSoulNugget extends Item {
    public ItemSoulNugget(int id) {
        super(id, LegendMaterials.SOUL, LegendInit.RESOURCE_PREFIX + "nuggets/soul");
        this.setUnlocalizedName("soulNugget");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setCraftingDifficultyAsComponent(LegendMaterials.SOUL_DURABILITY * 100.0F / 9.0F);
    }
}
