package net.hypercore.mixin;

import net.hypercore.config.HyperCoreConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

@Mixin(ParticleManager.class)
public class MixinParticleManager {

    @Shadow @Final private ArrayDeque<Particle>[][] fxLayers;

    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void hypercore$capParticles(Particle effect, CallbackInfo ci) {
        if (!HyperCoreConfig.rendering.enableParticleCap) return;
        int total = 0;
        for (int i = 0; i < fxLayers.length; i++) {
            for (int j = 0; j < fxLayers[i].length; j++) {
                total += fxLayers[i][j].size();
            }
        }
        int cap = HyperCoreConfig.rendering.lowEndPcMode
            ? Math.min(400, HyperCoreConfig.rendering.maxParticles)
            : HyperCoreConfig.rendering.maxParticles;
        if (total >= cap) {
            ci.cancel();
        }
    }
}
