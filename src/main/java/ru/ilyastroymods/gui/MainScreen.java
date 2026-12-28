package ru.ilyastroymods.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import ru.ilyastroymods.ModConfig;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MainScreen extends Screen {
    public MainScreen() {
        super(Text.literal("ilyastroymods"));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 72;
        int buttonWidth = 250;
        int left = centerX - buttonWidth / 2;

        addDrawableChild(toggleButton("Auto Sprint", () -> ModConfig.autoSprint,
                value -> ModConfig.autoSprint = value, left, top));
        addDrawableChild(toggleButton("Fast Place", () -> ModConfig.fastPlace,
                value -> ModConfig.fastPlace = value, left, top + 28));
        addDrawableChild(toggleButton("Fast Break", () -> ModConfig.fastBreak,
                value -> ModConfig.fastBreak = value, left, top + 56));

        addDrawableChild(ButtonWidget.builder(Text.literal("Боты"), button ->
                client.setScreen(new BotsScreen())).dimensions(left, top + 92, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button ->
                client.setScreen(null)).dimensions(left, top + 120, buttonWidth, 22).build());
    }

    private ButtonWidget toggleButton(String title, Supplier<Boolean> getter,
                                      Consumer<Boolean> setter, int x, int y) {
        return ButtonWidget.builder(toggleLabel(title, getter.get()), button -> {
            boolean next = !getter.get();
            setter.accept(next);
            ModConfig.save();
            button.setMessage(toggleLabel(title, next));
        }).dimensions(x, y, 250, 22).build();
    }

    private static Text toggleLabel(String title, boolean enabled) {
        return Text.literal(title + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 150;
        int top = height / 2 - 105;
        context.fill(left, top, left + 300, top + 180, 0xE51A1C27);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("ilyastroymods"),
                width / 2, top + 12, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Right Shift — открыть меню"),
                width / 2, top + 27, 0xFFB7B7C7);
        super.render(context, mouseX, mouseY, delta);
    }
}
