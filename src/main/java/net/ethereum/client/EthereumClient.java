package net.ethereum.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class EthereumClient implements ClientModInitializer {
    private boolean shiftWasDown;
    private boolean introShown;

    @Override
    public void onInitializeClient() {
        Config.load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ethereum", "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!introShown && mc.getOverlay() == null && mc.screen instanceof TitleScreen) {
                introShown = true;
                mc.setScreen(new IntroScreen(new MainMenu()));
            } else if (introShown && mc.screen != null && mc.screen.getClass() == TitleScreen.class) {
                mc.setScreen(new MainMenu());
            }

            boolean down = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (down && !shiftWasDown && mc.screen == null && mc.player != null) {
                mc.setScreen(new MenuScreen());
            }
            shiftWasDown = down;

            if (mc.player == null) return;
            for (Module m : Modules.ALL) {
                if (m.isEnabled()) m.onTick(mc);
            }
        });
    }
}
