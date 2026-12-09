package cn.wensc.mitemod.legend.render;

import cn.wensc.mitemod.legend.entity.LegendSkeletonType;

import moddedmite.rustedironcore.api.model.blockbench.BlockbenchAnimationSample;
import moddedmite.rustedironcore.api.model.blockbench.BlockbenchModel;

/** Selects the original clip and clock; keyframes and interpolation stay owned by RIC. */
public final class LegendSkeletonAnimations {

    public static BlockbenchAnimationSample select(
            BlockbenchModel model,
            LegendSkeletonType type,
            double ageSeconds,
            boolean walking,
            int attackSequence,
            double attackSeconds,
            double hurtSeconds,
            double deathSeconds) {
        if (deathSeconds >= 0) {
            double length = model.animations().get("death").lengthInSeconds();
            return new BlockbenchAnimationSample(
                    deathSeconds < length ? "death" : "death_loop",
                    deathSeconds < length ? deathSeconds : deathSeconds - length,
                    1);
        }
        if (hurtSeconds >= 0 && hurtSeconds < model.animations().get("hit").lengthInSeconds())
            return new BlockbenchAnimationSample("hit", hurtSeconds, 1);
        String attack = type.attackAnimation(attackSequence);
        if (attackSeconds >= 0 && attackSeconds < model.animations().get(attack).lengthInSeconds())
            return new BlockbenchAnimationSample(attack, attackSeconds, 1);
        return new BlockbenchAnimationSample(walking ? "walk" : "idle", ageSeconds, 1);
    }
}
