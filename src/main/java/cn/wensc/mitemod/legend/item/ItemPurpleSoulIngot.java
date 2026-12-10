package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;

/** 照搬 OLD Item.ingotPurpleSoul（id2098, setXPReward(150)）。 */
public class ItemPurpleSoulIngot extends Item {
    public ItemPurpleSoulIngot(int id) {
        super(id, LegendMaterials.PURPLE_SOUL, LegendInit.RESOURCE_PREFIX + "ingots/purple_soul");
        this.setUnlocalizedName("ingot_purple_soul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setXPReward(150);
        // 照搬 OLD ItemIngot：最大堆叠 8、组件难度 = durability * 100
        this.setMaxStackSize(8);
        this.setCraftingDifficultyAsComponent(LegendMaterials.SOUL_DURABILITY * 100.0F);
    }
}
