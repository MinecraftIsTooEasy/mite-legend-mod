package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.block.SoulRingStoneModel;

import huix.glacier.util.Identifier;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;

import net.minecraft.ResourceManager;
import net.minecraft.ResourceManagerReloadListener;
import net.minecraft.World;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public final class LegendSoulRingModels implements ResourceManagerReloadListener {

    public static final LegendSoulRingModels INSTANCE = new LegendSoulRingModels();
    private final Map<SoulRingStoneModel, SoulRingModelInstance> models =
            new EnumMap<>(SoulRingStoneModel.class);

    public static Identifier resource(SoulRingStoneModel model) {
        return new Identifier(LegendInit.MOD_ID, model.resourcePath());
    }

    public static double animationSeconds(World world, float partialTicks) {
        // Both original animations loop every 40 ticks. World time also respects game pause.
        return (world.getTotalWorldTime() % 40L + partialTicks) / 20.0;
    }

    public void render(SoulRingStoneModel kind, int metadata, double seconds, int packedLight) {
        this.models.computeIfAbsent(kind, this::load).render(metadata, seconds, packedLight);
    }

    public void renderBlock(
            SoulRingStoneModel kind, int metadata, double seconds, int packedLight,
            double x, double y, double z) {
        this.models.computeIfAbsent(kind, this::load).renderBlock(metadata, seconds, packedLight, x, y, z);
    }

    private SoulRingModelInstance load(SoulRingStoneModel kind) {
        try {
            return new SoulRingModelInstance(kind, BlockbenchModels.INSTANCE.load(resource(kind)));
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot load soul ring model " + resource(kind), exception);
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resources) {
        this.models.clear();
    }

    public void onWorldChange() {
        this.models.clear();
    }
}
