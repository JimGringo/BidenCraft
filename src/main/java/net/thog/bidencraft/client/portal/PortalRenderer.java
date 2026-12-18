package net.thog.bidencraft.client.portal;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.option.TextureFilteringMode;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalTransform;
import org.joml.Matrix3d;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PortalRenderer {
    private static final int MAX_DEPTH = 4;
    private static final int MAX_VIEWS = 6;
    private static final double MAX_DISTANCE = 96.0;
    private static final double NEAR_DISTANCE = 0.4;
    private static final double MIN_CLIP_DISTANCE = 0.02;
    private static final double SEAM_OVERLAP = 0.005;
    private static final float CROP_MARGIN = 0.05F;

    private static final List<PortalView> VIEWS = new ArrayList<>();
    private static Map<PortalEntity, RenderLayer> visibleLayers = Map.of();
    private static int viewsLeft;
    private static int viewsUsed;
    @Nullable
    private static PortalView activeView;

    @FunctionalInterface
    public interface WorldPass {
        void render(Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection, boolean blockOutline);
    }

    public static boolean isRenderingView() {
        return activeView != null;
    }

    @Nullable
    public static PortalView getActiveView() {
        return activeView;
    }

    @Nullable
    public static Framebuffer getFramebuffer() {
        return activeView == null ? null : activeView.framebuffer;
    }

    @Nullable
    public static RenderLayer getLayer(PortalEntity portal) {
        return visibleLayers.get(portal);
    }

    public static Vec3d eyePosition(Camera camera, Matrix4f projection) {
        Matrix3d rows = new Matrix3d(
                projection.m00(), projection.m01(), projection.m03(),
                projection.m10(), projection.m11(), projection.m13(),
                projection.m20(), projection.m21(), projection.m23());
        Vector3d eye = rows.invert().transform(new Vector3d(-projection.m30(), -projection.m31(), -projection.m33()));
        eye.rotate(new Quaterniond(camera.getRotation()));
        return camera.getCameraPos().add(eye.x, eye.y, eye.z);
    }

    public static void render(Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                              boolean blockOutline, RenderTickCounter tickCounter, WorldPass world) {
        viewsLeft = MAX_VIEWS;
        viewsUsed = 0;
        visibleLayers = renderVisible(camera, view, projection, cullProjection, 0, tickCounter, world);
        world.render(camera, view, projection, cullProjection, blockOutline);
        visibleLayers = Map.of();
    }

    private static Map<PortalEntity, RenderLayer> renderVisible(Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                                                                int depth, RenderTickCounter tickCounter, WorldPass world) {
        if (depth >= MAX_DEPTH || viewsLeft == 0) return Map.of();

        Vec3d eye = eyePosition(camera, projection);
        List<PortalEntity> portals = findVisible(camera, eye, view, cullProjection);
        if (portals.size() > viewsLeft) portals = portals.subList(0, viewsLeft);
        viewsLeft -= portals.size();

        Map<PortalEntity, RenderLayer> layers = new HashMap<>();
        for (PortalEntity portal : portals) {
            Camera portalCamera = new PortalCamera(camera, portal.getTransform());
            Matrix4f portalView = new Matrix4f().rotation(portalCamera.getRotation().conjugate(new Quaternionf()));
            Matrix4f portalCull = cropToPortal(portal, camera.getCameraPos(), view, projection, cullProjection);
            Map<PortalEntity, RenderLayer> nested =
                    renderVisible(portalCamera, portalView, projection, portalCull, depth + 1, tickCounter, world);

            PortalView target = nextView();
            renderView(target, portal, portalCamera, portalView, projection, portalCull, nested, tickCounter, world);
            layers.put(portal, isNear(portal, eye) ? target.nearLayer : target.layer);
        }
        return layers;
    }

    private static List<PortalEntity> findVisible(Camera camera, Vec3d eye, Matrix4f view, Matrix4f cullProjection) {
        Vec3d pos = camera.getCameraPos();
        Frustum frustum = new Frustum(view, cullProjection);
        frustum.setPosition(pos.x, pos.y, pos.z);

        List<PortalEntity> portals = new ArrayList<>();
        for (Entity entity : MinecraftClient.getInstance().world.getEntities()) {
            if (entity instanceof PortalEntity portal
                    && portal.distanceInFront(eye) >= 0.0
                    && portal.squaredDistanceTo(pos) < MAX_DISTANCE * MAX_DISTANCE
                    && (isNear(portal, eye) || frustum.isVisible(portal.getBoundingBox()))) {
                portals.add(portal);
            }
        }
        portals.sort(Comparator.comparingDouble(portal -> portal.squaredDistanceTo(pos)));
        return portals;
    }

    private static boolean isNear(PortalEntity portal, Vec3d eye) {
        return portal.distanceInFront(eye) < NEAR_DISTANCE && portal.isWithinFrame(eye, NEAR_DISTANCE);
    }

    private static PortalView nextView() {
        Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
        if (viewsUsed == VIEWS.size()) {
            VIEWS.add(new PortalView(viewsUsed, main.textureWidth, main.textureHeight));
        }
        PortalView view = VIEWS.get(viewsUsed++);
        view.resize(main.textureWidth, main.textureHeight);
        return view;
    }

    private static void renderView(PortalView target, PortalEntity portal, Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                                   Map<PortalEntity, RenderLayer> layers, RenderTickCounter tickCounter, WorldPass world) {
        MinecraftClient client = MinecraftClient.getInstance();
        GpuBuffer savedSettings = RenderSystem.getGlobalSettingsUniform();
        GpuBufferSlice savedProjection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType savedType = RenderSystem.getProjectionType();
        CameraRenderState state = client.gameRenderer.getEntityRenderStates().cameraRenderState;
        Vec3d savedPos = state.pos;
        BlockPos savedBlockPos = state.blockPos;
        Quaternionf savedOrientation = state.orientation;
        boolean savedCulling = client.chunkCullingEnabled;

        Matrix4f clipped = clipBehind(projection, view, camera.getCameraPos(), eyePosition(camera, projection),
                portal.getDestinationCenter(), portal.getDestinationFacing());

        target.globalSettings.set(
                target.framebuffer.textureWidth,
                target.framebuffer.textureHeight,
                client.options.getGlintStrength().getValue(),
                client.world.getTime(),
                tickCounter,
                client.options.getMenuBackgroundBlurrinessValue(),
                camera,
                client.options.getTextureFiltering().getValue() == TextureFilteringMode.RGSS
        );
        target.skyProjectionSlice = target.skyProjection.set(projection);
        RenderSystem.setProjectionMatrix(target.projection.set(clipped), ProjectionType.PERSPECTIVE);
        state.pos = camera.getCameraPos();
        state.blockPos = camera.getBlockPos().toImmutable();
        state.orientation = new Quaternionf(camera.getRotation());
        client.chunkCullingEnabled = false;
        activeView = target;
        visibleLayers = layers;
        try {
            world.render(camera, view, clipped, cullProjection, false);
        } finally {
            activeView = null;
            visibleLayers = Map.of();
            client.chunkCullingEnabled = savedCulling;
            state.pos = savedPos;
            state.blockPos = savedBlockPos;
            state.orientation = savedOrientation;
            RenderSystem.setProjectionMatrix(savedProjection, savedType);
            RenderSystem.setGlobalSettingsUniform(savedSettings);
        }
    }

    public static Runnable withSkyProjection(Runnable sky) {
        PortalView view = activeView;
        if (view == null) return sky;
        return () -> {
            GpuBufferSlice clipped = RenderSystem.getProjectionMatrixBuffer();
            RenderSystem.setProjectionMatrix(view.skyProjectionSlice, ProjectionType.PERSPECTIVE);
            sky.run();
            RenderSystem.setProjectionMatrix(clipped, ProjectionType.PERSPECTIVE);
        };
    }

    private static Matrix4f clipBehind(Matrix4f projection, Matrix4f view, Vec3d cameraPos, Vec3d eye, Vec3d planePoint, Direction facing) {
        Vec3d normal = Vec3d.of(facing.getVector());
        if (eye.subtract(planePoint).dotProduct(normal) > -MIN_CLIP_DISTANCE) return new Matrix4f(projection);

        double distance = cameraPos.subtract(planePoint).dotProduct(normal) + SEAM_OVERLAP;

        Matrix4f inverse = new Matrix4f(projection).invert();
        Vector3f viewNormal = view.transformDirection(normal.toVector3f());
        Vector4f plane = new Vector4f(viewNormal, (float) distance);
        Vector4f clipPlane = inverse.transpose(new Matrix4f()).transform(new Vector4f(plane));
        Vector4f corner = inverse.transform(new Vector4f(Math.signum(clipPlane.x), Math.signum(clipPlane.y), 1.0F, 1.0F));
        plane.mul(2.0F / plane.dot(corner));
        return new Matrix4f(projection).setRow(2, plane.sub(projection.getRow(3, new Vector4f())));
    }

    private static Matrix4f cropToPortal(PortalEntity portal, Vec3d cameraPos, Matrix4f view, Matrix4f projection, Matrix4f cullProjection) {
        Matrix4f viewProjection = new Matrix4f(projection).mul(view);
        Vec3d side = Vec3d.of(PortalTransform.right(portal.getFacing()).getVector()).multiply(portal.getPortalWidth() / 2.0);
        float minX = 1.0F, minY = 1.0F, maxX = -1.0F, maxY = -1.0F;
        for (int i = 0; i < 4; i++) {
            Vec3d corner = portal.getEntityPos().subtract(cameraPos)
                    .add(side.multiply((i & 1) * 2 - 1))
                    .add(0.0, (i >> 1) * portal.getPortalHeight(), 0.0);
            Vector4f clip = viewProjection.transform(new Vector4f(corner.toVector3f(), 1.0F));
            if (clip.w < 0.05F) return cullProjection;
            minX = Math.min(minX, clip.x / clip.w);
            maxX = Math.max(maxX, clip.x / clip.w);
            minY = Math.min(minY, clip.y / clip.w);
            maxY = Math.max(maxY, clip.y / clip.w);
        }

        minX = Math.max(minX - CROP_MARGIN, -1.0F);
        minY = Math.max(minY - CROP_MARGIN, -1.0F);
        maxX = Math.min(maxX + CROP_MARGIN, 1.0F);
        maxY = Math.min(maxY + CROP_MARGIN, 1.0F);
        if (maxX <= minX || maxY <= minY) return cullProjection;

        return new Matrix4f()
                .scale(2.0F / (maxX - minX), 2.0F / (maxY - minY), 1.0F)
                .translate(-(maxX + minX) / 2.0F, -(maxY + minY) / 2.0F, 0.0F)
                .mul(projection);
    }
}
