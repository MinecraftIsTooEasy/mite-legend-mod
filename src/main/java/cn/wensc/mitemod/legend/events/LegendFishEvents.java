package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendEntities;
import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.tileentity.TileEntitySoulRingStone;

import com.google.common.eventbus.Subscribe;

import net.xiaoyu233.fml.reload.event.EntityRegisterEvent;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;

public class LegendFishEvents {

    @Subscribe
    public void onEntityRegister(EntityRegisterEvent event) {
        LegendEntities.register(event);
    }

    @Subscribe
    public void onTileEntityRegister(TileEntityRegisterEvent event) {
        event.register(TileEntitySoulRingStone.class, "mite_legend:soul_ring_stone");
    }

    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        LegendBlocks.registerBlocks(event);
        LegendItems.registerItems(event);
    }
}
