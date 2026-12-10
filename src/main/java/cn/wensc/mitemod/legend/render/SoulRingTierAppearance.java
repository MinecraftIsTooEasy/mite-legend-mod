package cn.wensc.mitemod.legend.render;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchAppearance;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchNode;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchTexture;

/** The source projects contain seven equal-size textures and use slot zero on every face. */
public final class SoulRingTierAppearance implements BlockbenchAppearance {

    private final BlockbenchTexture texture;

    public SoulRingTierAppearance(BlockbenchModel model, int metadata) {
        this.texture = model.textures().get(Math.max(0, Math.min(6, metadata)));
    }

    @Override
    public BlockbenchTexture texture(BlockbenchNode node, BlockbenchTexture original) {
        return this.texture;
    }
}
