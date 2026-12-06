package cn.wensc.mitemod.legend.block;

import moddedmite.rustedironcore.api.block.WorkbenchBlock;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Material;

public class BlockSoulWorkbench extends WorkbenchBlock {
    private Icon workbenchIconTop;

    public BlockSoulWorkbench(int id) {
        super(id, LegendMaterials.SOUL, Float.MAX_VALUE, Material.adamantium);
    }

    @Override
    public Icon getIcon(int side, int metadata) {
        if (side == 0) {
            return net.minecraft.Block.planks.getBlockTextureFromSide(side);
        }
        if (side == 1) {
            return this.workbenchIconTop;
        }
        return side == 2 || side == 3 ? this.my_front_icon : this.my_side_icon;
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.workbenchIconTop = register.registerIcon("crafting_table_top");
        this.my_front_icon = register.registerIcon("mite_legend:crafting_table/soul/front");
        this.my_side_icon = register.registerIcon("mite_legend:crafting_table/soul/side");
    }
}
