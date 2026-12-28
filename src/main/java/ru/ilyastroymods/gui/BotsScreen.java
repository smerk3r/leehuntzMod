package ru.ilyastroymods.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import ru.ilyastroymods.BotManager;
import ru.ilyastroymods.ModConfig;

public final class BotsScreen extends Screen {
    private TextFieldWidget serverField;
    private TextFieldWidget baseNameField;
    private int count;
    private boolean permissionConfirmed;
    private String screenMessage = "";

    public BotsScreen() {
        super(Text.literal("ilyastroymods - Боты"));
        count = ModConfig.botCount;
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        int top = height / 2 - 146;

        serverField = new TextFieldWidget(textRenderer, left, top + 44, 300, 20, Text.literal("IP сервера"));
        serverField.setMaxLength(255);
        serverField.setPlaceholder(Text.literal("например, server.example:25565"));
        serverField.setText(ModConfig.botServerAddress);
        addDrawableChild(serverField);

        baseNameField = new TextFieldWidget(textRenderer, left, top + 94, 300, 20, Text.literal("Имя"));
        baseNameField.setMaxLength(12);
        baseNameField.setPlaceholder(Text.literal("например, Popka"));
        baseNameField.setText(ModConfig.botName);
        addDrawableChild(baseNameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("−"), button -> {
            captureFields();
            count = Math.max(1, count - 1);
            clearAndInit();
        }).dimensions(left, top + 132, 42, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> {
            captureFields();
            count = Math.min(BotManager.MAX_BOTS, count + 1);
            clearAndInit();
        }).dimensions(left + 258, top + 132, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(permissionLabel(), button -> {
            permissionConfirmed = !permissionConfirmed;
            button.setMessage(permissionLabel());
        }).dimensions(left, top + 162, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Подключить ботов"), button -> {
            captureFields();
            ModConfig.botCount = count;
            ModConfig.save();
            screenMessage = BotManager.start(ModConfig.botServerAddress, ModConfig.botName,
                    count, permissionConfirmed);
        }).dimensions(left, top + 192, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Остановить всех"), button ->
                BotManager.stopAll()).dimensions(left, top + 220, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button ->
                client.setScreen(new MainScreen())).dimensions(left, top + 248, 300, 22).build());
    }

    private void captureFields() {
        if (serverField != null) {
            ModConfig.botServerAddress = serverField.getText().trim();
        }
        if (baseNameField != null) {
            ModConfig.botName = ModConfig.sanitizeName(baseNameField.getText());
        }
    }

    private Text permissionLabel() {
        return Text.literal("Разрешение администратора: " + (permissionConfirmed ? "ПОДТВЕРЖДЕНО" : "НЕТ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 165;
        int top = height / 2 - 166;
        context.fill(left, top, left + 330, top + 330, 0xE51A1C27);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Настоящие подключения ботов"),
                width / 2, top + 12, 0xFFFFFFFF);
        context.drawText(textRenderer, Text.literal("IP / адрес сервера"), left + 15, top + 31,
                0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Базовый ник"), left + 15, top + 81,
                0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Количество: " + count + " / " + BotManager.MAX_BOTS),
                left + 78, top + 138, 0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Ники: "
                        + ModConfig.sanitizeName(baseNameField == null ? ModConfig.botName : baseNameField.getText())
                        + "_1, _2, _3"),
                left + 15, top + 184, 0xFFB7B7C7, false);

        int lineY = top + 280;
        for (String line : BotManager.getStatusLines()) {
            context.drawText(textRenderer, Text.literal(line), left + 15, lineY, 0xFFE0E0EA, false);
            lineY += 12;
        }
        String info = screenMessage.isBlank() ? BotManager.getLastMessage() : screenMessage;
        context.drawText(textRenderer, Text.literal(info), left + 15, top + 263, 0xFFB7B7C7, false);
        super.render(context, mouseX, mouseY, delta);
    }
}
