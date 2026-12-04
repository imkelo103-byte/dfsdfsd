package net.ethereum.client;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final String DISCORD = "https://discord.gg/H2SM3zgYj";
    private static final String[] TABS = {"All", "HUD", "Utility", "Visual", "Favorites"};
    private static final int SIDE = 90;
    private static final int CARD_H = 40;

    private static int tab = 0;
    private String search = "";
    private int scroll = 0;
    private float smooth = 0;
    private final long opened = System.currentTimeMillis();
    private long lastFrame = opened;
    private int px, py, pw, ph;

    public MenuScreen() {
        super(Component.literal("Ethereum Client"));
    }

    private void layout() {
        pw = Math.min(420, width - 16);
        ph = Math.min(250, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        String query = search.toLowerCase(Locale.ROOT);
        for (Module m : Modules.ALL) {
            boolean inTab = tab == 0
                || (tab == 4 ? m.favorite : m.category.name().equalsIgnoreCase(TABS[tab]));
            // Typing searches every category.
            if (query.isEmpty() ? inTab : m.name.toLowerCase(Locale.ROOT).contains(query)) out.add(m);
        }
        return out;
    }

    private int columns() { return pw - SIDE >= 260 ? 2 : 1; }
    private int cardW() { return (pw - SIDE - 8 - (columns() - 1) * 4) / columns(); }
    private int gridTop() { return py + 32; }
    private int gridBottom() { return py + ph - 6; }
    private int cardX(int i) { return px + SIDE + 4 + (i % columns()) * (cardW() + 4); }
    private int cardY(int i) { return gridTop() + (i / columns()) * (CARD_H + 4) - Math.round(smooth); }

    private int maxScroll() {
        int rows = (visible().size() + columns() - 1) / columns();
        return Math.max(0, rows * (CARD_H + 4) - (gridBottom() - gridTop()));
    }

    private String fit(String s, int max) {
        while (!s.isEmpty() && font.width(Text.of(s)) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        layout();
        long now = System.currentTimeMillis();
        float step = (now - lastFrame) / 120f;
        lastFrame = now;
        float open = Math.min(1f, (now - opened) / 180f);

        g.pose().pushMatrix();
        g.pose().translate(0f, (1 - open) * (1 - open) * 24f);

        Draw.round(g, px, py, pw, ph, Theme.BLACK);
        Draw.round(g, px + 4, py + 4, SIDE - 4, ph - 8, Theme.PANEL);
        Draw.crystal(g, px + 17, py + 20, 11, 255);
        g.drawString(font, Text.of("ETHEREUM"), px + 30, py + 16, Theme.accent(), false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 40 + i * 20;
            boolean selected = i == tab && search.isEmpty();
            if (selected || in(mouseX, mouseY, px + 8, ty, SIDE - 12, 18)) {
                Draw.round(g, px + 8, ty, SIDE - 12, 18, Theme.HOVER);
            }
            if (selected) g.fill(px + 8, ty + 4, px + 10, ty + 14, Theme.accent());
            g.drawString(font, Text.of(TABS[i]), px + 16, ty + 5, selected ? Theme.WHITE : Theme.GRAY, false);
        }
        g.drawString(font, Theme.ACCENT_NAMES[Theme.accentIndex], px + 12, py + ph - 32, Theme.accent(), false);
        g.drawString(font, "Discord", px + 12, py + ph - 18, Theme.GRAY, false);

        Draw.round(g, px + SIDE + 4, py + 6, pw - SIDE - 10, 20, Theme.PANEL);
        String shown = search.isEmpty() ? "Search modules..." : search + "_";
        g.drawString(font, Text.of(shown), px + SIDE + 12, py + 12, search.isEmpty() ? Theme.GRAY : Theme.WHITE, false);

        List<Module> list = visible();
        scroll = Math.min(scroll, maxScroll());
        smooth += (scroll - smooth) * Math.min(1f, step);
        g.enableScissor(px + SIDE, gridTop(), px + pw, gridBottom());
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cardX(i), y = cardY(i), w = cardW();
            m.anim = m.isEnabled() ? Math.min(1f, m.anim + step) : Math.max(0f, m.anim - step);
            boolean hover = in(mouseX, mouseY, x, y, w, CARD_H) && mouseY >= gridTop() && mouseY < gridBottom();
            Draw.round(g, x, y, w, CARD_H, hover ? Theme.HOVER : Theme.CARD);
            if (m.isEnabled()) g.fill(x, y + 8, x + 2, y + CARD_H - 8, Theme.accent());

            g.drawString(font, Text.of(m.name), x + 8, y + 7, m.isEnabled() ? Theme.accent() : Theme.WHITE, false);
            g.drawString(font, m.favorite ? "★" : "☆", x + w - 13, y + 6, m.favorite ? Theme.accent() : Theme.GRAY, false);
            g.drawString(font, Text.of(fit(m.description, w - 40)), x + 8, y + 24, Theme.GRAY, false);

            int sx = x + w - 28, sy = y + 23;
            Draw.round(g, sx, sy, 22, 11, m.anim > 0.5f ? Theme.accent() : 0xFF3A3A42);
            Draw.round(g, sx + 1 + Math.round(m.anim * 11), sy + 1, 9, 9, Theme.WHITE);
        }
        g.disableScissor();
        if (list.isEmpty()) {
            g.drawString(font, "Nothing here yet", px + SIDE + 12, gridTop() + 8, Theme.GRAY, false);
        }
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        layout();
        double mx = event.x(), my = event.y();

        for (int i = 0; i < TABS.length; i++) {
            if (in(mx, my, px + 8, py + 40 + i * 20, SIDE - 12, 18)) {
                tab = i;
                search = "";
                scroll = 0;
                return true;
            }
        }
        if (in(mx, my, px + 8, py + ph - 36, SIDE - 12, 14)) {
            Theme.accentIndex = (Theme.accentIndex + 1) % Theme.ACCENTS.length;
            Config.save();
            return true;
        }
        if (in(mx, my, px + 8, py + ph - 22, SIDE - 12, 14)) {
            Util.getPlatform().openUri(URI.create(DISCORD));
            return true;
        }

        if (my >= gridTop() && my < gridBottom()) {
            List<Module> list = visible();
            for (int i = 0; i < list.size(); i++) {
                int x = cardX(i), y = cardY(i), w = cardW();
                if (!in(mx, my, x, y, w, CARD_H)) continue;
                Module m = list.get(i);
                if (in(mx, my, x + w - 18, y + 2, 16, 16)) m.favorite = !m.favorite;
                else m.setEnabled(!m.isEnabled());
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        layout();
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (scrollY * 16)));
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int c = event.codepoint();
        if (c >= 32 && c < 127 && search.length() < 24) {
            search += (char) c;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
