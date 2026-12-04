package cn.wensc.mitemod.legend.world;

import moddedmite.rustedironcore.api.world.Dimension;
import moddedmite.rustedironcore.api.world.MinableWorldGen;
import net.minecraft.World;

import java.util.Random;

public class WorldGenSoulOre extends MinableWorldGen {
    public WorldGenSoulOre(int blockId, int veinSize) {
        super(blockId, veinSize);
        setMinVeinHeight(BOTTOM_HEIGHT);
        setMaxVeinHeight(ROOF_HEIGHT);
        // 照搬 OLD WorldGenMinable L300：下层世界 75% 落在高海拔 140~254
        setRandomVeinHeight((world, random, gen) -> random.nextFloat() < 0.75F
                ? 140 + random.nextInt(115)
                : random.nextInt(256));
    }

    // 照搬 OLD WorldGenMinable L121-125：下层世界 oreSoul 必须距出生点 >=1000000（坐标×10）
    // RIC 的 OreGenerationHandler 走 decorator.genMinable → 四参 generate，必须覆写这个版本
    @Override
    public boolean generate(World world, Random random, int x, int y, int z, boolean veinSizeIncreasesWithDepth) {
        if (Dimension.fromWorld(world) == Dimension.UNDERWORLD) {
            long maxCoord = Math.max(Math.abs((long) x) * 10, Math.abs((long) z) * 10);
            if (maxCoord < 1000000L) return false;
        }
        return super.generate(world, random, x, y, z, veinSizeIncreasesWithDepth);
    }
}
