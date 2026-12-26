package dev.cesiumhydroxide.mixin;

import dev.cesiumhydroxide.CesiumHydroxide;
import dev.cesiumhydroxide.WorldView;
import dev.cesiumhydroxide.core.Culling;
import dev.cesiumhydroxide.core.Occlusion;
import dev.cesiumhydroxide.core.VisibilityCache;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Does not draw entities that are far away or behind walls. Game logic is not touched. */
@Mixin(Entity.class)
public abstract class EntityCullingMixin {
    @Unique
    private static final VisibilityCache<Entity> cesium$cache = new VisibilityCache<>();

    @Inject(method = "shouldRender(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void cesium$cullFar(double camX, double camY, double camZ,
                                CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player || self.isCurrentlyGlowing()) return;
        var config = CesiumHydroxide.CONFIG;
        if (config.entityCulling() && Culling.beyond(self.getX() - camX, self.getY() - camY,
                self.getZ() - camZ, config.entityDistance())) {
            cir.setReturnValue(false);
            return;
        }
        if (!config.occlusionCulling() || self.hasCustomName()) return;
        AABB box = self.getBoundingBox().inflate(0.5);
        if (box.getXsize() > 5 || box.getYsize() > 5 || box.getZsize() > 5) return; // huge mobs
        if (!cesium$cache.get(self, System.nanoTime(), () -> Occlusion.visible(camX, camY, camZ,
                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                WorldView.of(self.level())))) {
            cir.setReturnValue(false);
        }
    }
}
