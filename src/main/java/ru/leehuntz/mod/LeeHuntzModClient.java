package ru.leehuntz.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.leehuntz.mod.mixin.MinecraftAccessor;
import ru.leehuntz.mod.mixin.MultiPlayerGameModeAccessor;

import java.util.Set;

/**
 * LeeHuntz Mod for Minecraft 26.3.
 * Client settings are changed in the rounded menu opened with 0.
 */
public final class LeeHuntzModClient implements ClientModInitializer {
    private static final Set<String> FAST_THROWABLES = Set.of(
            "splash_potion",
            "lingering_potion",
            "experience_bottle",
            "snowball",
            "egg",
            "ender_pearl",
            "wind_charge"
    );

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("leehuntzmod", "main")
    );

    private static final KeyMapping OPEN_MENU = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.leehuntzmod.open_menu",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_0,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(LeeHuntzModClient::onEndClientTick);
    }

    private static void onEndClientTick(Minecraft minecraft) {
        while (OPEN_MENU.consumeClick()) {
            if (minecraft.gui.screen() instanceof LeeHuntzMenuScreen) {
                minecraft.gui.setScreen(null);
            } else if (minecraft.gui.screen() == null) {
                minecraft.setScreenAndShow(new LeeHuntzMenuScreen());
            }
        }

        if (minecraft.player == null || minecraft.level == null || minecraft.gameMode == null) {
            return;
        }

        if (ModConfig.autoSprint
                && minecraft.options.keyUp.isDown()
                && !minecraft.player.isShiftKeyDown()) {
            minecraft.player.setSprinting(true);
        }

        boolean lookingAtRealBlock = minecraft.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && !minecraft.level.getBlockState(hit.getBlockPos()).isAir();

        boolean holdingBlock = minecraft.player.getMainHandItem().getItem() instanceof BlockItem
                || minecraft.player.getOffhandItem().getItem() instanceof BlockItem;

        // Only shorten the local delay when aiming at a real block and holding a block item.
        // Vanilla still validates the placement face, collision, reach and game mode.
        if (ModConfig.fastPlace
                && minecraft.options.keyUse.isDown()
                && holdingBlock
                && lookingAtRealBlock) {
            ((MinecraftAccessor) minecraft).leehuntzmod$setRightClickDelay(0);
        }

        // Rapidly repeat ordinary throwable-item use. The server still validates
        // item cooldowns, inventory and all normal interaction rules.
        if (ModConfig.fastThrow
                && minecraft.options.keyUse.isDown()
                && (isFastThrowable(minecraft.player.getMainHandItem())
                || isFastThrowable(minecraft.player.getOffhandItem()))) {
            ((MinecraftAccessor) minecraft).leehuntzmod$setRightClickDelay(0);
        }

        // Fast block breaking affects only the local client-side cooldown/progress.
        if (ModConfig.fastBreak
                && minecraft.options.keyAttack.isDown()
                && lookingAtRealBlock) {
            ((MultiPlayerGameModeAccessor) minecraft.gameMode).leehuntzmod$setDestroyDelay(0);
        }
    }

    private static boolean isFastThrowable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return FAST_THROWABLES.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
    }
}
