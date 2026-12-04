package net.ethereum.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Gold title screen with a throwable ragdoll wearing your skin. */
public class MainMenu extends Screen {
    private static final String[] BUTTONS = {"Singleplayer", "Multiplayer", "Options", "Quit Game"};
    // Points: 0 head, 1 neck, 2 hip, 3/4 hands, 5/6 feet.
    private static final int[][] LINKS = {{0, 1}, {1, 2}, {1, 3}, {1, 4}, {2, 5}, {2, 6}, {0, 2}};
    private static final float[] LENGTHS = {6, 12, 11, 11, 12, 12, 18};

    private final float[] x = new float[7], y = new float[7], ox = new float[7], oy = new float[7];
    private final float[] hover = new float[BUTTONS.length];
    private boolean spawned;
    private int held = -1;
    private float mx, my;
    private long last = System.currentTimeMillis();
    private float pending;

    public MainMenu() {
        super(Text.of("Ethereum Client"));
    }

    private int unit() { return Math.max(2, Math.min(4, height / 100)); }
    private int buttonX() { return width / 2 - 80; }
    private int buttonY(int i) { return height / 2 - 30 + i * 26; }

    private void spawn() {
        float s = unit(), cx = width * 0.18f, top = 20;
        float[][] pose = {{0, 0}, {0, 6}, {0, 18}, {-8, 14}, {8, 14}, {-3, 30}, {3, 30}};
        for (int i = 0; i < 7; i++) {
            x[i] = ox[i] = cx + pose[i][0] * s;
            y[i] = oy[i] = top + pose[i][1] * s;
        }
        spawned = true;
    }

    private void step() {
        float s = unit();
        for (int i = 0; i < 7; i++) {
            float vx = (x[i] - ox[i]) * 0.995f, vy = (y[i] - oy[i]) * 0.995f;
            ox[i] = x[i];
            oy[i] = y[i];
            x[i] += vx;
            y[i] += vy + 0.12f * s;
        }
        for (int pass = 0; pass < 8; pass++) {
            if (held >= 0) {
                x[held] = mx;
                y[held] = my;
            }
            for (int l = 0; l < LINKS.length; l++) {
                int a = LINKS[l][0], b = LINKS[l][1];
                float dx = x[b] - x[a], dy = y[b] - y[a];
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d < 0.001f) continue;
                float f = (d - LENGTHS[l] * s) / d * 0.5f;
                x[a] += dx * f;
                y[a] += dy * f;
                x[b] -= dx * f;
                y[b] -= dy * f;
            }
            for (int i = 0; i < 7; i++) {
                float r = 3 * s;
                if (x[i] < r) { x[i] = r; ox[i] = x[i] + (x[i] - ox[i]) * 0.5f; }
                if (x[i] > width - r) { x[i] = width - r; ox[i] = x[i] + (x[i] - ox[i]) * 0.5f; }
                if (y[i] < r) y[i] = r;
                if (y[i] > height - r) {
                    y[i] = height - r;
                    ox[i] += (x[i] - ox[i]) * 0.2f;
                }
            }
        }
    }

    /** Draws a piece of the skin hanging from point a toward point b. */
    private void limb(GuiGraphics g, Identifier skin, int a, int b, int u, int v, int w, int h) {
        int s = unit();
        g.pose().pushMatrix();
        g.pose().translate(x[a], y[a]);
        g.pose().rotate((float) Math.atan2(-(x[b] - x[a]), y[b] - y[a]));
        g.blit(RenderPipelines.GUI_TEXTURED, skin, -w * s / 2, 0, u, v, w * s, h * s, w, h, 64, 64);
        g.pose().popMatrix();
    }

    private void ragdoll(GuiGraphics g) {
        Identifier skin = minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false).get().body().texturePath();
        int s = unit();
        limb(g, skin, 2, 5, 4, 20, 4, 12);
        limb(g, skin, 2, 6, 20, 52, 4, 12);
        limb(g, skin, 1, 2, 20, 20, 8, 12);
        limb(g, skin, 1, 3, 44, 20, 4, 12);
        limb(g, skin, 1, 4, 36, 52, 4, 12);
        g.pose().pushMatrix();
        g.pose().translate(x[1], y[1]);
        g.pose().rotate((float) Math.atan2(x[0] - x[1], -(y[0] - y[1])));
        g.blit(RenderPipelines.GUI_TEXTURED, skin, -4 * s, -8 * s, 8, 8, 8 * s, 8 * s, 8, 8, 64, 64);
        g.blit(RenderPipelines.GUI_TEXTURED, skin, -4 * s, -8 * s, 40, 8, 8 * s, 8 * s, 8, 8, 64, 64);
        g.pose().popMatrix();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (!spawned) spawn();
        long now = System.currentTimeMillis();
        float dt = Math.min(100, now - last);
        last = now;
        mx = mouseX;
        my = mouseY;
        pending += dt;
        while (pending >= 16) {
            step();
            pending -= 16;
        }

        g.fill(0, 0, width, height, 0x990B0B0D);
        int cx = width / 2;
        Draw.crystal(g, cx, height / 2 - 82, 20, 255);
        g.pose().pushMatrix();
        g.pose().translate(cx, height / 2 - 58);
        g.pose().scale(2f, 2f);
        g.drawCenteredString(font, Text.of("ETHEREUM"), 0, 0, Theme.accent());
        g.pose().popMatrix();

        for (int i = 0; i < BUTTONS.length; i++) {
            boolean over = mouseX >= buttonX() && mouseX < buttonX() + 160 && mouseY >= buttonY(i) && mouseY < buttonY(i) + 22;
            hover[i] += ((over ? 1 : 0) - hover[i]) * Math.min(1f, dt / 70f);
            int grow = Math.round(hover[i] * 4);
            Draw.round(g, buttonX() - grow, buttonY(i), 160 + grow * 2, 22, over ? 0xF029292F : 0xE017171A);
            g.fill(cx - Math.round(hover[i] * 60), buttonY(i) + 20, cx + Math.round(hover[i] * 60), buttonY(i) + 21, Theme.accent());
            g.drawCenteredString(font, Text.of(BUTTONS[i]), cx, buttonY(i) + 7, over ? Theme.accent() : Theme.WHITE);
        }
        g.drawString(font, Text.of("Ethereum Client 0.3.0  |  Drag the player to throw"), 6, height - 14, Theme.GRAY, false);
        ragdoll(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return false;
        double px = event.x(), py = event.y();
        for (int i = 0; i < 7; i++) {
            double reach = (i < 3 ? 8 : 5) * unit();
            if (Math.hypot(px - x[i], py - y[i]) < reach) {
                held = i;
                mx = (float) px;
                my = (float) py;
                return true;
            }
        }
        for (int i = 0; i < BUTTONS.length; i++) {
            if (px >= buttonX() && px < buttonX() + 160 && py >= buttonY(i) && py < buttonY(i) + 22) {
                switch (i) {
                    case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
                    case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
                    case 2 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                    default -> minecraft.stop();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        held = -1;
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
