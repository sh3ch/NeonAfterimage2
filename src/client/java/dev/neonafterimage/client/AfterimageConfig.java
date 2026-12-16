package dev.neonafterimage.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class AfterimageConfig {
    public static long lifetimeMs = 600L;
    public static long captureIntervalMs = 45L;
    public static int maxStates = 16;
    public static int colorPresetIndex = 0;

    private static final String[] PRESET_NAMES = {
            "Sandevistan (Бирюзовый + Розовый)",
            "Неоновый бирюзовый",
            "Неоновый розовый",
            "Кибер-зелёный",
            "Золотой",
            "Радужный"
    };

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("neonafterimage.properties");

    private AfterimageConfig() {}

    public static String currentPresetName() {
        int idx = Math.floorMod(colorPresetIndex, PRESET_NAMES.length);
        return PRESET_NAMES[idx];
    }

    public static void cyclePreset() {
        colorPresetIndex = (colorPresetIndex + 1) % PRESET_NAMES.length;
    }

    public static int tintForIndex(int index) {
        int preset = Math.floorMod(colorPresetIndex, PRESET_NAMES.length);
        return switch (preset) {
            case 1 -> 0xFF67E8F9;
            case 2 -> 0xFFFF65C8;
            case 3 -> 0xFF39FF14;
            case 4 -> 0xFFFFD700;
            case 5 -> {
                float hue = ((System.currentTimeMillis() % 3000L) / 3000.0f + index * 0.08f) % 1.0f;
                int rgb = java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0x00FFFFFF;
                yield 0xFF000000 | rgb;
            }
            default -> (index % 2 == 0) ? 0xFF67E8F9 : 0xFFFF65C8;
        };
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            props.load(in);
            lifetimeMs = clampLong(parseLong(props.getProperty("lifetimeMs"), 600L), 100L, 2000L);
            captureIntervalMs = clampLong(parseLong(props.getProperty("captureIntervalMs"), 45L), 10L, 200L);
            maxStates = clampInt(parseInt(props.getProperty("maxStates"), 16), 1, 40);
            colorPresetIndex = Math.floorMod(parseInt(props.getProperty("colorPresetIndex"), 0), PRESET_NAMES.length);
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty("lifetimeMs", Long.toString(lifetimeMs));
        props.setProperty("captureIntervalMs", Long.toString(captureIntervalMs));
        props.setProperty("maxStates", Integer.toString(maxStates));
        props.setProperty("colorPresetIndex", Integer.toString(colorPresetIndex));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
                props.store(out, "NeonAfterimage config");
            }
        } catch (IOException ignored) {
        }
    }

    private static long parseLong(String val, long def) {
        if (val == null) return def;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int parseInt(String val, int def) {
        if (val == null) return def;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static long clampLong(long val, long min, long max) {
        return Math.max(min, Math.min(max, val));
    }

    private static int clampInt(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }
}
