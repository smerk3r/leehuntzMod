package ru.ilyastroymods.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import ru.ilyastroymods.ModConfig;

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

        addDrawableChild(toggleButton("Auto Sprint", ModConfig.autoSprint, left, top,
                value -> ModConfig.autoSprint = value));
        addDrawableChild(toggleButton("Fast Place", ModConfig.fastPlace, left, top + 28,
                value -> ModConfig.fastPlace = value));
        addDrawableChild(toggleButton("Fast Break", ModConfig.fastBreak, left, top + 56,
                value -> ModConfig.fastBreak = value));

        addDrawableChild(ButtonWidget.builder(Text.literal("Боты"), button ->
                client.setScreen(new BotsScreen())).dimensions(left, top + 92, buttonWidth, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button ->
                client.setScreen(null)).dimensions(left, top + 120, buttonWidth, 22).build());
    }

    private ButtonWidget toggleButton(String title, boolean initialValue, int x, int y,
                                      java.util.function.Consumer<Boolean> setter) {
        String state = initialValue ? "ВКЛ" : "ВЫКЛ";
        return ButtonWidget.builder(Text.literal(title + ": " + state), button -> {
            boolean next = !initialValue;
            setter.accept(next);
            ModConfig.save();
            button.setMessage(Text.literal(title + ": " + (next ? "ВКЛ" : "ВЫКЛ")));
        }).dimensions(x, y, 250, 22).build();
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
