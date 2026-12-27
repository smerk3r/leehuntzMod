package ru.leehuntz.mod.mixin;

import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.leehuntz.mod.ModConfig;

/** Freezes the vanilla cloud animation while keeping the normal cloud renderer. */
@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    @ModifyVariable(
            method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private long leehuntzmod$freezeCloudTime(long gameTime) {
        return ModConfig.staticClouds ? 0L : gameTime;
    }
}
