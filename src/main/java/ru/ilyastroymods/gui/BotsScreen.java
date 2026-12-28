package ru.ilyastroymods.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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
        passwordField.setHint(Component.literal("Пароль созданного администратором аккаунта"));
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
                Minecraft.getInstance().gui.setScreen(new MainScreen()))
                .bounds(left, top + 284, 300, 22).build());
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
    public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                   int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, Component.literal("IP сервера"), width / 2, height / 2 - 116, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Базовый ник"), width / 2, height / 2 - 72, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Пароль аккаунта"), width / 2, height / 2 - 28, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Количество: " + count + " / " + BotManager.MAX_BOTS),
                width / 2, height / 2 + 16, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Пример: "
                        + ModConfig.sanitizeName(baseNameField == null ? ModConfig.botName : baseNameField.getValue())
                        + "_1, _2, _3"),
                width / 2, height / 2 + 82, 0xFFB7B7C7);
        String info = screenMessage.isBlank() ? BotManager.getLastMessage() : screenMessage;
        graphics.centeredText(font, Component.literal(info), width / 2, height / 2 + 116, 0xFFB7B7C7);
        int y = height / 2 + 132;
        for (String line : BotManager.getStatusLines()) {
            graphics.centeredText(font, Component.literal(line), width / 2, y, 0xFFE0E0EA);
            y += 11;
        }
    }
}
