package ru.leehuntz.mod.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.leehuntz.mod.ModConfig;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void leehuntzmod$reduceParticleLoad(Particle particle, CallbackInfo ci) {
        if (ModConfig.reduceParticles && ThreadLocalRandom.current().nextFloat() < 0.40F) {
            ci.cancel();
        }
    }
}
