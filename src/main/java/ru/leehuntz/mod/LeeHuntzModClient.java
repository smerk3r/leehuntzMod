package ru.leehuntz.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import ru.leehuntz.mod.mixin.ClientPlayerInteractionManagerAccessor;
import ru.leehuntz.mod.mixin.MinecraftClientAccessor;

/**
 * LeeHuntz Mod: always-on client helpers. No menu, commands, or keybinds.
 */
public final class LeeHuntzModClient implements ClientModInitializer {
    // Two game ticks between allowed place attempts: up to 10 attempts per second at 20 TPS.
    private static final int PLACE_INTERVAL_TICKS = 2;
    private static int placeTickCounter;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(LeeHuntzModClient::onEndClientTick);
    }

    private static void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            placeTickCounter = 0;
            return;
        }

        // Auto Sprint: W works on ground, while jumping/in the air, and during creative flight.
        if (client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
            client.player.setSprinting(true);
        }

        boolean lookingAtRealBlock = client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !client.world.getBlockState(hit.getBlockPos()).isAir();

        // Remove the client-side delay before starting to break the next targeted block.
        if (client.options.attackKey.isPressed() && lookingAtRealBlock) {
            ((ClientPlayerInteractionManagerAccessor) client.interactionManager)
                    .leehuntzmod$setBlockBreakingCooldown(0);
        }

        boolean holdingBlock = client.player.getMainHandStack().getItem() instanceof BlockItem
                || client.player.getOffHandStack().getItem() instanceof BlockItem;

        // The helper only speeds up normal placement when the crosshair hits a real block.
        // Vanilla still checks replaceability, collision, reach, game mode, and server rules.
        if (client.options.useKey.isPressed() && holdingBlock && lookingAtRealBlock) {
            placeTickCounter++;
            if (placeTickCounter >= PLACE_INTERVAL_TICKS) {
                ((MinecraftClientAccessor) client).leehuntzmod$setItemUseCooldown(0);
                placeTickCounter = 0;
            }
        } else {
            placeTickCounter = 0;
        }
    }
}
