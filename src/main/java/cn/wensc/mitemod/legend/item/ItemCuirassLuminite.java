package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemCuirass;
import net.minecraft.Material;

/** 照搬 OLD Item.platePurpleSoul（id2101, Material.purple_soul）：原版护甲模型 + 紫晶材质层，无自定义模型。
 *  基础防护 20 由 LegendMaterials.PURPLE_SOUL 的 IArmorMaterial 统一提供。 */
public class ItemCuirassLuminite extends ItemCuirass {
    public ItemCuirassLuminite(int id, Material material, boolean chain) {
        super(id, material, chain);
        this.setUnlocalizedName("plate_purple_soul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "purple_soul_chestplate");
    }
}
