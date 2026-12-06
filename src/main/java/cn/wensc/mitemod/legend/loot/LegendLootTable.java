package cn.wensc.mitemod.legend.loot;

import cn.wensc.mitemod.legend.register.LegendItems;
import moddedmite.rustedironcore.api.event.listener.ILootTableRegisterListener;
import net.minecraft.WeightedRandomChestContent;

import java.util.List;

/** 照搬 OLD WorldGenDungeons / StructureMineshaftPieces 的保命符战利品条目。 */
public class LegendLootTable implements ILootTableRegisterListener {
    @Override
    public void onDungeonOverworldRegister(List<WeightedRandomChestContent> contents) {
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 0, 1, 1, 2));
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 1, 1, 1, 1));
    }

    @Override
    public void onDungeonUnderworldRegister(List<WeightedRandomChestContent> contents) {
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 2, 1, 1, 2));
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 3, 1, 1, 1));
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 4, 1, 1, 1));
    }

    @Override
    public void onMineshaftRegister(List<WeightedRandomChestContent> contents) {
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 0, 1, 1, 2));
        contents.add(new WeightedRandomChestContent(LegendItems.alchemyPill.itemID, 1, 1, 1, 1));
    }
}
