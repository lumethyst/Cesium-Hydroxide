package dev.cesiumhydroxide.mixin;

import dev.cesiumhydroxide.CesiumHydroxide;
import dev.cesiumhydroxide.WorldView;
import dev.cesiumhydroxide.core.Culling;
import dev.cesiumhydroxide.core.Occlusion;
import dev.cesiumhydroxide.core.VisibilityCache;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skips chests, signs, etc. that are far away or behind walls. "Globally rendered" ones (e.g. beacons) are kept. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityCullingMixin {
    @Unique
    private Vec3 cesium$camera;

    @Unique
    private final VisibilityCache<BlockEntity> cesium$cache = new VisibilityCache<>();

    @Inject(method = "prepare", at = @At("HEAD"))
    private void cesium$rememberCamera(Vec3 cameraPos, CallbackInfo ci) {
        cesium$camera = cameraPos;
    }

    @Inject(method = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;"
            + "FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)"
            + "Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;",
            at = @At("HEAD"), cancellable = true)
    private void cesium$cullFar(BlockEntity blockEntity, float partialTicks,
                                ModelFeatureRenderer.CrumblingOverlay breakProgress,
                                boolean globallyRendered,
                                CallbackInfoReturnable<BlockEntityRenderState> cir) {
        if (globallyRendered || breakProgress != null || cesium$camera == null) return;
        BlockPos pos = blockEntity.getBlockPos();
        var config = CesiumHydroxide.CONFIG;
        Vec3 cam = cesium$camera;
        if (config.blockEntityCulling() && Culling.beyond(pos.getX() + 0.5 - cam.x,
                pos.getY() + 0.5 - cam.y, pos.getZ() + 0.5 - cam.z, config.blockEntityDistance())) {
            cir.setReturnValue(null);
            return;
        }
        var level = blockEntity.getLevel();
        if (!config.occlusionCulling() || level == null) return;
        // a little larger than the block, for models that stick out
        if (!cesium$cache.get(blockEntity, System.nanoTime(), () -> Occlusion.visible(
                cam.x, cam.y, cam.z,
                pos.getX() - 0.5, pos.getY() - 0.5, pos.getZ() - 0.5,
                pos.getX() + 1.5, pos.getY() + 1.5, pos.getZ() + 1.5,
                WorldView.of(level)))) {
            cir.setReturnValue(null);
        }
    }
}
