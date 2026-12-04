package cn.wensc.mitemod.legend.config;

public final class LegendConfig {
    private LegendConfig() {
    }

    public static int difficulty() {
        try {
            int value = Integer.parseInt(System.getProperty("mite_legend.difficulty", "1"));
            return Math.max(1, Math.min(3, value));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    public static boolean showMobSoulRings() {
        return Boolean.parseBoolean(System.getProperty("mite_legend.showMobSoulRings", "true"));
    }
}
