package net.ethereum.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Short branded intro shown once, before the title screen. Esc skips it. */
public class IntroScreen extends Screen {
    private static final long LENGTH = 3000;
    private final Screen next;
    private long start;

    public IntroScreen(Screen next) {
        super(Component.literal("Ethereum Client"));
        this.next = next;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (start == 0) start = System.currentTimeMillis();
        long t = System.currentTimeMillis() - start;
        float progress = Math.min(1f, t / (float) LENGTH);
        int alpha = (int) (Math.max(0.05f, Math.min(1f, t / 700f)) * 255);

        g.fill(0, 0, width, height, 0xFF0B0B0D);
        for (int i = 0; i < 60; i++) {
            int x = Math.floorMod(i * 7919, Math.max(1, width));
            int y = Math.floorMod(i * 104729 - (int) (t / (20 + i % 5 * 8)), Math.max(1, height));
            g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x66D4AF37);
        }

        int cx = width / 2, cy = height / 2;
        Draw.crystal(g, cx, cy - 36 + (int) (Math.sin(t / 300.0) * 3), 30, alpha);

        g.pose().pushMatrix();
        g.pose().translate(cx, cy + 8);
        g.pose().scale(2f, 2f);
        g.drawCenteredString(font, "ETHEREUM", 0, 0, (alpha << 24) | 0xD4AF37);
        g.pose().popMatrix();

        g.fill(cx - 80, cy + 40, cx + 80, cy + 43, 0xFF29292F);
        g.fill(cx - 80, cy + 40, cx - 80 + (int) (160 * progress), cy + 43, Theme.accent());
        String message = progress < 0.4f ? "Polishing gold..." : progress < 0.8f ? "Loading modules..." : "Ready";
        g.drawCenteredString(font, message, cx, cy + 50, Theme.GRAY);
        g.drawString(font, "v0.3.0", 6, height - 14, Theme.GRAY, false);

        if (t >= LENGTH) onClose();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(next);
    }
}
