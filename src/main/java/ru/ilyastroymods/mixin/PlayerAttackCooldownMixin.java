package ru.ilyastroymods.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the local attack-strength calculation behave like Bedrock,
 * where attacks are not weakened by the Java attack cooldown.
 */
@Mixin(Player.class)
public abstract class PlayerAttackCooldownMixin {
    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void ilyastroymods$disableAttackCooldown(float partialTicks,
            CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(1.0F);
    }
}
