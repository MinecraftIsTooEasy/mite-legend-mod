package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.Item;

public class ItemBurnSoulCore extends Item {
    public ItemBurnSoulCore(int id) {
        super(id, LegendMaterials.SOUL, LegendInit.RESOURCE_PREFIX + "burn_soul_core");
        this.setCraftingDifficultyAsComponent(25.0F);
        this.setFull3D();
        this.setUnlocalizedName("burn_soul_core");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
    }
}
