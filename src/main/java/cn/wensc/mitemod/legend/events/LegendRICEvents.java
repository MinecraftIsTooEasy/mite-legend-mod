package cn.wensc.mitemod.legend.events;

import cn.wensc.mitemod.legend.register.LegendItems;
import cn.wensc.mitemod.legend.world.LegendOreGeneration;
import moddedmite.rustedironcore.api.event.Handlers;

public class LegendRICEvents {
    public static void register() {
        Handlers.Crafting.register(LegendItems::registerRecipes);
        Handlers.OreGeneration.register(LegendOreGeneration::register);
        Handlers.PlayerAttribute.register(new LegendPlayerAttribute());
    }
}
