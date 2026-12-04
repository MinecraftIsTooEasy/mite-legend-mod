package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.register.LegendBlocks;
import cn.wensc.mitemod.legend.register.LegendItems;
import com.google.common.eventbus.Subscribe;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;

public class LegendFishEvents {
    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        LegendBlocks.registerBlocks(event);
        LegendItems.registerItems(event);
    }
}
