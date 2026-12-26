package dev.cesiumhydroxide;

import dev.cesiumhydroxide.core.Config;
import net.fabricmc.loader.api.FabricLoader;

public final class CesiumHydroxide {
    private CesiumHydroxide() {}

    public static final Config CONFIG = Config.load(
            FabricLoader.getInstance().getConfigDir().resolve("cesium-hydroxide.properties"));
}
