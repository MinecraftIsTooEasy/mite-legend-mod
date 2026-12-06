package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;
import net.minecraft.Material;

public class ItemChalcedony extends Item {
    public static ItemChalcedony INSTANCE;

    public ItemChalcedony(int id) {
        super(id, Material.stone, LegendInit.RESOURCE_PREFIX + "item_chalcedony");
        INSTANCE = this;
        this.setUnlocalizedName("chalcedony");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setCraftingDifficultyAsComponent(25.0F);
    }
}
