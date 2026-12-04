package cn.wensc.mitemod.legend.keybinding;

import cn.wensc.mitemod.legend.LegendInit;
import moddedmite.rustedironcore.api.event.events.KeybindingRegisterEvent;
import moddedmite.rustedironcore.api.keybinding.KeybindingV1;
import net.minecraft.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class LegendKeybindings {
    public static KeybindingV1 openProperties;
    public static KeybindingV1 useSkill;

    public static void register(KeybindingRegisterEvent event) {
        KeybindingV1.Category category = event.registerCategory(new ResourceLocation(LegendInit.MOD_ID, "general"));
        openProperties = new KeybindingV1("key.mite_legend.properties", Keyboard.KEY_P, category);
        useSkill = new KeybindingV1("key.mite_legend.skill", Keyboard.KEY_F, category);
        event.register(openProperties);
        event.register(useSkill);
    }
}
