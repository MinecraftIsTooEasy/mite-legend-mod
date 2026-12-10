package cn.wensc.mitemod.legend;

import cn.wensc.mitemod.legend.compat.LegendITEIntegration;
import cn.wensc.mitemod.legend.config.LegendConfig;
import cn.wensc.mitemod.legend.config.LegendManyLibConfig;
import cn.wensc.mitemod.legend.events.LegendDevCommands;
import cn.wensc.mitemod.legend.events.LegendFishEvents;
import cn.wensc.mitemod.legend.events.LegendRICEvents;
import cn.wensc.mitemod.legend.keybinding.LegendKeybindings;
import cn.wensc.mitemod.legend.network.LegendNetwork;
import cn.wensc.mitemod.legend.potion.LegendPotions;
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

    @Override
    public void onInitialize() {
        LegendPotions.register();
        LegendConfig.load();
        MITEEvents.MITE_EVENT_BUS.register(new LegendFishEvents());
        MITEEvents.MITE_EVENT_BUS.register(new LegendDevCommands());
        ModResourceManager.addResourcePackDomain(MOD_ID);
        // RIC 1.6.2 只注册了 "ric" 域，但 GlintPipeline 用 "rusted_iron_core" 域读取 glint.vsh/glint.fsh；
        // 补注册该域，附魔物品的附魔光效才能加载 shader（否则抛 Cannot load transparency shader）。
        ModResourceManager.addResourcePackDomain("rusted_iron_core");
        LegendRICEvents.register();
        LegendSmelting.register();
        LegendSounds.register();
        if (!FishModLoader.isServer()) {
            LegendManyLibConfig.register();
            Handlers.Keybinding.register(LegendKeybindings::register);
            LegendModelClient.initialize();
        }
        LegendNetwork.init();
        LegendITEIntegration.register();
    }
}
