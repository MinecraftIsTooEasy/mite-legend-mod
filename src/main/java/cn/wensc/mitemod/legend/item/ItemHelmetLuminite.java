package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemHelmet;
import net.minecraft.Material;

/** 照搬 OLD ItemHelmetLuminite（id2100, Material.purple_soul）。渲染由 RIC EquipmentModels.registerArmor 绑定。 */
public class ItemHelmetLuminite extends ItemHelmet {
    public ItemHelmetLuminite(int id, Material material, boolean chain) {
        super(id, material, chain);
        this.setUnlocalizedName("helmet_purple_soul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "purple_soul_helmet");
    }
}
