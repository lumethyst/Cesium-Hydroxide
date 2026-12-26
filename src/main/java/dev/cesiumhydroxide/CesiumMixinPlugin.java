package dev.cesiumhydroxide;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Turns modules off when they are disabled in config or another mod already does the job. */
public class CesiumMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        String name = mixin.substring(mixin.lastIndexOf('.') + 1);
        return switch (name) {
            case "EntityCullingMixin" ->
                    (CesiumHydroxide.CONFIG.entityCulling()
                            || CesiumHydroxide.CONFIG.occlusionCulling()) && !loaded("entityculling");
            case "BlockEntityCullingMixin" ->
                    (CesiumHydroxide.CONFIG.blockEntityCulling()
                            || CesiumHydroxide.CONFIG.occlusionCulling()) && !loaded("entityculling");
            case "ParticleMixin" -> CesiumHydroxide.CONFIG.particleReduction();
            default -> true;
        };
    }

    private static boolean loaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
