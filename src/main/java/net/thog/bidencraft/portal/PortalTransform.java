package net.thog.bidencraft.portal;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public record PortalTransform(Vec3d from, Vec3d to, int quarterTurns) {

    public static PortalTransform between(Vec3d from, Direction fromFacing, Vec3d to, Direction toFacing) {
        int turns = toFacing.getHorizontalQuarterTurns() - fromFacing.getHorizontalQuarterTurns() + 2;
        return new PortalTransform(from, to, Math.floorMod(turns, 4));
    }

    public static Vec3d frontEdge(BlockPos pos, Direction facing, int width) {
        Vec3d center = Vec3d.ofBottomCenter(pos).offset(facing, 0.5);
        return width % 2 == 0 ? center.offset(right(facing), 0.5) : center;
    }

    public static Direction right(Direction facing) {
        return facing.rotateYCounterclockwise();
    }

    public Vec3d position(Vec3d pos) {
        return direction(pos.subtract(from)).add(to);
    }

    public Vec3d direction(Vec3d vec) {
        return switch (quarterTurns) {
            case 1 -> new Vec3d(-vec.z, vec.y, vec.x);
            case 2 -> new Vec3d(-vec.x, vec.y, -vec.z);
            case 3 -> new Vec3d(vec.z, vec.y, -vec.x);
            default -> vec;
        };
    }

    public PortalTransform inverse() {
        return new PortalTransform(to, from, (4 - quarterTurns) % 4);
    }

    public boolean isSameAs(PortalTransform other) {
        return quarterTurns == other.quarterTurns
                && from.squaredDistanceTo(other.from) < 0.01 && to.squaredDistanceTo(other.to) < 0.01;
    }

    public float yawOffset() {
        return quarterTurns == 3 ? -90.0F : quarterTurns * 90.0F;
    }
}
