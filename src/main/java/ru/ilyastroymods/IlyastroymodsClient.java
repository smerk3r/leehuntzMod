package ru.ilyastroymods;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.ilyastroymods.gui.MainScreen;
import ru.ilyastroymods.mixin.ClientPlayerInteractionManagerAccessor;
import ru.ilyastroymods.mixin.MinecraftClientAccessor;

public final class IlyastroymodsClient implements ClientModInitializer {
    private static final int PLACE_INTERVAL_TICKS = 2;
    private static int placeTickCounter;

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("ilyastroymods", "main")
    );

    // GLFW_KEY_0: верхняя клавиша 0 в цифровом ряду клавиатуры.
    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.ilyastroymods.open_gui",
                    InputConstants.Type.KEYSYM,
                    48,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> BotManager.stopAll());
        ClientTickEvents.START_CLIENT_TICK.register(IlyastroymodsClient::onStartClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.player == null) {
                    continue;
                }

                if (client.gui.screen() instanceof MainScreen) {
                    client.gui.setScreen(null);
                } else if (client.gui.screen() == null) {
                    client.gui.setScreen(new MainScreen());
                }
            }
            onEndClientTick(client);
        });
    }

    private static void onStartClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) {
            return;
        }

        // Apply auto-sprint before the local player processes movement input.
        // This avoids setting sprint after the movement tick, where vanilla can
        // immediately overwrite the state and make auto-sprint feel intermittent.
        if (ModConfig.autoSprint && client.options.keyUp.isDown()
                && !client.player.isShiftKeyDown()) {
            client.player.setSprinting(true);
        }
    }

    private static void onEndClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) {
            placeTickCounter = 0;
            return;
        }

        boolean lookingAtRealBlock = client.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !client.level.getBlockState(hit.getBlockPos()).isAir();

        if (ModConfig.fastBreak && client.options.keyAttack.isDown() && lookingAtRealBlock) {
            ((ClientPlayerInteractionManagerAccessor) client.gameMode)
                    .ilyastroymods$setBlockBreakingCooldown(0);
        }

        boolean holdingBlock = client.player.getMainHandItem().getItem() instanceof BlockItem
                || client.player.getOffhandItem().getItem() instanceof BlockItem;

        if (ModConfig.fastPlace && client.options.keyUse.isDown()
                && holdingBlock && lookingAtRealBlock) {
            placeTickCounter++;
            if (placeTickCounter >= PLACE_INTERVAL_TICKS) {
                ((MinecraftClientAccessor) client).ilyastroymods$setItemUseCooldown(0);
                placeTickCounter = 0;
            }
        } else {
            placeTickCounter = 0;
        }
    }
}
