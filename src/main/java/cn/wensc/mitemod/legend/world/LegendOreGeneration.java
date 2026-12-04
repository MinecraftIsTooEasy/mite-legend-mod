package cn.wensc.mitemod.legend.world;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import moddedmite.rustedironcore.api.event.events.OreGenerationRegisterEvent;
import moddedmite.rustedironcore.api.world.Dimension;
import moddedmite.rustedironcore.api.world.MinableWorldGen;

public class LegendOreGeneration {
    public static void register(OreGenerationRegisterEvent event) {
        MinableWorldGen generator = new MinableWorldGen(LegendBlocks.oreChalcedony.blockID, 3);
        generator.setMinVeinHeight(MinableWorldGen.BOTTOM_HEIGHT);
        generator.setMaxVeinHeight(MinableWorldGen.ROOF_HEIGHT);
        generator.setRandomVeinHeight((world, random, gen) -> {
            float relativeHeight;
            if (random.nextInt(4) == 0) {
                relativeHeight = random.nextFloat() * 0.5F + 0.5F;
            } else {
                do {
                    relativeHeight = random.nextFloat();
                } while (relativeHeight >= random.nextFloat());
            }
            int minHeight = gen.getMinVeinHeight(world);
            int heightRange = gen.getMaxVeinHeight(world) - minHeight + 1;
            return minHeight + (int) (relativeHeight * heightRange);
        });
        // 照搬 OLD BiomeDecorator.generateOres 的原始 frequency；下层世界的 ×2 由
        // OreGenerationHandler → decorator.genMinable 内部完成，不能在这里重复加倍。
        event.register(Dimension.OVERWORLD, generator, 30);
        event.register(Dimension.UNDERWORLD, generator, 10);

        MinableWorldGen soulOre = new WorldGenSoulOre(LegendBlocks.oreSoul.blockID, 3);
        event.register(Dimension.UNDERWORLD, soulOre, 3);

        // 照搬 OLD ChunkProviderHell L526-535：地狱 50% 概率、脉2~3、高36~105、替换地狱岩
        event.register(Dimension.NETHER, new WorldGenSoulOreNether(LegendBlocks.oreSoul.blockID), 1);
    }
}
