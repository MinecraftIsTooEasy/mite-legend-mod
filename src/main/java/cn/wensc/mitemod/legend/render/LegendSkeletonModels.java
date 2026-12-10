package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.entity.LegendSkeletonType;

import huix.glacier.util.Identifier;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;

import net.minecraft.ResourceManager;
import net.minecraft.ResourceManagerReloadListener;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public final class LegendSkeletonModels implements ResourceManagerReloadListener {

    public static final LegendSkeletonModels INSTANCE = new LegendSkeletonModels();
    private final Map<LegendSkeletonType, SkeletonModelInstance> models =
            new EnumMap<>(LegendSkeletonType.class);

    public static Identifier resource(LegendSkeletonType type) {
        return new Identifier(LegendInit.MOD_ID, type.resourcePath());
    }

    public SkeletonModelInstance get(LegendSkeletonType type) {
        return this.models.computeIfAbsent(type, this::load);
    }

    private SkeletonModelInstance load(LegendSkeletonType type) {
        try {
            BlockbenchModel model = BlockbenchModels.INSTANCE.load(resource(type));
            return new SkeletonModelInstance(model);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot load skeleton model " + resource(type), exception);
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resources) {
        this.models.clear();
    }
}
