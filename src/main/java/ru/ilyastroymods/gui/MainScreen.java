package ru.ilyastroymods.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.ilyastroymods.ModConfig;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MainScreen extends Screen {
    public MainScreen() {
        super(Component.literal("ilyastroymods"));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 72;
        int buttonWidth = 250;
        int left = centerX - buttonWidth / 2;

        addRenderableWidget(toggleButton("Auto Sprint", () -> ModConfig.autoSprint,
                value -> ModConfig.autoSprint = value, left, top));
        addRenderableWidget(toggleButton("Fast Place", () -> ModConfig.fastPlace,
                value -> ModConfig.fastPlace = value, left, top + 28));
        addRenderableWidget(toggleButton("Fast Break", () -> ModConfig.fastBreak,
                value -> ModConfig.fastBreak = value, left, top + 56));

        addRenderableWidget(Button.builder(Component.literal("Боты"), button ->
                minecraft.setScreen(new BotsScreen())).bounds(left, top + 92, buttonWidth, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button ->
                minecraft.setScreen(null)).bounds(left, top + 120, buttonWidth, 22).build());
    }

    private Button toggleButton(String title, Supplier<Boolean> getter,
                                Consumer<Boolean> setter, int x, int y) {
        return Button.builder(toggleLabel(title, getter.get()), button -> {
            boolean next = !getter.get();
            setter.accept(next);
            ModConfig.save();
            button.setMessage(toggleLabel(title, next));
        }).bounds(x, y, 250, 22).build();
    }

    private static Component toggleLabel(String title, boolean enabled) {
        return Component.literal(title + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 150;
        int top = height / 2 - 105;
        graphics.fill(left, top, left + 300, top + 180, 0xE51A1C27);
        graphics.drawCenteredString(font, Component.literal("ilyastroymods"),
                width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("Right Shift — открыть меню"),
                width / 2, top + 27, 0xFFB7B7C7);
        super.render(graphics, mouseX, mouseY, delta);
    }
}
