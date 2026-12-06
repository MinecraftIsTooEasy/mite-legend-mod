package cn.wensc.mitemod.legend.block;

import net.minecraft.BlockAnvil;
import net.minecraft.CreativeTabs;

public class BlockSoulAnvil extends BlockAnvil {
    public BlockSoulAnvil(int id) {
        super(id, LegendMaterials.SOUL);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }
}
