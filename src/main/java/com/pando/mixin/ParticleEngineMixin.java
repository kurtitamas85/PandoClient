package com.pando.mixin;

import com.pando.config.PandoConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void pando$minimalParticles(Particle particle, CallbackInfo ci) {
        PandoConfig cfg = PandoConfig.get();
        if (cfg.minimalParticlesEnabled) {
            int keep = cfg.particleKeepPercent;
            if (keep <= 0 || ThreadLocalRandom.current().nextInt(100) >= keep) {
                ci.cancel();
            }
        }
    }
}
