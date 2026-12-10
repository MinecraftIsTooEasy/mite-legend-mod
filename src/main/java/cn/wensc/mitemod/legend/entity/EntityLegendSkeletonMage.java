package cn.wensc.mitemod.legend.entity;

import net.minecraft.World;

public class EntityLegendSkeletonMage extends EntityLegendSkeleton {

    public EntityLegendSkeletonMage(World world) {
        super(world);
    }

    @Override
    public LegendSkeletonType modelType() {
        return LegendSkeletonType.MAGE;
    }
}
