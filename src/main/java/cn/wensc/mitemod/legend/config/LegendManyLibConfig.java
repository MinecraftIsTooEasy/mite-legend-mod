package cn.wensc.mitemod.legend.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.ConfigTab;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.SimpleConfigs;
import fi.dy.masa.malilib.config.options.ConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.util.JsonUtils;

import java.util.ArrayList;
import java.util.List;

/** 参考 ExtraGuiConfig：把魂环渲染开关加入 ManyLib 选项界面。 */
public class LegendManyLibConfig extends SimpleConfigs {

    public static final ConfigBoolean SHOW_SELF_SOUL_RINGS =
            new ConfigBoolean("mite_legend.showSelfSoulRings", true, "mite_legend.showSelfSoulRings.comment");
    public static final ConfigBoolean SHOW_PLAYER_SOUL_RINGS =
            new ConfigBoolean("mite_legend.showPlayerSoulRings", true, "mite_legend.showPlayerSoulRings.comment");
    public static final ConfigBoolean SHOW_MOB_SOUL_RINGS =
            new ConfigBoolean("mite_legend.showMobSoulRings", true, "mite_legend.showMobSoulRings.comment");

    public static final List<ConfigBase<?>> SOUL_RING_DISPLAY =
            List.of(SHOW_SELF_SOUL_RINGS, SHOW_PLAYER_SOUL_RINGS, SHOW_MOB_SOUL_RINGS);
    public static final List<ConfigTab> TABS = new ArrayList<>();

    private static final LegendManyLibConfig INSTANCE;

    static {
        TABS.add(new ConfigTab("mite_legend.soulRingDisplay", SOUL_RING_DISPLAY));
        INSTANCE = new LegendManyLibConfig();
    }

    public LegendManyLibConfig() {
        super("MITE Legend", List.of(), SOUL_RING_DISPLAY);
    }

    public static void register() {
        INSTANCE.load();
        ConfigManager.getInstance().registerConfig(INSTANCE);
    }

    public static LegendManyLibConfig getInstance() {
        return INSTANCE;
    }

    @Override
    public List<ConfigTab> getConfigTabs() {
        return TABS;
    }

    @Override
    public void save() {
        JsonObject root = new JsonObject();
        ConfigUtils.writeConfigBase(root, "魂环渲染", SOUL_RING_DISPLAY);
        JsonUtils.writeJsonToFile(root, this.optionsFile);
    }

    @Override
    public void load() {
        if (!this.optionsFile.exists()) {
            this.save();
            return;
        }
        JsonElement jsonElement = JsonUtils.parseJsonFile(this.optionsFile);
        if (jsonElement != null && jsonElement.isJsonObject()) {
            ConfigUtils.readConfigBase(jsonElement.getAsJsonObject(), "魂环渲染", SOUL_RING_DISPLAY);
        }
    }
}
