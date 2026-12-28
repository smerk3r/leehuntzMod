package ru.ilyastroymods.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import ru.ilyastroymods.LocalNpcManager;
import ru.ilyastroymods.ModConfig;

public final class BotsScreen extends Screen {
    private TextFieldWidget baseNameField;
    private int count;
    private int intervalSeconds;

    public BotsScreen() {
        super(Text.literal("ilyastroymods - Боты"));
        count = ModConfig.botCount;
        intervalSeconds = ModConfig.botIntervalSeconds;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int left = centerX - 150;
        int top = height / 2 - 132;

        baseNameField = new TextFieldWidget(textRenderer, left, top + 48, 300, 20, Text.literal("Nick"));
        baseNameField.setMaxLength(12);
        baseNameField.setPlaceholder(Text.literal("Например, Nick"));
        baseNameField.setText(ModConfig.botName);
        addDrawableChild(baseNameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("−"), button -> {
            captureBaseName();
            count = Math.max(1, count - 1);
            clearAndInit();
        }).dimensions(left, top + 91, 42, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> {
            captureBaseName();
            count = Math.min(LocalNpcManager.MAX_BOTS, count + 1);
            clearAndInit();
        }).dimensions(left + 258, top + 91, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("−"), button -> {
            captureBaseName();
            intervalSeconds = Math.max(1, intervalSeconds - 1);
            clearAndInit();
        }).dimensions(left, top + 124, 42, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> {
            captureBaseName();
            intervalSeconds = Math.min(10, intervalSeconds + 1);
            clearAndInit();
        }).dimensions(left + 258, top + 124, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Создать ботов"), button -> {
            captureBaseName();
            ModConfig.botCount = count;
            ModConfig.botIntervalSeconds = intervalSeconds;
            ModConfig.save();
            LocalNpcManager.beginSpawn(MinecraftClient.getInstance(),
                    ModConfig.botName, count, intervalSeconds);
        }).dimensions(left, top + 164, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Удалить ботов"), button ->
                LocalNpcManager.removeAll(MinecraftClient.getInstance()))
                .dimensions(left, top + 192, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button ->
                client.setScreen(new MainScreen())).dimensions(left, top + 220, 300, 22).build());
    }

    private void captureBaseName() {
        if (baseNameField != null) {
            ModConfig.botName = ModConfig.sanitizeName(baseNameField.getText());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 165;
        int top = height / 2 - 155;
        context.fill(left, top, left + 330, top + 300, 0xE51A1C27);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Тренировочные NPC"),
                width / 2, top + 12, 0xFFFFFFFF);
        context.drawText(textRenderer, Text.literal("Базовый ник"), left + 15, top + 35, 0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Количество: " + count + " / " + LocalNpcManager.MAX_BOTS),
                left + 78, top + 96, 0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Интервал: " + intervalSeconds + " сек."),
                left + 78, top + 129, 0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Пример: " + ModConfig.sanitizeName(
                baseNameField == null ? ModConfig.botName : baseNameField.getText()) + "_1"),
                left + 15, top + 151, 0xFFB7B7C7, false);
        context.drawText(textRenderer, Text.literal("Создано: "
                        + LocalNpcManager.getActiveCount(MinecraftClient.getInstance())),
                left + 15, height / 2 + 121, 0xFFB7B7C7, false);
        super.render(context, mouseX, mouseY, delta);
    }
}
