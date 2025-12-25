package net.thog.bidencraft.helper;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public final class HiddenTabNames {
    private static final Set<String> HIDDEN = new HashSet<>();
    private static boolean loaded = false;

    private HiddenTabNames() {}

    private static void load() {
        HIDDEN.clear();
        Path configDir = FabricLoader.getInstance().getConfigDir();
        Path file = configDir.resolve("bidencraft-hidden-tab.txt");

        if (!Files.exists(file)) {
            loaded = true;
            System.out.println("[Bidencraft] No bidencraft-hidden-tab.txt found; no tab names hidden.");
            return;
        }

        try {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                HIDDEN.add(trimmed);
            }
            loaded = true;
            System.out.println("[Bidencraft] Loaded hidden tab names: " + HIDDEN);
        } catch (IOException e) {
            loaded = true;
            System.err.println("[Bidencraft] Failed to read bidencraft-hidden-tab.txt: " + e.getMessage());
        }
    }

    public static Set<String> get() {
        if (!loaded) {
            load();
        }
        return HIDDEN;
    }

    public static boolean isHidden(String name) {
        return get().contains(name);
    }

    public static void reload(){
        loaded = false;
        load();
    }
}
