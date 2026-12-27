package ru.leehuntz.mod.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateMixin {
    /**
     * Speeds up the local mining-progress calculation by 5x while the player is
     * actively targeting a block. Only the client-side player is affected.
     * Multiplayer servers remain authoritative and can reject early break packets.
     */
    @Inject(method = "calcBlockBreakingDelta", at = @At("RETURN"), cancellable = true)
    private void leehuntzmod$boostMiningProgress(
            PlayerEntity player,
            BlockView world,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == player
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getBlockPos().equals(pos)) {
            cir.setReturnValue(Math.min(1.0F, cir.getReturnValue() * 5.0F));
        }
    }
}
