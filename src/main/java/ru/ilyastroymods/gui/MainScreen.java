package ru.ilyastroymods.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import ru.ilyastroymods.ModConfig;

public final class MainScreen extends Screen {
    private static final int PANEL_W = 330;
    private static final int PANEL_H = 205;
    private static final int ROW_H = 38;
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
        rounded(graphics, panelX - 2, panelY - 2, PANEL_W + 4, PANEL_H + 4, 17, 0xAA7CCBFF);
        rounded(graphics, panelX, panelY, PANEL_W, PANEL_H, 15, 0xF0141A2B);
        rounded(graphics, panelX + 9, panelY + 9, PANEL_W - 18, 45, 11, 0xFF202C46);

        graphics.centeredText(font, Component.literal("❄ ILYASTROY MODS ❄"),
                width / 2, panelY + 16, 0xFFFFF1D6);
        graphics.centeredText(font, Component.literal("Зимняя панель • 1.26.3"),
                width / 2, panelY + 34, 0xFFB8DDFB);

        drawToggle(graphics, mouseX, mouseY, 0, "Auto Sprint", ModConfig.autoSprint);
        drawToggle(graphics, mouseX, mouseY, 1, "Быстрые зелья и опыт", ModConfig.fastUse);

        graphics.centeredText(font, Component.literal("Удерживай ПКМ • меню открывается на Right Shift"),
                width / 2, panelY + PANEL_H - 20, 0xFF9EB6D5);
        graphics.centeredText(font, Component.literal("Зелья, взрывные зелья, туманные зелья, XP"),
                width / 2, panelY + PANEL_H - 37, 0xFFB8DDFB);
    }

    private void drawToggle(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                            int index, String title, boolean enabled) {
        int x = panelX + 20;
        int y = panelY + 69 + index * 49;
        boolean hovered = inside(mouseX, mouseY, x, y, PANEL_W - 40, ROW_H);
        rounded(graphics, x, y, PANEL_W - 40, ROW_H, 10,
                hovered ? 0xFF30415F : 0xFF222D43);
        int pillW = 68;
        int pillX = x + PANEL_W - 40 - pillW - 8;
        rounded(graphics, pillX, y + 7, pillW, 24, 9,
                enabled ? 0xFF277B69 : 0xFF6B4050);
        graphics.centeredText(font, Component.literal(title), x + 105, y + 15, 0xFFF0F4FC);
        graphics.centeredText(font, Component.literal(enabled ? "ВКЛ" : "ВЫКЛ"),
                pillX + pillW / 2, y + 15, 0xFFFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void rounded(GuiGraphicsExtractor graphics, int x, int y,
                                int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int dy = 0; dy < h; dy++) {
            double d = dy < r ? r - dy - 0.5
                    : dy >= h - r ? dy - (h - r) + 0.5 : 0;
            int inset = d == 0 ? 0 : (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - d * d)));
            graphics.fill(x + inset, y + dy, x + w - inset, y + dy + 1, color);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();
        for (int i = 0; i < 2; i++) {
            int y = panelY + 69 + i * 49;
            if (inside(mouseX, mouseY, panelX + 20, y, PANEL_W - 40, ROW_H)) {
                if (i == 0) ModConfig.autoSprint = !ModConfig.autoSprint;
                else ModConfig.fastUse = !ModConfig.fastUse;
                ModConfig.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
