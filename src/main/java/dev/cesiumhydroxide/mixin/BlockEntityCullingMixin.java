package dev.cesiumhydroxide.mixin;

import dev.cesiumhydroxide.CesiumHydroxide;
import dev.cesiumhydroxide.core.Culling;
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

/** Skips far-away chests, signs, etc. "Globally rendered" ones (e.g. beacons) are kept. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityCullingMixin {
    @Unique
    private Vec3 cesium$camera;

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
        if (Culling.beyond(pos.getX() + 0.5 - cesium$camera.x, pos.getY() + 0.5 - cesium$camera.y,
                pos.getZ() + 0.5 - cesium$camera.z, CesiumHydroxide.CONFIG.blockEntityDistance())) {
            cir.setReturnValue(null);
        }
    }
}
