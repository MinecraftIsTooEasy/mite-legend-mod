package cn.wensc.mitemod.legend.compat;

import cn.wensc.mitemod.legend.gui.GuiPersonProperties;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;

public class LegendEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addExclusionArea(GuiPersonProperties.class, (screen, consumer) -> {
            consumer.accept(new Bounds(
                    screen.getGuiLeft(),
                    screen.getGuiTop(),
                    screen.getXSize(),
                    screen.getYSize()
            ));
        });
    }
}
