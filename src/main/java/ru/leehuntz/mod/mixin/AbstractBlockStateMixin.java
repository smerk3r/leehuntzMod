package ru.leehuntz.mod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Multiplies client-side mining progress by five while actively targeting
 * the block being mined. Server-side validation is not changed.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class AbstractBlockStateMixin {
    @Inject(method = "getDestroyProgress", at = @At("RETURN"), cancellable = true)
    private void leehuntzmod$boostMiningProgress(
            Player player,
            BlockGetter level,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == player
                && minecraft.options.keyAttack.isDown()
                && minecraft.hitResult instanceof BlockHitResult hit
                && hit.getBlockPos().equals(pos)) {
            cir.setReturnValue(Math.min(1.0F, cir.getReturnValue() * 5.0F));
        }
    }
}
