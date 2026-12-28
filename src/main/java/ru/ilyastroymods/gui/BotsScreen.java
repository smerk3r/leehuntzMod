package ru.ilyastroymods.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.ChatFormatting;
import ru.ilyastroymods.BotManager;
import ru.ilyastroymods.ModConfig;

public final class BotsScreen extends Screen {
    private EditBox serverField;
    private EditBox baseNameField;
    private EditBox passwordField;
    private int count;
    private boolean permissionConfirmed;
    private String screenMessage = "";

    public BotsScreen() {
        super(Component.literal("ilyastroymods - Боты"));
        count = ModConfig.botCount;
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        int top = height / 2 - 160;

        serverField = new EditBox(font, left, top + 44, 300, 20, Component.literal("IP сервера"));
        serverField.setMaxLength(255);
        serverField.setHint(Component.literal("например, server.example:25565"));
        serverField.setValue(ModConfig.botServerAddress);
        addRenderableWidget(serverField);

        baseNameField = new EditBox(font, left, top + 88, 300, 20, Component.literal("Имя"));
        baseNameField.setMaxLength(12);
        baseNameField.setHint(Component.literal("например, Popka"));
        baseNameField.setValue(ModConfig.botName);
        addRenderableWidget(baseNameField);

        passwordField = new EditBox(font, left, top + 132, 300, 20, Component.literal("Пароль"));
        passwordField.setMaxLength(128);
        passwordField.setHint(Component.literal("Пароль заранее созданного аккаунта"));
        passwordField.setFormatter((value, firstCharacterIndex) ->
                FormattedCharSequence.forward("•".repeat(value.length()), ChatFormatting.WHITE));
        addRenderableWidget(passwordField);

        addRenderableWidget(Button.builder(Component.literal("−"), button -> {
            captureFields();
            count = Math.max(1, count - 1);
            rebuildWidgets();
        }).bounds(left, top + 170, 42, 22).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            captureFields();
            count = Math.min(BotManager.MAX_BOTS, count + 1);
            rebuildWidgets();
        }).bounds(left + 258, top + 170, 42, 22).build());

        addRenderableWidget(Button.builder(permissionLabel(), button -> {
            permissionConfirmed = !permissionConfirmed;
            button.setMessage(permissionLabel());
        }).bounds(left, top + 198, 300, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Подключить ботов"), button -> {
            captureFields();
            ModConfig.botCount = count;
            ModConfig.save();
            screenMessage = BotManager.start(ModConfig.botServerAddress, ModConfig.botName,
                    count, passwordField.getValue(), permissionConfirmed);
            passwordField.setValue("");
        }).bounds(left, top + 228, 300, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Остановить всех"), button ->
                BotManager.stopAll()).bounds(left, top + 256, 300, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Назад"), button ->
                minecraft.setScreen(new MainScreen())).bounds(left, top + 284, 300, 22).build());
    }

    private void captureFields() {
        if (serverField != null) {
            ModConfig.botServerAddress = serverField.getValue().trim();
        }
        if (baseNameField != null) {
            ModConfig.botName = ModConfig.sanitizeName(baseNameField.getValue());
        }
    }

    private Component permissionLabel() {
        return Component.literal("Разрешение администратора: "
                + (permissionConfirmed ? "ПОДТВЕРЖДЕНО" : "НЕТ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 165;
        int top = height / 2 - 174;
        graphics.fill(left, top, left + 330, top + 350, 0xE51A1C27);

        graphics.drawCenteredString(font, Component.literal("Подключения разрешённых ботов"),
                width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawString(font, Component.literal("IP / адрес сервера"), left + 15, top + 31,
                0xFFE0E0EA, false);
        graphics.drawString(font, Component.literal("Базовый ник"), left + 15, top + 75,
                0xFFE0E0EA, false);
        graphics.drawString(font, Component.literal("Пароль подготовленного аккаунта"), left + 15, top + 119,
                0xFFE0E0EA, false);
        graphics.drawString(font, Component.literal("Количество: " + count + " / " + BotManager.MAX_BOTS),
                left + 78, top + 176, 0xFFE0E0EA, false);
        graphics.drawString(font, Component.literal("Аккаунты должны быть созданы администратором."),
                left + 15, top + 224, 0xFFB7B7C7, false);
        graphics.drawString(font, Component.literal("Пример ников: "
                        + ModConfig.sanitizeName(baseNameField == null ? ModConfig.botName : baseNameField.getValue())
                        + "_1, _2, _3"),
                left + 15, top + 240, 0xFFB7B7C7, false);

        String info = screenMessage.isBlank() ? BotManager.getLastMessage() : screenMessage;
        graphics.drawString(font, Component.literal(info), left + 15, top + 312, 0xFFB7B7C7, false);
        int lineY = top + 326;
        for (String line : BotManager.getStatusLines()) {
            graphics.drawString(font, Component.literal(line), left + 15, lineY, 0xFFE0E0EA, false);
            lineY += 11;
        }
        super.render(graphics, mouseX, mouseY, delta);
    }
}
