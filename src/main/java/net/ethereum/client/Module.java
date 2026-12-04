package net.ethereum.client;

import net.minecraft.client.Minecraft;

public class Module {
    public enum Category { HUD, UTILITY, VISUAL }

    public final String name;
    public final String description;
    public final Category category;
    public boolean favorite;
    public float anim;
    private boolean enabled;

    public Module(String name, String description, Category category, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabledByDefault;
        this.anim = enabledByDefault ? 1 : 0;
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (!value) onDisable(Minecraft.getInstance());
    }

    public void onTick(Minecraft mc) {}

    public void onDisable(Minecraft mc) {}
}
