package ru.ilyastroymods.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.ilyastroymods.ModConfig;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class AbstractBlockStateMixin {
    @Inject(method = "getDestroyProgress", at = @At("RETURN"), cancellable = true)
    private void ilyastroymods$boostMiningProgress(
            Player player,
            BlockGetter world,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir
    ) {
        Minecraft client = Minecraft.getInstance();
        if (ModConfig.fastBreak
                && client.player == player
                && client.options.keyAttack.isDown()
                && client.hitResult instanceof BlockHitResult hit
                && hit.getBlockPos().equals(pos)) {
            cir.setReturnValue(Math.min(1.0F, cir.getReturnValue() * 5.0F));
        }
    }
}
