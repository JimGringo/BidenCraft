package net.thog.bidencraft.client.portal;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Direction;
import net.thog.bidencraft.portal.PortalTransform;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class PortalShape {
    private static final float NEAR_DEPTH = 0.03F;
    private static final float NEAR_INSET = 0.01F;

    public static void draw(VertexConsumer vertices, Matrix4f matrix, Direction facing, float width, float height, boolean near) {
        Vector3f[] front = corners(facing, width / 2.0F, 0.0F, height, 0.0F);
        if (!near) {
            quad(vertices, matrix, front[0], front[1], front[2], front[3]);
            return;
        }

        Vector3f[] back = corners(facing, width / 2.0F - NEAR_INSET, NEAR_INSET, height - NEAR_INSET, NEAR_DEPTH);
        quad(vertices, matrix, back[0], back[1], back[2], back[3]);
        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;
            quad(vertices, matrix, front[i], front[next], back[next], back[i]);
        }
    }

    private static Vector3f[] corners(Direction facing, float side, float bottom, float top, float depth) {
        Vector3f right = PortalTransform.right(facing).getUnitVector().mul(side);
        Vector3f behind = facing.getUnitVector().mul(-depth);
        return new Vector3f[]{
                new Vector3f(behind).sub(right).add(0.0F, bottom, 0.0F),
                new Vector3f(behind).add(right).add(0.0F, bottom, 0.0F),
                new Vector3f(behind).add(right).add(0.0F, top, 0.0F),
                new Vector3f(behind).sub(right).add(0.0F, top, 0.0F)
        };
    }

    private static void quad(VertexConsumer vertices, Matrix4f matrix, Vector3f... corners) {
        for (Vector3f corner : corners) {
            vertices.vertex(matrix, corner.x, corner.y, corner.z);
        }
    }
}
