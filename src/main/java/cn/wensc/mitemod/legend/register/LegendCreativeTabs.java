package cn.wensc.mitemod.legend.register;

import huix.glacier.api.extension.creativetab.GlacierCreativeTabs;

import java.util.List;

public class LegendCreativeTabs {

    public static final LegendItemTab tabLegendItem = new LegendItemTab();
    public static final LegendBlockTab tabLegendBlock = new LegendBlockTab();

    public static class LegendItemTab extends GlacierCreativeTabs {

        public LegendItemTab() {
            super("miteLegendItem");
        }

        @Override
        public int getTabIconItemIndex() {
            return LegendItems.soulRing.itemID;
        }

        @Override
        public void displayAllReleventItems(List items) {
            super.displayAllReleventItems(items);
            LegendEntities.addSpawnEggs(items);
        }
    }

    public static class LegendBlockTab extends GlacierCreativeTabs {

        public LegendBlockTab() {
            super("miteLegendBlock");
        }

        @Override
        public int getTabIconItemIndex() {
            return LegendBlocks.levelSoulRingCore.blockID;
        }
    }
}
