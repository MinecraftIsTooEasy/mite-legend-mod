package cn.wensc.mitemod.legend.compat;

import cn.wensc.mitemod.legend.block.BlockSoulRingStone;

import net.minecraft.Block;
import net.minecraft.EntityPlayer;

import tschipp.carryon.api.CarryOnPlugin;

public class LegendCarryOnPlugin implements CarryOnPlugin {

    @Override
    public boolean denyCarryBlock(EntityPlayer player, Block block, int metadata) {
        // These blocks participate in ascension structures and position-bound player timers.
        return block instanceof BlockSoulRingStone;
    }
}
