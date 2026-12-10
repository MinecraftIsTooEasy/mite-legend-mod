package cn.wensc.mitemod.legend.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** 照搬 OLD Configs：config/mite-legend.cfg + difficulty(1-3)，并保留 -D 系统属性覆盖（仅首次）。 */
public final class LegendConfig {
    private static final String CONFIG_DIR = "config";
    private static final String CONFIG_FILE = CONFIG_DIR + "/mite-legend.cfg";

    private static int difficulty = 2;
    private static boolean showMobSoulRings = true;
    private static boolean systemPropertiesApplied = false;

    private LegendConfig() {
    }

    public static void load() {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            save(file);
        } else {
            Properties props = new Properties();
            boolean read = false;
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                props.load(reader);
                read = true;
            } catch (IOException ignored) {
            }
            if (read) {
                difficulty = clampDifficulty(parseInt(props.getProperty("difficulty", "1")));
                showMobSoulRings = Boolean.parseBoolean(props.getProperty("showMobSoulRings", "true"));
                save(file);
            }
        }
        if (!systemPropertiesApplied) {
            applySystemProperties();
            systemPropertiesApplied = true;
        }
    }

    private static void applySystemProperties() {
        String value = System.getProperty("mite_legend.difficulty");
        if (value != null) difficulty = clampDifficulty(parseInt(value));
        value = System.getProperty("mite_legend.showMobSoulRings");
        if (value != null) showMobSoulRings = Boolean.parseBoolean(value);
    }

    private static void save(File file) {
        StringBuilder content = new StringBuilder();
        content.append("// 难度（1是简单，2是普通，3是困难） [范围：1-3]\n");
        content.append("difficulty=").append(difficulty).append("\n\n");
        content.append("// 是否显示怪物魂环\n");
        content.append("showMobSoulRings=").append(showMobSoulRings).append('\n');
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(content.toString());
        } catch (IOException ignored) {
        }
    }

    public static void setDifficultyAndSave(int value) {
        difficulty = clampDifficulty(value);
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) dir.mkdirs();
        save(new File(CONFIG_FILE));
    }

    private static int parseInt(String value) {
        if (value == null) return 1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    private static int clampDifficulty(int value) {
        return Math.max(1, Math.min(3, value));
    }

    public static int difficulty() {
        return difficulty;
    }

    public static void setDifficulty(int value) {
        difficulty = clampDifficulty(value);
    }

    public static boolean showMobSoulRings() {
        return showMobSoulRings;
    }

    public static void setShowMobSoulRings(boolean value) {
        showMobSoulRings = value;
    }

    public static String difficultyName() {
        switch (difficulty) {
            case 2:
                return "普通";
            case 3:
                return "困难";
            default:
                return "简单";
        }
    }
}
