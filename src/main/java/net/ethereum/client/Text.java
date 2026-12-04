package net.ethereum.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Text in the client's own font. */
public final class Text {
    private static final Style STYLE = Style.EMPTY.withFont(
        new FontDescription.Resource(Identifier.fromNamespaceAndPath("ethereum", "ui")));

    public static Component of(String s) {
        return Component.literal(s).withStyle(STYLE);
    }

    private Text() {}
}
