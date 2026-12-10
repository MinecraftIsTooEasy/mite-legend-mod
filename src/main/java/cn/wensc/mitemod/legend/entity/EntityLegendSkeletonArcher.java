package cn.wensc.mitemod.legend.entity;

import net.minecraft.World;

public class EntityLegendSkeletonArcher extends EntityLegendSkeleton {

    public EntityLegendSkeletonArcher(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.ARCHER;
    }
}
