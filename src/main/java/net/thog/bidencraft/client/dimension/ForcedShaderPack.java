package net.thog.bidencraft.client.dimension;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.config.IrisConfig;
import net.irisshaders.iris.gui.screen.ShaderPackScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.thog.bidencraft.BidenCraft;

import java.io.IOException;
import java.nio.file.Files;

public class ForcedShaderPack {
    public static final String PACK = "TheCodyNelsonClassic.zip";

    private static boolean wanted;
    private static boolean active;

    public static boolean isActive() {
        return active;
    }

    public static void tick(MinecraftClient client) {
        if (active && ShaderPackScreen.class.isInstance(client.currentScreen)) {
            client.currentScreen.close();
            tell(client, "Shaders can't be changed here");
        }

        if (wanted == HotDogiaRules.apply()) return;
        wanted = !wanted;

        if (wanted && !Files.exists(Iris.getShaderpacksDirectory().resolve(PACK))) {
            tell(client, "This dimension needs the shader pack " + PACK + " in your shaderpacks folder");
            return;
        }
        if (active == wanted) return;
        active = wanted;

        IrisConfig config = Iris.getIrisConfig();
        String pack = config.areShadersEnabled() ? config.getShaderPackName().orElse(null) : null;
        if (pack == null ? Iris.getCurrentPack().isEmpty() : pack.equals(Iris.getCurrentPackName())) return;
        try {
            Iris.reload();
        } catch (IOException e) {
            BidenCraft.LOGGER.error("Could not switch the shader pack", e);
        }
    }

    private static void tell(MinecraftClient client, String message) {
        if (client.player != null) client.player.sendMessage(Text.literal(message), false);
    }
}
