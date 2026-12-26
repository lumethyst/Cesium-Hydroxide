package dev.cesiumhydroxide.mixin;

import dev.cesiumhydroxide.CesiumHydroxide;
import dev.cesiumhydroxide.core.Culling;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Does not draw far-away entities. Game logic is not touched. */
@Mixin(Entity.class)
public abstract class EntityCullingMixin {
    @Inject(method = "shouldRender(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void cesium$cullFar(double camX, double camY, double camZ,
                                CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof Player || self.isCurrentlyGlowing()) return;
        if (Culling.beyond(self.getX() - camX, self.getY() - camY, self.getZ() - camZ,
                CesiumHydroxide.CONFIG.entityDistance())) {
            cir.setReturnValue(false);
        }
    }
}
