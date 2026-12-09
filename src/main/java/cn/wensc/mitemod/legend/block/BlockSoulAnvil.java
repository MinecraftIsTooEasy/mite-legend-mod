package cn.wensc.mitemod.legend.block;

import cn.wensc.mitemod.legend.register.LegendCreativeTabs;
import net.minecraft.BlockAnvil;

public class BlockSoulAnvil extends BlockAnvil {
    public BlockSoulAnvil(int id) {
        super(id, LegendMaterials.SOUL);
        this.setCreativeTab(LegendCreativeTabs.tabLegendBlock);
    }
}
