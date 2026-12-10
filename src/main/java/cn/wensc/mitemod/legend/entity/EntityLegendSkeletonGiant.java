package cn.wensc.mitemod.legend.entity;

import net.minecraft.World;

public class EntityLegendSkeletonGiant extends EntityLegendSkeleton {

    public EntityLegendSkeletonGiant(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.GIANT;
    }
}
