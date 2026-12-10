package cn.wensc.mitemod.legend.entity;

import net.minecraft.World;

public class EntityLegendSkeletonLeader extends EntityLegendSkeleton {

    public EntityLegendSkeletonLeader(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.LEADER;
    }
}
