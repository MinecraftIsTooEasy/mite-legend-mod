package cn.wensc.mitemod.legend.register;

import cn.wensc.mitemod.legend.LegendInit;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeleton;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonArcher;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonGiant;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonLeader;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonMage;
import cn.wensc.mitemod.legend.entity.EntityLegendSkeletonWarrior;
import cn.wensc.mitemod.legend.entity.LegendSkeletonType;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.reload.event.EntityRegisterEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class LegendEntities {

    private static final Map<LegendSkeletonType, Integer> IDS =
            new EnumMap<>(LegendSkeletonType.class);

    public static Class<? extends EntityLegendSkeleton> entityClass(LegendSkeletonType type) {
        return switch (type) {
            case ARCHER -> EntityLegendSkeletonArcher.class;
            case GIANT -> EntityLegendSkeletonGiant.class;
            case LEADER -> EntityLegendSkeletonLeader.class;
            case MAGE -> EntityLegendSkeletonMage.class;
            case WARRIOR -> EntityLegendSkeletonWarrior.class;
        };
    }

    public static void register(EntityRegisterEvent event) {
        for (LegendSkeletonType type : LegendSkeletonType.values()) {
            int id = IdUtil.getNextEntityID();
            IDS.put(type, id);
            event.register(
                    entityClass(type),
                    LegendInit.MOD_ID,
                    type.entityName(),
                    id,
                    0xC1C1C1,
                    switch (type) {
                        case ARCHER -> 0x406D3B;
                        case GIANT -> 0x76523A;
                        case LEADER -> 0xBD9229;
                        case MAGE -> 0x6B4795;
                        case WARRIOR -> 0x8D3333;
                    });
        }
    }

    public static void addSpawnEggs(List<ItemStack> items) {
        for (LegendSkeletonType type : LegendSkeletonType.values()) {
            Integer id = IDS.get(type);
            if (id != null) items.add(new ItemStack(Item.monsterPlacer, 1, id));
        }
    }
}
