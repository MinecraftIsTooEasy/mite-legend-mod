package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemNugget;

/** 照搬 OLD Item.purpleSoulNugget（id2099, ItemNugget + Material.purple_soul）。
 *  必须继承 ItemNugget：锻魂砧修复材料槽用 ItemStack.isRepairItem()（instanceof ItemNugget）判定能否放入。 */
public class ItemPurpleSoulNugget extends ItemNugget {
    public ItemPurpleSoulNugget(int id) {
        super(id, LegendMaterials.PURPLE_SOUL);
        this.setUnlocalizedName("purple_soul_nugget");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "nuggets/purple_soul");
        this.setCraftingDifficultyAsComponent(LegendMaterials.SOUL_DURABILITY * 100.0F / 9.0F);
    }
}
