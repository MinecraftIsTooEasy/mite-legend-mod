package cn.wensc.mitemod.legend.world;

import moddedmite.rustedironcore.api.world.MinableWorldGen;
import net.minecraft.Block;
import net.minecraft.World;

import java.util.Random;

/**
 * 照搬 OLD ChunkProviderHell.java L526-535：
 * 50% 概率、脉大小 2~3、高度 36~105、替换 netherrack。
 */
public class WorldGenSoulOreNether extends MinableWorldGen {
    public WorldGenSoulOreNether(int blockId) {
        super(blockId, 2, Block.netherrack.blockID);
        setMinVeinHeight(36);
        setMaxVeinHeight(105);
        setRandomVeinHeight((world, random, gen) -> 36 + random.nextInt(70));
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z, boolean increasesWithDepth) {
        if (random.nextInt(2) != 0) return false;
        // OLD: 2 + rand.nextInt(2) → 脉大小 2 或 3
        this.numberOfBlocks = 2 + random.nextInt(2);
        return super.generate(world, random, x, y, z, increasesWithDepth);
    }
}
