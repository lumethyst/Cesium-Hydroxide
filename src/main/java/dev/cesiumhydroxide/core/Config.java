package dev.cesiumhydroxide.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings stored in a .properties file. No Minecraft imports, so it ports to any version. */
public record Config(
        boolean entityCulling, int entityDistance,
        boolean blockEntityCulling, int blockEntityDistance,
        boolean particleReduction, int particlePercent, int particleDistance,
        boolean occlusionCulling) {

    public static final Config DEFAULT = new Config(true, 64, true, 48, true, 50, 32, true);

    public static Config load(Path file) {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[Cesium Hydroxide] Cannot read config, using defaults: " + e);
                return DEFAULT; // keep the user's file untouched
            }
        }
        Config d = DEFAULT;
        Config c = new Config(
                bool(p, "entityCulling", d.entityCulling),
                num(p, "entityDistance", d.entityDistance, 16, 512),
                bool(p, "blockEntityCulling", d.blockEntityCulling),
                num(p, "blockEntityDistance", d.blockEntityDistance, 16, 512),
                bool(p, "particleReduction", d.particleReduction),
                num(p, "particlePercent", d.particlePercent, 0, 100),
                num(p, "particleDistance", d.particleDistance, 8, 512),
                bool(p, "occlusionCulling", d.occlusionCulling));
        c.save(file);
        return c;
    }

    private void save(Path file) {
        Properties p = new Properties();
        p.setProperty("entityCulling", String.valueOf(entityCulling));
        p.setProperty("entityDistance", String.valueOf(entityDistance));
        p.setProperty("blockEntityCulling", String.valueOf(blockEntityCulling));
        p.setProperty("blockEntityDistance", String.valueOf(blockEntityDistance));
        p.setProperty("particleReduction", String.valueOf(particleReduction));
        p.setProperty("particlePercent", String.valueOf(particlePercent));
        p.setProperty("particleDistance", String.valueOf(particleDistance));
        p.setProperty("occlusionCulling", String.valueOf(occlusionCulling));
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "Cesium Hydroxide - restart the game after editing");
            }
        } catch (IOException e) {
            System.err.println("[Cesium Hydroxide] Cannot save config: " + e);
        }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        String v = p.getProperty(key);
        if (v == null) return fallback;
        v = v.trim();
        if (v.equalsIgnoreCase("true")) return true;
        if (v.equalsIgnoreCase("false")) return false;
        return fallback;
    }

    private static int num(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.clamp(Integer.parseInt(p.getProperty(key, "").trim()), min, max);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
