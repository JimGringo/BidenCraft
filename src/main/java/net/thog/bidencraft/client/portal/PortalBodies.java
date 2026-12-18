package net.thog.bidencraft.client.portal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalMovedPayload;
import net.thog.bidencraft.portal.PortalTransform;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PortalBodies {
    private static final double REACH = 0.5;
    private static final int PASSING_TICKS = 10;
    private static final double MAX_DRIFT = 0.75;
    private static final double OWN_HEAD_RADIUS = 0.75;

    private static final Map<Entity, Passing> PASSING = new HashMap<>();
    private static final List<Copy> COPIES = new ArrayList<>();

    private record Passing(Vec3d planePoint, Direction facing, PortalTransform transform, long until) {
    }

    private record Copy(EntityRenderState state, PortalTransform transform) {
    }

    public static void tick(ClientWorld world) {
        PASSING.entrySet().removeIf(entry -> entry.getKey().isRemoved()
                || entry.getKey().getEntityWorld() != world
                || entry.getValue().until < world.getTime());

        List<PortalEntity> portals = findPortals(world);
        if (portals.isEmpty()) return;
        for (Entity entity : world.getEntities()) {
            if (entity instanceof PortalEntity || entity.hasVehicle()) continue;
            Vec3d center = new Vec3d(0.0, entity.getHeight() / 2.0, 0.0);
            Vec3d previous = new Vec3d(entity.lastX, entity.lastY, entity.lastZ).add(center);
            for (PortalEntity portal : portals) {
                if (portal.isCrossedBy(previous, entity.getEntityPos().add(center))) {
                    PASSING.put(entity, new Passing(portal.getEntityPos(), portal.getFacing(), portal.getTransform(), world.getTime() + PASSING_TICKS));
                }
            }
        }
    }

    public static void onMoved(PortalMovedPayload payload) {
        MinecraftClient client = MinecraftClient.getInstance();
        client.getPacketApplyBatcher().apply();
        ClientWorld world = client.world;
        if (world == null || !(world.getEntityById(payload.portalId()) instanceof PortalEntity portal)) return;
        Entity entity = world.getEntityById(payload.entityId());
        if (entity == null || entity == client.player) return;

        Vec3d target = payload.position();
        Vec3d before = entity.getEntityPos();
        carry(entity, portal);
        if (before.squaredDistanceTo(target) < entity.getEntityPos().squaredDistanceTo(target)) {
            entity.setPosition(before);
        }

        if (entity.getInterpolator() != null) {
            entity.getInterpolator().clear();
            entity.updateTrackedPositionAndAngles(target, payload.yaw(), payload.pitch());
        } else {
            entity.setYaw(payload.yaw());
            if (entity.getEntityPos().squaredDistanceTo(target) > MAX_DRIFT * MAX_DRIFT) {
                entity.setPosition(target);
            }
        }
        if (entity instanceof LivingEntity living) {
            living.updateTrackedHeadRotation(living.headYaw, 3);
        }
        entity.setVelocity(payload.velocity());
    }

    public static void carry(Entity entity, PortalEntity portal) {
        PortalTransform transform = portal.getTransform();
        float yawOffset = transform.yawOffset();
        Vec3d last = transform.position(new Vec3d(entity.lastX, entity.lastY, entity.lastZ));
        Vec3d lastRender = transform.position(new Vec3d(entity.lastRenderX, entity.lastRenderY, entity.lastRenderZ));

        entity.setPosition(transform.position(entity.getEntityPos()));
        entity.setVelocity(transform.direction(entity.getVelocity()));
        entity.lastX = last.x;
        entity.lastY = last.y;
        entity.lastZ = last.z;
        entity.lastRenderX = lastRender.x;
        entity.lastRenderY = lastRender.y;
        entity.lastRenderZ = lastRender.z;
        entity.setYaw(entity.getYaw() + yawOffset);
        entity.lastYaw += yawOffset;
        if (entity instanceof LivingEntity living) {
            living.headYaw += yawOffset;
            living.lastHeadYaw += yawOffset;
            living.bodyYaw += yawOffset;
            living.lastBodyYaw += yawOffset;
        }

        PASSING.put(entity, new Passing(portal.getDestinationCenter(), portal.getDestinationFacing(), transform.inverse(),
                entity.getEntityWorld().getTime() + PASSING_TICKS));
    }

    public static void collect(EntityRenderManager renderer, Camera camera, Frustum frustum, RenderTickCounter tickCounter, WorldRenderState states) {
        COPIES.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        List<PortalEntity> portals = findPortals(client.world);
        if (portals.isEmpty() && PASSING.isEmpty()) return;

        Vec3d cameraPos = camera.getCameraPos();
        for (Entity entity : client.world.getEntities()) {
            if (entity instanceof PortalEntity || entity.hasVehicle()) continue;
            float tickProgress = tickCounter.getTickProgress(!client.world.getTickManager().shouldSkipTick(entity));
            Vec3d pos = entity.getLerpedPos(tickProgress);
            for (PortalTransform transform : findTransforms(entity, pos, portals)) {
                Vec3d copyPos = transform.position(pos);
                double size = entity.getWidth() + 2.0;
                Box box = Box.of(copyPos.add(0.0, entity.getHeight() / 2.0, 0.0), size, entity.getHeight() + 2.0, size);
                if (!frustum.isVisible(box) || !entity.shouldRender(copyPos.squaredDistanceTo(cameraPos))) continue;
                if (isOwnHead(client, entity, copyPos, cameraPos)) continue;

                renderer.camera = new PortalCamera(camera, transform.inverse());
                EntityRenderState state = renderer.getAndUpdateRenderState(entity, tickProgress);
                renderer.camera = camera;
                state.leashDatas = null;
                if (!states.hasOutline) state.outlineColor = EntityRenderState.NO_OUTLINE;
                COPIES.add(new Copy(state, transform));
            }
        }
    }

    public static void submit(EntityRenderManager renderer, MatrixStack matrices, CameraRenderState camera, OrderedRenderCommandQueue queue) {
        for (Copy copy : COPIES) {
            EntityRenderState state = copy.state;
            Vec3d pos = copy.transform.position(new Vec3d(state.x, state.y, state.z)).subtract(camera.pos);
            Quaternionf turn = new Quaternionf().rotationY((float) Math.toRadians(-copy.transform.yawOffset()));

            CameraRenderState turnedCamera = new CameraRenderState();
            turnedCamera.initialized = camera.initialized;
            turnedCamera.pos = copy.transform.inverse().position(camera.pos);
            turnedCamera.blockPos = BlockPos.ofFloored(turnedCamera.pos);
            turnedCamera.entityPos = copy.transform.inverse().position(camera.entityPos);
            turnedCamera.orientation = turn.conjugate(new Quaternionf()).mul(camera.orientation);

            matrices.push();
            matrices.translate(pos.x, pos.y, pos.z);
            matrices.peek().getPositionMatrix().rotate(turn);
            renderer.render(state, turnedCamera, 0.0, 0.0, 0.0, matrices, queue);
            matrices.pop();
        }
        COPIES.clear();
    }

    private static List<PortalTransform> findTransforms(Entity entity, Vec3d pos, List<PortalEntity> portals) {
        List<PortalTransform> transforms = new ArrayList<>();
        Vec3d center = pos.add(0.0, entity.getHeight() / 2.0, 0.0);
        Box reach = entity.getBoundingBox().offset(pos.subtract(entity.getEntityPos())).expand(REACH);
        for (PortalEntity portal : portals) {
            if (portal.distanceInFront(center) >= 0.0 && reach.intersects(portal.getBoundingBox())) {
                transforms.add(portal.getTransform());
            }
        }

        Passing passing = PASSING.get(entity);
        if (passing != null) {
            double distance = center.subtract(passing.planePoint).dotProduct(Vec3d.of(passing.facing.getVector()));
            if (distance < entity.getWidth() / 2.0 + REACH
                    && transforms.stream().noneMatch(transform -> transform.isSameAs(passing.transform))) {
                transforms.add(passing.transform);
            }
        }
        return transforms;
    }

    private static boolean isOwnHead(MinecraftClient client, Entity entity, Vec3d copyPos, Vec3d cameraPos) {
        return entity instanceof ClientPlayerEntity && entity == client.getCameraEntity()
                && client.options.getPerspective().isFirstPerson()
                && copyPos.add(0.0, entity.getStandingEyeHeight(), 0.0).squaredDistanceTo(cameraPos) < OWN_HEAD_RADIUS * OWN_HEAD_RADIUS;
    }

    private static List<PortalEntity> findPortals(ClientWorld world) {
        List<PortalEntity> portals = new ArrayList<>();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof PortalEntity portal) portals.add(portal);
        }
        return portals;
    }
}
