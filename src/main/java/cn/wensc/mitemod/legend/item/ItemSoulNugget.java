package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemNugget;

/** 照搬 OLD ItemNugget(Material.soul)：必须继承 ItemNugget，锻魂砧修复材料槽用 instanceof ItemNugget 判定。 */
public class ItemSoulNugget extends ItemNugget {
    public ItemSoulNugget(int id) {
        super(id, LegendMaterials.SOUL);
        this.setUnlocalizedName("soulNugget");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "nuggets/soul");
        this.setCraftingDifficultyAsComponent(LegendMaterials.SOUL_DURABILITY * 100.0F / 9.0F);
    }
}
