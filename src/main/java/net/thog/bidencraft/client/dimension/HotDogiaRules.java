package net.thog.bidencraft.client.dimension;

import net.minecraft.client.MinecraftClient;
import net.thog.bidencraft.dimension.BidenDimensions;

public class HotDogiaRules {
    public static final String DEBUG_TEXT = "Not Allowed";

    public static boolean apply() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null && client.interactionManager != null
                && BidenDimensions.isRestricted(client.world, client.interactionManager.getCurrentGameMode());
    }
}
