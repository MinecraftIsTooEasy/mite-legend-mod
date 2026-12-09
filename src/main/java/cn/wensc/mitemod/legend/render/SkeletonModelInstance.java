package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.entity.EntityLegendSkeleton;

import moddedmite.rustedironcore.api.model.JsonModelRenderType;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchAnimationSample;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchAppearance;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchExpressionEvaluator;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModelRenderer;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchPose;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchRenderContext;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchTextureResolver;

import java.util.List;

public final class SkeletonModelInstance {

    private final BlockbenchModel model;
    private final BlockbenchTextureResolver textures;
    private BlockbenchAnimationSample lastSample;
    private BlockbenchPose lastPose;

    SkeletonModelInstance(BlockbenchModel model) {
        this.model = model;
        this.textures = BlockbenchModels.INSTANCE.textures(model);
    }

    public void render(
            EntityLegendSkeleton entity, float partialTick, float limbAmount, int color) {
        BlockbenchAnimationSample sample =
                LegendSkeletonAnimations.select(
                        this.model,
                        entity.modelType(),
                        (entity.ticksExisted + partialTick) / 20.0,
                        limbAmount > 0.01F,
                        entity.attackSequence(),
                        entity.attackAnimationSeconds(partialTick),
                        entity.hurtTime > 0
                                ? (entity.maxHurtTime - entity.hurtTime + partialTick) / 20.0
                                : -1,
                        entity.deathTime > 0 ? (entity.deathTime + partialTick) / 20.0 : -1);
        if (!sample.equals(this.lastSample)) {
            this.lastPose =
                    BlockbenchPose.evaluate(
                            this.model, List.of(sample), BlockbenchExpressionEvaluator.NUMBERS);
            this.lastSample = sample;
        }
        BlockbenchModelRenderer.render(
                this.model,
                this.lastPose,
                this.textures,
                color >>> 24 == 255
                        ? JsonModelRenderType.CUTOUT_MIPPED_ALL
                        : JsonModelRenderType.TRANSLUCENT,
                entity.getBrightnessForRender(partialTick),
                tint -> 0xFFFFFF,
                BlockbenchAppearance.DEFAULT,
                BlockbenchRenderContext.DEFAULT,
                color);
    }
}
