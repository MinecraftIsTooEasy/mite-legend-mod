package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.block.SoulRingStoneModel;

import moddedmite.rustedironcore.api.model.JsonModelRenderType;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchExpressionEvaluator;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModelRenderer;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModels;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchPose;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchTextureResolver;

/**
 * Shared geometry/textures and one sampled pose per animation time, rather than per placed block.
 */
final class SoulRingModelInstance {

    private final SoulRingStoneModel kind;
    private final BlockbenchModel model;
    private final BlockbenchTextureResolver textures;
    private final SoulRingTierAppearance[] tiers = new SoulRingTierAppearance[7];
    private BlockbenchPose pose;
    private double poseTime = Double.NaN;

    SoulRingModelInstance(SoulRingStoneModel kind, BlockbenchModel model) {
        this.kind = kind;
        this.model = model;
        this.textures = BlockbenchModels.INSTANCE.staticAtlasTextures(model);
        for (int tier = 0; tier < this.tiers.length; tier++)
            this.tiers[tier] = new SoulRingTierAppearance(model, tier);
        if (!kind.isAnimated()) this.pose = model.bindPose();
    }

    void render(int metadata, double seconds, int packedLight) {
        updatePose(seconds);
        BlockbenchModelRenderer.render(
                this.model,
                this.pose,
                this.textures,
                JsonModelRenderType.CUTOUT_MIPPED_ALL,
                packedLight,
                tint -> 0xFFFFFF,
                this.tiers[Math.max(0, Math.min(6, metadata))]);
    }

    void renderBlock(int metadata, double seconds, int packedLight, double x, double y, double z) {
        updatePose(seconds);
        BlockbenchModelRenderer.renderBlock(
                this.model,
                this.pose,
                this.textures,
                JsonModelRenderType.CUTOUT_MIPPED_ALL,
                packedLight,
                tint -> 0xFFFFFF,
                this.tiers[Math.max(0, Math.min(6, metadata))],
                x, y, z);
    }

    private void updatePose(double seconds) {
        if (this.kind.isAnimated() && this.poseTime != seconds) {
            // The supplied animations contain numeric rotation keys only, without timeline effects.
            this.pose =
                    BlockbenchPose.evaluate(
                            this.model,
                            "animation",
                            seconds,
                            BlockbenchExpressionEvaluator.NUMBERS);
            this.poseTime = seconds;
        }
    }
}
