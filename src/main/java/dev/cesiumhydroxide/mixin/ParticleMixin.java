package dev.cesiumhydroxide.mixin;

import dev.cesiumhydroxide.CesiumHydroxide;
import dev.cesiumhydroxide.core.Culling;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drops far particles and keeps only a percentage of the rest. */
@Mixin(ParticleEngine.class)
public abstract class ParticleMixin {
    @Unique
    private final Culling.Sampler cesium$sampler = new Culling.Sampler();

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void cesium$reduce(ParticleOptions options, double x, double y, double z,
                               double xa, double ya, double za,
                               CallbackInfoReturnable<Particle> cir) {
        var player = Minecraft.getInstance().player;
        boolean far = player != null && Culling.beyond(x - player.getX(), y - player.getY(),
                z - player.getZ(), CesiumHydroxide.CONFIG.particleDistance());
        if (far || !cesium$sampler.keep(CesiumHydroxide.CONFIG.particlePercent())) {
            cir.setReturnValue(null);
        }
    }
}
