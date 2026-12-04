package net.ethereum.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ethereum.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException e) {
            return;
        }
        try {
            Theme.accentIndex = Math.floorMod(Integer.parseInt(p.getProperty("accent", "0")), Theme.ACCENTS.length);
        } catch (NumberFormatException e) {
            Theme.accentIndex = 0;
        }
        for (Module m : Modules.ALL) {
            String v = p.getProperty(m.name);
            if (v != null) m.setEnabled(Boolean.parseBoolean(v));
            m.anim = m.isEnabled() ? 1 : 0;
            m.favorite = Boolean.parseBoolean(p.getProperty(m.name + ".favorite"));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Modules.ALL) {
            p.setProperty(m.name, Boolean.toString(m.isEnabled()));
            p.setProperty(m.name + ".favorite", Boolean.toString(m.favorite));
        }
        p.setProperty("accent", Integer.toString(Theme.accentIndex));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Ethereum Client");
        } catch (IOException e) {
            System.err.println("Ethereum: could not save config: " + e);
        }
    }

    private Config() {}
}
