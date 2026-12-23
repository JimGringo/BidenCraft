package net.thog.bidencraft.portal;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class PortalEntity extends Entity {
    private static final TrackedData<Direction> FACING = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.FACING);
    private static final TrackedData<BlockPos> DESTINATION = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    private static final TrackedData<Direction> DESTINATION_FACING = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.FACING);
    private static final TrackedData<Integer> WIDTH = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HEIGHT = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private static final double THICKNESS = 0.05;

    public PortalEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public static PortalEntity create(World world, BlockPos pos, Direction facing,
                                      BlockPos destination, Direction destinationFacing, int width, int height) {
        PortalEntity portal = new PortalEntity(BidenPortals.PORTAL, world);
        portal.dataTracker.set(FACING, facing);
        portal.dataTracker.set(DESTINATION, destination);
        portal.dataTracker.set(DESTINATION_FACING, destinationFacing);
        portal.dataTracker.set(WIDTH, width);
        portal.dataTracker.set(HEIGHT, height);
        portal.refreshPositionAndAngles(PortalTransform.frontEdge(pos, facing, width), 0.0F, 0.0F);
        return portal;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(FACING, Direction.NORTH);
        builder.add(DESTINATION, BlockPos.ORIGIN);
        builder.add(DESTINATION_FACING, Direction.NORTH);
        builder.add(WIDTH, 1);
        builder.add(HEIGHT, 2);
    }

    public Direction getFacing() {
        return this.dataTracker.get(FACING);
    }

    public Direction getDestinationFacing() {
        return this.dataTracker.get(DESTINATION_FACING);
    }

    public int getPortalWidth() {
        return this.dataTracker.get(WIDTH);
    }

    public int getPortalHeight() {
        return this.dataTracker.get(HEIGHT);
    }

    public Vec3d getDestinationCenter() {
        return PortalTransform.frontEdge(this.dataTracker.get(DESTINATION), getDestinationFacing(), getPortalWidth());
    }

    public PortalTransform getTransform() {
        return PortalTransform.between(getEntityPos(), getFacing(), getDestinationCenter(), getDestinationFacing());
    }

    public double distanceInFront(Vec3d pos) {
        return pos.subtract(getEntityPos()).dotProduct(Vec3d.of(getFacing().getVector()));
    }

    public boolean isWithinFrame(Vec3d pos, double margin) {
        Vec3d offset = pos.subtract(getEntityPos());
        double sideways = offset.dotProduct(Vec3d.of(PortalTransform.right(getFacing()).getVector()));
        return Math.abs(sideways) <= getPortalWidth() / 2.0 + margin
                && offset.y >= -margin && offset.y <= getPortalHeight() + margin;
    }

    public boolean isCrossedBy(Vec3d previous, Vec3d current) {
        if (distanceInFront(previous) < 0.0 || distanceInFront(current) >= 0.0) return false;
        return isWithinFrame(crossingPoint(previous, current), 0.0);
    }

    public Vec3d crossingPoint(Vec3d previous, Vec3d current) {
        double before = distanceInFront(previous);
        return previous.lerp(current, before / (before - distanceInFront(current)));
    }

    public boolean leadsTo(PortalEntity other) {
        return getDestinationCenter().squaredDistanceTo(other.getEntityPos()) < 0.01
                && getDestinationFacing() == other.getFacing();
    }

    @Override
    public void tick() {
        if (!(getEntityWorld() instanceof ServerWorld world)) return;

        for (Entity entity : world.getOtherEntities(this, getBoundingBox().expand(4.0))) {
            if (entity instanceof PlayerEntity || entity instanceof PortalEntity || entity.hasVehicle() || entity.hasPassengers()) continue;

            Vec3d center = new Vec3d(0.0, entity.getHeight() / 2.0, 0.0);
            Vec3d previous = new Vec3d(entity.lastX, entity.lastY, entity.lastZ).add(center);
            if (isCrossedBy(previous, entity.getEntityPos().add(center))) {
                moveThrough(entity);
            }
        }
    }

    public void moveThrough(Entity entity) {
        PortalTransform transform = getTransform();
        float yawOffset = transform.yawOffset();
        Vec3d velocity = transform.direction(entity.getVelocity());
        float headYaw = entity.getHeadYaw() + yawOffset;
        entity.refreshPositionAndAngles(transform.position(entity.getEntityPos()), entity.getYaw() + yawOffset, entity.getPitch());
        entity.setVelocity(velocity);
        if (entity instanceof LivingEntity living) {
            living.setHeadYaw(headYaw);
            living.setBodyYaw(living.bodyYaw + yawOffset);
        }
        if (entity instanceof MobEntity mob) {
            PortalPaths.crossed(mob);
        }
        if (entity.getEntityWorld() instanceof ServerWorld) {
            PortalMovedPayload payload = PortalMovedPayload.of(entity, this);
            for (ServerPlayerEntity viewer : PlayerLookup.tracking(entity)) {
                ServerPlayNetworking.send(viewer, payload);
            }
        }
    }

    @Override
    protected Box calculateDefaultBoundingBox(Vec3d pos) {
        boolean alongX = getFacing().getAxis() == Direction.Axis.Z;
        double halfWidth = getPortalWidth() / 2.0;
        double x = alongX ? halfWidth : THICKNESS;
        double z = alongX ? THICKNESS : halfWidth;
        return new Box(pos.x - x, pos.y, pos.z - z, pos.x + x, pos.y + getPortalHeight(), pos.z + z);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (FACING.equals(data) || WIDTH.equals(data) || HEIGHT.equals(data)) {
            this.setBoundingBox(this.calculateBoundingBox());
        }
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public PistonBehavior getPistonBehavior() {
        return PistonBehavior.IGNORE;
    }

    @Override
    public boolean isImmuneToExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readCustomData(ReadView view) {
        this.dataTracker.set(FACING, view.read("facing", Direction.CODEC).orElse(Direction.NORTH));
        this.dataTracker.set(DESTINATION, view.read("destination", BlockPos.CODEC).orElse(getBlockPos()));
        this.dataTracker.set(DESTINATION_FACING, view.read("destination_facing", Direction.CODEC).orElse(Direction.NORTH));
        this.dataTracker.set(WIDTH, view.getInt("width", 1));
        this.dataTracker.set(HEIGHT, view.getInt("height", 2));
        moveToFrontEdge();
    }

    private void moveToFrontEdge() {
        double depth = getEntityPos().getComponentAlongAxis(getFacing().getAxis());
        if (Math.abs(depth - Math.floor(depth) - 0.5) < 0.01) setPosition(getEntityPos().offset(getFacing(), 0.5));
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.put("facing", Direction.CODEC, getFacing());
        view.put("destination", BlockPos.CODEC, this.dataTracker.get(DESTINATION));
        view.put("destination_facing", Direction.CODEC, getDestinationFacing());
        view.putInt("width", getPortalWidth());
        view.putInt("height", getPortalHeight());
    }
}
