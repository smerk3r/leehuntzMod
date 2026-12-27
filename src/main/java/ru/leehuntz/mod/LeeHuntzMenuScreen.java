package ru.leehuntz.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Compact rounded settings panel designed for Minecraft 26.3's extraction GUI.
 * No external textures or extra rendering dependencies are required.
 */
public final class LeeHuntzMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 660;
    private static final int PANEL_HEIGHT = 430;
    private static final int SIDEBAR_WIDTH = 158;
    private static final String[] TABS = {"Движение", "Блоки", "PvP", "FPS", "Небо"};

    private int selectedTab;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private record Feature(String id, String title, String description, boolean enabled) {
    }

    public LeeHuntzMenuScreen() {
        super(Component.literal("LeeHuntz Mod"));
    }

    @Override
    protected void init() {
        updateLayout();
    }

    private void updateLayout() {
        panelWidth = Math.min(PANEL_WIDTH, Math.max(300, width - 24));
        panelHeight = Math.min(PANEL_HEIGHT, Math.max(260, height - 24));
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        updateLayout();

        graphics.fillGradient(0, 0, width, height, 0xD90A0D18, 0xE8070912);

        rounded(graphics, panelX + 3, panelY + 5, panelWidth, panelHeight, 19, 0x50000000);
        rounded(graphics, panelX, panelY, panelWidth, panelHeight, 19, 0xF0171B2A);
        rounded(graphics, panelX + 1, panelY + 1, panelWidth - 2, 58, 18, 0xFF20263A);
        graphics.fill(panelX + 1, panelY + 42, panelX + panelWidth - 1, panelY + 59, 0xFF20263A);

        graphics.text(font, "LEEHUNTZ", panelX + 22, panelY + 19, 0xFFFFFFFF, true);
        graphics.text(font, "CLIENT  /  26.3", panelX + 122, panelY + 21, 0xFF9AA7C7, false);

        int closeX = panelX + panelWidth - 34;
        rounded(graphics, closeX - 7, panelY + 13, 25, 25, 9, 0xFF30384E);
        graphics.centeredText(font, "×", closeX + 5, panelY + 19, 0xFFE7EAF5);

        int sidebarX = panelX + 12;
        int sidebarY = panelY + 72;
        rounded(graphics, sidebarX, sidebarY, SIDEBAR_WIDTH, panelHeight - 86, 14, 0xFF111522);
        graphics.text(font, "РАЗДЕЛЫ", sidebarX + 15, sidebarY + 16, 0xFF818CA9, false);

        for (int i = 0; i < TABS.length; i++) {
            int tabY = sidebarY + 42 + i * 48;
            boolean selected = i == selectedTab;
            boolean hovered = mouseX >= sidebarX + 8 && mouseX <= sidebarX + SIDEBAR_WIDTH - 8
                    && mouseY >= tabY && mouseY <= tabY + 36;
            if (selected) {
                rounded(graphics, sidebarX + 8, tabY, SIDEBAR_WIDTH - 16, 36, 10, 0xFF343E5C);
                rounded(graphics, sidebarX + 8, tabY + 8, 3, 20, 2, 0xFF9A8BFF);
            } else if (hovered) {
                rounded(graphics, sidebarX + 8, tabY, SIDEBAR_WIDTH - 16, 36, 10, 0xFF20283B);
            }
            graphics.text(font, TABS[i], sidebarX + 22, tabY + 13,
                    selected ? 0xFFFFFFFF : 0xFFB2BBD0, false);
        }

        int contentX = sidebarX + SIDEBAR_WIDTH + 18;
        int contentWidth = panelX + panelWidth - contentX - 18;
        graphics.text(font, TABS[selectedTab], contentX, sidebarY + 14, 0xFFFFFFFF, true);
        graphics.text(font, "Настройки сохраняются автоматически", contentX, sidebarY + 32, 0xFF8F9AB4, false);

        List<Feature> features = featuresForTab();
        int rowY = sidebarY + 62;
        for (int i = 0; i < features.size(); i++) {
            Feature feature = features.get(i);
            int y = rowY + i * 82;
            boolean hovered = mouseX >= contentX && mouseX <= contentX + contentWidth
                    && mouseY >= y && mouseY <= y + 70;
            rounded(graphics, contentX, y, contentWidth, 70, 13,
                    hovered ? 0xFF252D42 : 0xFF1D2436);

            graphics.text(font, feature.title(), contentX + 15, y + 15, 0xFFF3F5FC, true);
            graphics.text(font, feature.description(), contentX + 15, y + 37, 0xFF9BA7C0, false);

            int switchX = contentX + contentWidth - 53;
            int switchY = y + 25;
            rounded(graphics, switchX, switchY, 38, 20, 10,
                    feature.enabled() ? 0xFF7C6CDE : 0xFF3B4358);
            rounded(graphics, feature.enabled() ? switchX + 21 : switchX + 3,
                    switchY + 3, 14, 14, 7, 0xFFFFFFFF);
        }

        int footerY = panelY + panelHeight - 25;
        graphics.text(font, "Нажми 0 или ESC, чтобы закрыть", panelX + 20, footerY, 0xFF78839D, false);
        graphics.text(font, "LEE HUNTZ  •  FABRIC", panelX + panelWidth - 144, footerY, 0xFF78839D, false);
    }

    private List<Feature> featuresForTab() {
        return switch (selectedTab) {
            case 0 -> List.of(
                    new Feature("autoSprint", "Auto Sprint", "Спринт при удержании W, включая прыжки и полёт", ModConfig.autoSprint)
            );
            case 1 -> List.of(
                    new Feature("fastPlace", "Fast Place", "Сокращает задержку обычной установки блоков", ModConfig.fastPlace),
                    new Feature("fastBreak", "Fast Break", "Ускоряет клиентский прогресс разрушения блоков", ModConfig.fastBreak)
            );
            case 2 -> List.of(
                    new Feature("fastThrow", "Fast Potions + XP", "Быстрые метательные зелья и бутылочки опыта", ModConfig.fastThrow)
            );
            case 3 -> List.of(
                    new Feature("wallCulling", "Wall Culling", "Не обрабатывает мобов, закрытых сплошной стеной", ModConfig.wallCulling),
                    new Feature("reduceParticles", "Reduced Particles", "Уменьшает количество создаваемых частиц", ModConfig.reduceParticles)
            );
            default -> List.of(
                    new Feature("staticClouds", "Static Clouds", "Фиксирует движение облаков; включи Fancy в настройках видео", ModConfig.staticClouds)
            );
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // MouseButtonEvent exposes Minecraft's 1-based mouse input code,
        // not GLFW's raw zero-based callback index.
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        updateLayout();
        double mouseX = event.x();
        double mouseY = event.y();

        int closeX = panelX + panelWidth - 34;
        if (inside(mouseX, mouseY, closeX - 7, panelY + 13, 25, 25)) {
            onClose();
            return true;
        }

        int sidebarX = panelX + 12;
        int sidebarY = panelY + 72;
        for (int i = 0; i < TABS.length; i++) {
            int tabY = sidebarY + 42 + i * 48;
            if (inside(mouseX, mouseY, sidebarX + 8, tabY, SIDEBAR_WIDTH - 16, 36)) {
                selectedTab = i;
                return true;
            }
        }

        int contentX = sidebarX + SIDEBAR_WIDTH + 18;
        int contentWidth = panelX + panelWidth - contentX - 18;
        int rowY = sidebarY + 62;
        List<Feature> features = featuresForTab();
        for (int i = 0; i < features.size(); i++) {
            int y = rowY + i * 82;
            if (inside(mouseX, mouseY, contentX, y, contentWidth, 70)) {
                ModConfig.toggle(features.get(i).id());
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    private static void rounded(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius, int color) {
        int safeRadius = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int distanceFromEdge = Math.min(row, h - 1 - row);
            int inset = 0;
            if (distanceFromEdge < safeRadius) {
                double offset = safeRadius - distanceFromEdge;
                inset = (int) Math.ceil(safeRadius - Math.sqrt(
                        Math.max(0.0, safeRadius * safeRadius - offset * offset)
                ));
            }
            graphics.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
