package ru.leehuntz.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.leehuntz.mod.mixin.MinecraftAccessor;
import ru.leehuntz.mod.mixin.MultiPlayerGameModeAccessor;

/**
 * LeeHuntz Mod for Minecraft 26.3.
 * All helpers are always enabled. No GUI, commands or keybinds are added.
 */
public final class LeeHuntzModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(LeeHuntzModClient::onEndClientTick);
    }

    private static void onEndClientTick(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.level == null || minecraft.gameMode == null) {
            return;
        }

        // Automatically request sprint while W is held. Vanilla/server rules still apply.
        if (minecraft.options.keyUp.isDown()) {
            minecraft.player.setSprinting(true);
        }

        boolean lookingAtSolidBlock = minecraft.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !minecraft.level.getBlockState(hit.getBlockPos()).isAir();

        // Remove the local right-click delay only when holding a block and targeting
        // a real block. Normal vanilla placement checks still decide whether placement
        // is possible; no packet or position is fabricated for placement in mid-air.
        boolean holdingBlock = minecraft.player.getMainHandItem().getItem() instanceof BlockItem
                || minecraft.player.getOffhandItem().getItem() instanceof BlockItem;

        if (minecraft.options.keyUse.isDown() && holdingBlock && lookingAtSolidBlock) {
            ((MinecraftAccessor) minecraft).leehuntzmod$setRightClickDelay(0);
        }

        // Remove the local delay between block-breaking attempts while a real block
        // is targeted. The server remains authoritative over mining speed.
        if (minecraft.options.keyAttack.isDown() && lookingAtSolidBlock) {
            MultiPlayerGameMode gameMode = minecraft.gameMode;
            ((MultiPlayerGameModeAccessor) gameMode).leehuntzmod$setDestroyDelay(0);
        }
    }
}
