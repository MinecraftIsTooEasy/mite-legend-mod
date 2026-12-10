package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemSword;

/** 照搬 OLD ItemSevenStarDragonSword（id2076, Material.purple_soul）。
 *  OLD 里"紫晶剑"实际注册并使用的是这个类（不是未注册的 ItemLuminiteSword）。
 *  渲染由 RIC EquipmentModels 注册，物品类只保留战斗属性。 */
public class ItemSevenStarDragonSword extends ItemSword {
    public ItemSevenStarDragonSword(int id) {
        super(id, LegendMaterials.PURPLE_SOUL);
        this.setUnlocalizedName("seven_star_dragon_sword");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "seven_star_dragon_sword");
    }
}
