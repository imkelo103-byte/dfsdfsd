package net.ethereum.client;

import net.minecraft.client.gui.GuiGraphics;

public final class Draw {
    /** Rectangle with softened 3px corners. */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    /** The Ethereum Client mark: an original faceted gold crystal. */
    public static void crystal(GuiGraphics g, int cx, int cy, int r, int alpha) {
        int a = alpha << 24;
        for (int dy = -r; dy <= r; dy++) {
            int half = Math.min((r - Math.abs(dy)) * 2 / 3 + 1, r / 2);
            g.fill(cx - half, cy + dy, cx, cy + dy + 1, a | (dy < 0 ? 0xF2D675 : 0xB8902E));
            g.fill(cx, cy + dy, cx + half, cy + dy + 1, a | (dy < 0 ? 0xC9A23A : 0x7A5F1E));
        }
    }

    private Draw() {}
}
