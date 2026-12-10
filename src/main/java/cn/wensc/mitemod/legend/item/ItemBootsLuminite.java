package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemBoots;
import net.minecraft.Material;

/** 照搬 OLD Item.bootsPurpleSoul（id2103, Material.purple_soul）：原版护甲模型 + 紫晶材质层，无自定义模型。
 *  基础防护 20 由 LegendMaterials.PURPLE_SOUL 的 IArmorMaterial 统一提供。 */
public class ItemBootsLuminite extends ItemBoots {
    public ItemBootsLuminite(int id, Material material, boolean chain) {
        super(id, material, chain);
        this.setUnlocalizedName("boots_purple_soul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "purple_soul_boots");
    }
}
