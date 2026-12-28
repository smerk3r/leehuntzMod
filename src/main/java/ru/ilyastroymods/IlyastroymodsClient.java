package ru.ilyastroymods;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import ru.ilyastroymods.gui.MainScreen;
import ru.ilyastroymods.mixin.MinecraftClientAccessor;

public final class IlyastroymodsClient implements ClientModInitializer {
    private static final int USE_INTERVAL_TICKS = 2;
    private static int useTickCounter;

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("ilyastroymods", "main")
    );

    // Minecraft 26.3 uses SDL scancodes; KEY_RSHIFT is the right Shift key.
    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.ilyastroymods.open_gui", InputConstants.KEY_RSHIFT, CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> BotManager.stopAll());
        ClientTickEvents.START_CLIENT_TICK.register(IlyastroymodsClient::onStartClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.player == null) continue;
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
        if (client.player == null || client.level == null || client.gameMode == null) return;

        if (ModConfig.autoSprint && client.options.keyUp.isDown()
                && !client.player.isShiftKeyDown()) {
            client.player.setSprinting(true);
        }
    }

    private static void onEndClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) {
            useTickCounter = 0;
            return;
        }

        Item main = client.player.getMainHandItem().getItem();
        Item off = client.player.getOffhandItem().getItem();
        boolean holdingFastUseItem = isFastUseItem(main) || isFastUseItem(off);

        if (ModConfig.fastUse && client.options.keyUse.isDown() && holdingFastUseItem) {
            useTickCounter++;
            if (useTickCounter >= USE_INTERVAL_TICKS) {
                ((MinecraftClientAccessor) client).ilyastroymods$setItemUseCooldown(0);
                useTickCounter = 0;
            }
        } else {
            useTickCounter = 0;
        }
    }

    private static boolean isFastUseItem(Item item) {
        return item == Items.EXPERIENCE_BOTTLE
                || item == Items.POTION
                || item == Items.SPLASH_POTION
                || item == Items.LINGERING_POTION;
    }
}
