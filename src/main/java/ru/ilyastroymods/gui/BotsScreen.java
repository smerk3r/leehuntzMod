package ru.ilyastroymods.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import ru.ilyastroymods.BotManager;
import ru.ilyastroymods.ModConfig;

public final class BotsScreen extends Screen {
    private TextFieldWidget serverField;
    private TextFieldWidget baseNameField;
    private TextFieldWidget passwordField;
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
        int top = height / 2 - 160;

        serverField = new TextFieldWidget(textRenderer, left, top + 44, 300, 20, Text.literal("IP сервера"));
        serverField.setMaxLength(255);
        serverField.setPlaceholder(Text.literal("например, server.example:25565"));
        serverField.setText(ModConfig.botServerAddress);
        addDrawableChild(serverField);

        baseNameField = new TextFieldWidget(textRenderer, left, top + 88, 300, 20, Text.literal("Имя"));
        baseNameField.setMaxLength(12);
        baseNameField.setPlaceholder(Text.literal("например, Popka"));
        baseNameField.setText(ModConfig.botName);
        addDrawableChild(baseNameField);

        passwordField = new TextFieldWidget(textRenderer, left, top + 132, 300, 20, Text.literal("Пароль"));
        passwordField.setMaxLength(128);
        passwordField.setPlaceholder(Text.literal("Пароль, выданный администратором"));
        passwordField.addFormatter((value, firstCharacterIndex) -> {
            String masked = "•".repeat(value.length());
            int start = Math.min(firstCharacterIndex, masked.length());
            return OrderedText.styledForwardsVisitedString(masked.substring(start), Style.EMPTY);
        });
        addDrawableChild(passwordField);

        addDrawableChild(ButtonWidget.builder(Text.literal("−"), button -> {
            captureFields();
            count = Math.max(1, count - 1);
            clearAndInit();
        }).dimensions(left, top + 170, 42, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), button -> {
            captureFields();
            count = Math.min(BotManager.MAX_BOTS, count + 1);
            clearAndInit();
        }).dimensions(left + 258, top + 170, 42, 22).build());

        addDrawableChild(ButtonWidget.builder(permissionLabel(), button -> {
            permissionConfirmed = !permissionConfirmed;
            button.setMessage(permissionLabel());
        }).dimensions(left, top + 198, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Подключить ботов"), button -> {
            captureFields();
            ModConfig.botCount = count;
            ModConfig.save();
            screenMessage = BotManager.start(ModConfig.botServerAddress, ModConfig.botName,
                    count, passwordField.getText(), permissionConfirmed);
            passwordField.setText("");
        }).dimensions(left, top + 228, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Остановить всех"), button ->
                BotManager.stopAll()).dimensions(left, top + 256, 300, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button ->
                client.setScreen(new MainScreen())).dimensions(left, top + 284, 300, 22).build());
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
        int top = height / 2 - 174;
        context.fill(left, top, left + 330, top + 350, 0xE51A1C27);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Настоящие подключения ботов"),
                width / 2, top + 12, 0xFFFFFFFF);
        context.drawText(textRenderer, Text.literal("IP / адрес сервера"), left + 15, top + 31,
                0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Базовый ник"), left + 15, top + 75,
                0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Пароль подготовленного аккаунта"), left + 15, top + 119,
                0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Количество: " + count + " / " + BotManager.MAX_BOTS),
                left + 78, top + 176, 0xFFE0E0EA, false);
        context.drawText(textRenderer, Text.literal("Аккаунты должны быть созданы администратором."),
                left + 15, top + 224, 0xFFB7B7C7, false);
        context.drawText(textRenderer, Text.literal("Пример ников: "
                        + ModConfig.sanitizeName(baseNameField == null ? ModConfig.botName : baseNameField.getText())
                        + "_1, _2, _3"),
                left + 15, top + 240, 0xFFB7B7C7, false);

        String info = screenMessage.isBlank() ? BotManager.getLastMessage() : screenMessage;
        context.drawText(textRenderer, Text.literal(info), left + 15, top + 312, 0xFFB7B7C7, false);
        int lineY = top + 326;
        for (String line : BotManager.getStatusLines()) {
            context.drawText(textRenderer, Text.literal(line), left + 15, lineY, 0xFFE0E0EA, false);
            lineY += 11;
        }
        super.render(context, mouseX, mouseY, delta);
    }
}
