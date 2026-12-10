package cn.wensc.mitemod.legend.item;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.LegendMaterials;
import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.ItemPickaxe;
import net.minecraft.Material;

/** 照搬 OLD ItemPickaxePurpleSoul（id2104, Material.purple_soul + 7 种有效材料）。 */
public class ItemPickaxePurpleSoul extends ItemPickaxe {
    public ItemPickaxePurpleSoul(int id, Material material) {
        super(id, material);
        this.addMaterialsEffectiveAgainst(new Material[] {
                Material.materialCarpet, Material.cloth, Material.tree_leaves,
                Material.plants, Material.pumpkin, Material.vine, Material.web
        });
        this.setUnlocalizedName("pickaxe_purple_soul");
        this.setCreativeTab(LegendCreativeTabs.tabLegendItem);
        this.setTextureName(LegendInit.RESOURCE_PREFIX + "purple_soul_pickaxe");
    }
}
