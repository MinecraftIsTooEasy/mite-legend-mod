package cn.wensc.mitemod.legend;

import cn.wensc.mitemod.legend.compat.LegendITEIntegration;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.events.LegendFishEvents;
import cn.wensc.mitemod.legend.events.LegendRICEvents;
import cn.wensc.mitemod.legend.keybinding.LegendKeybindings;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.recipes.LegendSmelting;
import cn.wensc.mitemod.legend.sound.LegendSounds;
import cn.wensc.mitemod.legend.render.LegendModelClient;
import moddedmite.rustedironcore.api.event.Handlers;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.FishModLoader;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class LegendInit implements ModInitializer {

    public static final String MOD_ID = "mite_legend";
    public static final String MOD_NAME = "MITE Legend";
    public static final String RESOURCE_PREFIX = MOD_ID + ":";
    // 不能用 14：MITE-ITE 的 PacketOpenWindowTrans 把 14 当作锻造台窗口并 ci.cancel()
    public static final int PROPERTIES_WINDOW_TYPE = 30;

    @Override
    public void onInitialize() {
        LegendConfig.load();
        MITEEvents.MITE_EVENT_BUS.register(new LegendFishEvents());
        ModResourceManager.addResourcePackDomain(MOD_ID);
        LegendRICEvents.register();
        LegendSmelting.register();
        LegendSounds.register();
        if (!FishModLoader.isServer()) {
            Handlers.Keybinding.register(LegendKeybindings::register);
            LegendModelClient.initialize();
        }
        LegendNetwork.init();
        LegendITEIntegration.register();
    }
}
