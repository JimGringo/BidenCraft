package net.thog.bidencraft.client.portal;

import net.minecraft.client.world.ClientWorld;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

public class PortalSky {
    @Nullable
    private static ClientWorld world;
    private static int crossedTurns;
    private static int viewTurns;

    public static void tick(ClientWorld current) {
        if (world != current) crossedTurns = 0;
        world = current;
    }

    public static void crossed(int quarterTurns) {
        crossedTurns = (crossedTurns + quarterTurns) % 4;
    }

    public static void setViewTurns(int quarterTurns) {
        viewTurns = quarterTurns;
    }

    public static Quaternionf getTurn() {
        return new Quaternionf().rotationY((float) Math.toRadians(-90.0 * ((crossedTurns + viewTurns) % 4)));
    }

    public static Matrix4f getTurnMatrix() {
        return new Matrix4f().rotation(getTurn());
    }
}
