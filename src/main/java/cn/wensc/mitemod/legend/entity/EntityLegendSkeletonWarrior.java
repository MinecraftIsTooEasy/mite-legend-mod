package cn.wensc.mitemod.legend.entity;

import net.minecraft.World;

public class EntityLegendSkeletonWarrior extends EntityLegendSkeleton {

    public EntityLegendSkeletonWarrior(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.WARRIOR;
    }
}
