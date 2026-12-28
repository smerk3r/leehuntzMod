package ru.ilyastroymods;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import ru.ilyastroymods.gui.MainScreen;
import ru.ilyastroymods.mixin.ClientPlayerInteractionManagerAccessor;
import ru.ilyastroymods.mixin.MinecraftClientAccessor;

public final class IlyastroymodsClient implements ClientModInitializer {
    private static final int PLACE_INTERVAL_TICKS = 2;
    private static int placeTickCounter;

    private static final KeyBinding OPEN_GUI = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                    "key.ilyastroymods.open_gui",
                    InputUtil.Type.KEYSYM,
                    InputUtil.GLFW_KEY_RIGHT_SHIFT,
                    KeyBinding.Category.MISC
            )
    );

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> BotManager.stopAll());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new MainScreen());
                }
            }
            onEndClientTick(client);
        });
    }

    private static void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            placeTickCounter = 0;
            return;
        }

        if (ModConfig.autoSprint
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()) {
            client.player.setSprinting(true);
        }

        boolean lookingAtRealBlock = client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !client.world.getBlockState(hit.getBlockPos()).isAir();

        if (ModConfig.fastBreak
                && client.options.attackKey.isPressed()
                && lookingAtRealBlock) {
            ((ClientPlayerInteractionManagerAccessor) client.interactionManager)
                    .ilyastroymods$setBlockBreakingCooldown(0);
        }

        boolean holdingBlock = client.player.getMainHandStack().getItem() instanceof BlockItem
                || client.player.getOffHandStack().getItem() instanceof BlockItem;

        if (ModConfig.fastPlace
                && client.options.useKey.isPressed()
                && holdingBlock
                && lookingAtRealBlock) {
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
