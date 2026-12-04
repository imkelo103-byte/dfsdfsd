package net.ethereum.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Modules {
    public static final Module HUD = new Module("Info HUD", "Client name and coordinates", Module.Category.HUD, true);
    public static final Module MODULE_LIST = new Module("Module List", "Shows enabled modules", Module.Category.HUD, true);
    public static final Module KEYSTROKES = new Module("Keystrokes", "Shows movement keys", Module.Category.HUD, true);

    public static final Module SPRINT = new Module("Auto Sprint", "Holds sprint for you", Module.Category.UTILITY, false) {
        @Override public void onTick(Minecraft mc) {
            mc.options.keySprint.setDown(true);
        }
        @Override public void onDisable(Minecraft mc) {
            mc.options.keySprint.setDown(false);
        }
    };

    // Client-side night vision. Leaves a real potion effect alone.
    public static final Module FULLBRIGHT = new Module("Fullbright", "See clearly in the dark", Module.Category.VISUAL, false) {
        private MobEffectInstance ours;

        @Override public void onTick(Minecraft mc) {
            if (mc.player == null || mc.player.hasEffect(MobEffects.NIGHT_VISION)) return;
            ours = new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false);
            mc.player.addEffect(ours);
        }
        @Override public void onDisable(Minecraft mc) {
            if (mc.player != null && ours != null && mc.player.getEffect(MobEffects.NIGHT_VISION) == ours) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
            }
            ours = null;
        }
    };

    public static final Module FPS = new Module("FPS Display", "Frames per second", Module.Category.HUD, true);
    public static final Module CPS = new Module("CPS Counter", "Your clicks per second", Module.Category.HUD, false);
    public static final Module PING = new Module("Ping Display", "Server latency", Module.Category.HUD, false);
    public static final Module CLOCK = new Module("Clock", "Real-world time", Module.Category.HUD, false);
    public static final Module ARMOR = new Module("Armor HUD", "Armor and durability left", Module.Category.HUD, false);

    public static final Module DIRECTION = new Module("Direction HUD", "Which way you face", Module.Category.HUD, false);
    public static final Module BIOME = new Module("Biome Display", "Your current biome", Module.Category.HUD, false);
    public static final Module SPEED = new Module("Speedometer", "Blocks per second", Module.Category.HUD, false);
    public static final Module MEMORY = new Module("Memory Usage", "Java memory in use", Module.Category.HUD, false);
    public static final Module SERVER = new Module("Server Info", "Address you are on", Module.Category.HUD, false);
    public static final Module SESSION = new Module("Session Time", "Time since launch", Module.Category.HUD, false);
    public static final Module TOTEMS = new Module("Totem Counter", "Totems in your inventory", Module.Category.HUD, false);
    public static final Module COOLDOWN = new Module("Attack Cooldown", "Attack charge percent", Module.Category.HUD, false);
    public static String lastDeath;
    public static final Module DEATH = new Module("Death Location", "Remembers where you died", Module.Category.UTILITY, false) {
        @Override public void onTick(Minecraft mc) {
            if (mc.player != null && mc.player.isDeadOrDying()) {
                lastDeath = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            }
        }
    };

    public static final List<Module> ALL = List.of(HUD, MODULE_LIST, KEYSTROKES, FPS, CPS, PING, CLOCK, ARMOR, SPRINT, FULLBRIGHT,
        DIRECTION, BIOME, SPEED, MEMORY, SERVER, SESSION, TOTEMS, COOLDOWN, DEATH);

    private Modules() {}
}
