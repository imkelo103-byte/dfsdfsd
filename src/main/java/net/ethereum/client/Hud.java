package net.ethereum.client;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackWasDown;
    private static final long STARTED = System.currentTimeMillis();

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        long now = System.currentTimeMillis();
        boolean attack = mc.options.keyAttack.isDown();
        if (attack && !attackWasDown) CLICKS.add(now);
        attackWasDown = attack;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

        int y = 4;
        if (Modules.HUD.isEnabled()) {
            y = line(g, mc, "ETHEREUM", y, Theme.accent());
            y = line(g, mc, String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), y, Theme.GRAY);
        }
        if (Modules.FPS.isEnabled()) y = line(g, mc, "FPS " + mc.getFps(), y, Theme.GRAY);
        if (Modules.CPS.isEnabled()) y = line(g, mc, "CPS " + CLICKS.size(), y, Theme.GRAY);
        if (Modules.PING.isEnabled() && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, mc, "Ping " + info.getLatency() + " ms", y, Theme.GRAY);
        }
        if (Modules.CLOCK.isEnabled()) {
            y = line(g, mc, LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a")), y, Theme.GRAY);
        }
        if (Modules.DIRECTION.isEnabled()) y = line(g, mc, "Facing " + mc.player.getDirection().getName(), y, Theme.GRAY);
        if (Modules.BIOME.isEnabled() && mc.level != null) {
            String biome = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("unknown");
            y = line(g, mc, "Biome " + biome.replace('_', ' '), y, Theme.GRAY);
        }
        if (Modules.SPEED.isEnabled()) {
            double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
            y = line(g, mc, String.format("%.1f blocks/s", Math.sqrt(dx * dx + dz * dz) * 20), y, Theme.GRAY);
        }
        if (Modules.MEMORY.isEnabled()) {
            Runtime r = Runtime.getRuntime();
            y = line(g, mc, "Memory " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB", y, Theme.GRAY);
        }
        if (Modules.SERVER.isEnabled()) {
            String where = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Singleplayer";
            y = line(g, mc, where, y, Theme.GRAY);
        }
        if (Modules.SESSION.isEnabled()) {
            long s = (now - STARTED) / 1000;
            y = line(g, mc, String.format("Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), y, Theme.GRAY);
        }
        if (Modules.TOTEMS.isEnabled()) {
            int count = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
            }
            y = line(g, mc, "Totems " + count, y, Theme.GRAY);
        }
        if (Modules.COOLDOWN.isEnabled()) {
            y = line(g, mc, "Attack " + Math.round(mc.player.getAttackStrengthScale(0f) * 100) + "%", y, Theme.GRAY);
        }
        if (Modules.DEATH.isEnabled() && Modules.lastDeath != null) {
            line(g, mc, "Died at " + Modules.lastDeath, y, Theme.accent());
        }

        if (Modules.MODULE_LIST.isEnabled()) {
            int ly = 4;
            for (Module m : Modules.ALL) {
                if (!m.isEnabled()) continue;
                int x = g.guiWidth() - mc.font.width(m.name) - 8;
                g.fill(x - 2, ly - 2, g.guiWidth() - 2, ly + 10, Theme.HUD_BG);
                g.fill(g.guiWidth() - 2, ly - 2, g.guiWidth(), ly + 10, Theme.accent());
                g.drawString(mc.font, m.name, x + 1, ly, Theme.accent(), true);
                ly += 12;
            }
        }

        if (Modules.KEYSTROKES.isEnabled()) {
            int ky = g.guiHeight() - 70;
            key(g, mc, mc.options.keyUp, "W", 28, ky, 22);
            key(g, mc, mc.options.keyLeft, "A", 4, ky + 24, 22);
            key(g, mc, mc.options.keyDown, "S", 28, ky + 24, 22);
            key(g, mc, mc.options.keyRight, "D", 52, ky + 24, 22);
            key(g, mc, mc.options.keyJump, "SPACE", 4, ky + 48, 70);
        }

        if (Modules.ARMOR.isEnabled()) {
            int ay = g.guiHeight() - 90;
            for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    int x = g.guiWidth() - 56;
                    g.renderItem(stack, x, ay);
                    if (stack.isDamageableItem()) {
                        g.drawString(mc.font, Integer.toString(stack.getMaxDamage() - stack.getDamageValue()), x + 20, ay + 4, Theme.WHITE, true);
                    }
                }
                ay += 18;
            }
        }
    }

    private static int line(GuiGraphics g, Minecraft mc, String text, int y, int color) {
        g.fill(2, y - 2, mc.font.width(text) + 8, y + 10, Theme.HUD_BG);
        g.drawString(mc.font, text, 5, y, color, true);
        return y + 13;
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping key, String label, int x, int y, int width) {
        boolean down = key.isDown();
        Draw.round(g, x, y, width, 22, down ? Theme.accent() : Theme.HUD_BG);
        g.drawString(mc.font, label, x + (width - mc.font.width(label)) / 2, y + 7, down ? Theme.BLACK : Theme.GRAY, false);
    }

    private Hud() {}
}
