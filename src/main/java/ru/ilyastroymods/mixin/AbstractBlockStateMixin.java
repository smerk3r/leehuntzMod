package ru.ilyastroymods.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.ilyastroymods.ModConfig;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateMixin {
    @Inject(method = "calcBlockBreakingDelta", at = @At("RETURN"), cancellable = true)
    private void ilyastroymods$boostMiningProgress(
            PlayerEntity player,
            BlockView world,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (ModConfig.fastBreak
                && client.player == player
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof BlockHitResult hit
                && hit.getBlockPos().equals(pos)) {
            cir.setReturnValue(Math.min(1.0F, cir.getReturnValue() * 5.0F));
        }
    }
}
