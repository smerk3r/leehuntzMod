package ru.ilyastroymods.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.ilyastroymods.ModConfig;

public final class MainScreen extends Screen {
    private static final int PANEL_W = 330;
    private static final int PANEL_H = 270;
    private static final int ROW_H = 34;
    private static final int GAP = 9;
    private int panelX;
    private int panelY;

    public MainScreen() {
        super(Component.literal("IlyaStroy Mods"));
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        // Winter-themed, low-cost UI: layered panels and softly rounded bands.
        rounded(graphics, panelX - 2, panelY - 2, PANEL_W + 4, PANEL_H + 4, 16, 0xAA7CCBFF);
        rounded(graphics, panelX, panelY, PANEL_W, PANEL_H, 15, 0xF0141A2B);
        rounded(graphics, panelX + 8, panelY + 8, PANEL_W - 16, 42, 11, 0xFF202C46);

        graphics.centeredText(font, Component.literal("❄ ILYASTROY MODS ❄"),
                width / 2, panelY + 15, 0xFFFFF1D6);
        graphics.centeredText(font, Component.literal("Зимняя панель управления"),
                width / 2, panelY + 32, 0xFFB8DDFB);

        drawToggle(graphics, mouseX, mouseY, 0, "Авто-бег", ModConfig.autoSprint);
        drawToggle(graphics, mouseX, mouseY, 1, "Быстрая установка блоков", ModConfig.fastPlace);
        drawToggle(graphics, mouseX, mouseY, 2, "Быстрое разрушение", ModConfig.fastBreak);

        int y = rowY(3);
        drawButton(graphics, mouseX, mouseY, panelX + 20, y, PANEL_W - 40, ROW_H,
                "Настройки ботов", 0xFF263B59);
        graphics.centeredText(font, Component.literal("Клавиша меню: 0"),
                width / 2, panelY + PANEL_H - 19, 0xFF9EB6D5);
    }

    private void drawToggle(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                            int index, String title, boolean enabled) {
        int x = panelX + 20;
        int y = rowY(index);
        boolean hovered = inside(mouseX, mouseY, x, y, PANEL_W - 40, ROW_H);
        rounded(graphics, x, y, PANEL_W - 40, ROW_H, 9,
                hovered ? 0xFF30415F : 0xFF222D43);
        int pillW = 66;
        int pillX = x + PANEL_W - 40 - pillW - 8;
        rounded(graphics, pillX, y + 6, pillW, 22, 8,
                enabled ? 0xFF277B69 : 0xFF6B4050);
        graphics.centeredText(font, Component.literal(title), x + 10, y + 12, 0xFFF0F4FC);
        graphics.centeredText(font, Component.literal(enabled ? "ВКЛ" : "ВЫКЛ"),
                pillX + pillW / 2, y + 13, 0xFFFFFFFF);
    }

    private void drawButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                            int x, int y, int w, int h, String label, int color) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        rounded(graphics, x, y, w, h, 9, hovered ? 0xFF3B5578 : color);
        graphics.centeredText(font, Component.literal(label), x + w / 2, y + 12, 0xFFFFFFFF);
    }

    private int rowY(int index) {
        return panelY + 62 + index * (ROW_H + GAP);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // Rounded rectangle assembled from horizontal spans to avoid square corners.
    private static void rounded(GuiGraphicsExtractor graphics, int x, int y,
                                int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            double edge = 0;
            if (dy < r) {
                double d = r - dy - 0.5;
                edge = r - Math.sqrt(Math.max(0, r * r - d * d));
            } else if (dy >= h - r) {
                double d = dy - (h - r) + 0.5;
                edge = r - Math.sqrt(Math.max(0, r * r - d * d));
            }
            int inset = (int) Math.ceil(edge);
            graphics.fill(x + inset, y + dy, x + w - inset, y + dy + 1, color);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        for (int i = 0; i < 3; i++) {
            if (inside(mouseX, mouseY, panelX + 20, rowY(i), PANEL_W - 40, ROW_H)) {
                switch (i) {
                    case 0 -> ModConfig.autoSprint = !ModConfig.autoSprint;
                    case 1 -> ModConfig.fastPlace = !ModConfig.fastPlace;
                    case 2 -> ModConfig.fastBreak = !ModConfig.fastBreak;
                }
                ModConfig.save();
                return true;
            }
        }

        if (inside(mouseX, mouseY, panelX + 20, rowY(3), PANEL_W - 40, ROW_H)) {
            Minecraft.getInstance().gui.setScreen(new BotsScreen());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
