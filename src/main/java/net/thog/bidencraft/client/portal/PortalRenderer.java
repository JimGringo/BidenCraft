package net.thog.bidencraft.client.portal;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.option.TextureFilteringMode;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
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
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PortalRenderer {
    private static final int MAX_DEPTH = 4;
    private static final int MAX_VIEWS = 6;
    private static final double MAX_DISTANCE = 96.0;
    private static final double NEAR_DISTANCE = 0.4;
    private static final double MIN_CLIP_DISTANCE = 0.02;
    private static final double SEAM_OVERLAP = 0.005;
    private static final float CROP_MARGIN = 0.05F;

    private static final List<PortalView> VIEWS = new ArrayList<>();
    private static Map<PortalEntity, PortalView> visibleLayers = Map.of();
    private static int viewsLeft;
    private static int viewsUsed;
    private static int frame;
    @Nullable
    private static PortalView activeView;
    @Nullable
    private static Camera activeCamera;
    private static List<UUID> viewPath = List.of();
    private static boolean shaders;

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
        return activeView == null || shaders ? null : activeView.framebuffer;
    }

    @Nullable
    public static Camera getShaderCamera() {
        return shaders ? activeCamera : null;
    }

    public static Collection<PortalView> getVisibleViews() {
        return visibleLayers.values();
    }

    public static int getFrame() {
        return frame;
    }

    public static List<UUID> getViewPath() {
        return viewPath;
    }

    public static int getPass() {
        return activeView == null ? 0 : activeView.index + 1;
    }

    @Nullable
    public static PortalView getView(PortalEntity portal) {
        return shaders ? null : visibleLayers.get(portal);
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
        shaders = PortalShaders.isPackInUse();
        viewsLeft = MAX_VIEWS;
        viewsUsed = 0;
        frame++;
        visibleLayers = renderVisible(camera, view, projection, cullProjection, null, List.of(), 0, blockOutline, tickCounter, world);
        world.render(camera, view, projection, cullProjection, blockOutline && PortalAim.getPortal() == null);
        if (shaders) drawPortals(visibleLayers, camera, view);
        visibleLayers = Map.of();
    }

    private static Map<PortalEntity, PortalView> renderVisible(Camera camera, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                                                                @Nullable PortalEntity entrance, List<UUID> path, int turns, boolean blockOutline, RenderTickCounter tickCounter, WorldPass world) {
        if (path.size() >= MAX_DEPTH || viewsLeft == 0) return Map.of();

        Matrix4f bobbing = shaders ? new Matrix4f(view).rotate(camera.getRotation()) : new Matrix4f();
        Vec3d eye = eyePosition(camera, new Matrix4f(projection).mul(bobbing));
        List<PortalEntity> portals = findVisible(camera, eye, view, cullProjection);
        portals.removeIf(portal -> !isNear(portal, eye)
                && PortalOcclusion.isHidden(MinecraftClient.getInstance().world, eye, entrance, portal, path));
        if (portals.size() > viewsLeft) portals = portals.subList(0, viewsLeft);
        viewsLeft -= portals.size();

        Map<PortalEntity, PortalView> layers = new HashMap<>();
        for (PortalEntity portal : portals) {
            Camera portalCamera = new PortalCamera(camera, portal.getTransform());
            Matrix4f portalView = new Matrix4f(bobbing).rotate(portalCamera.getRotation().conjugate(new Quaternionf()));
            Matrix4f portalCull = cropToPortal(portal, camera.getCameraPos(), view, projection, cullProjection);
            int portalTurns = turns + portal.getTransform().quarterTurns();
            List<UUID> portalPath = new ArrayList<>(path);
            portalPath.add(portal.getUuid());
            Map<PortalEntity, PortalView> nested =
                    renderVisible(portalCamera, portalView, projection, portalCull, portal, portalPath, portalTurns, false, tickCounter, world);

            PortalView target = nextView();
            target.near = isNear(portal, eye);
            target.drawLayer = !target.near ? target.layer : shaders ? target.nearShaderLayer : target.nearLayer;
            viewPath = portalPath;
            PortalSky.setViewTurns(portalTurns);
            renderView(target, portal, portalCamera, portal.getTransform().position(eye), portalView, projection, portalCull, nested,
                    blockOutline && portal == PortalAim.getPortal(), tickCounter, world);
            viewPath = List.of();
            PortalSky.setViewTurns(0);
            layers.put(portal, target);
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

    private static void renderView(PortalView target, PortalEntity portal, Camera camera, Vec3d eye, Matrix4f view, Matrix4f projection, Matrix4f cullProjection,
                                   Map<PortalEntity, PortalView> layers, boolean blockOutline, RenderTickCounter tickCounter, WorldPass world) {
        MinecraftClient client = MinecraftClient.getInstance();
        GpuBuffer savedSettings = RenderSystem.getGlobalSettingsUniform();
        GpuBufferSlice savedProjection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType savedType = RenderSystem.getProjectionType();
        CameraRenderState state = client.gameRenderer.getEntityRenderStates().cameraRenderState;
        Vec3d savedPos = state.pos;
        BlockPos savedBlockPos = state.blockPos;
        Quaternionf savedOrientation = state.orientation;
        boolean savedCulling = client.chunkCullingEnabled;

        Vector4f plane = clipPlane(view, camera.getCameraPos(), eye,
                portal.getDestinationCenter(), portal.getDestinationFacing());
        Matrix4f clipped = shaders ? projection : clipBehind(projection, plane);
        if (shaders) {
            PortalShaders.setClip(plane == null ? null : new Matrix4f(projection).invert().transpose().transform(plane),
                    target.framebuffer.textureWidth, target.framebuffer.textureHeight);
            Matrix4f viewProjection = new Matrix4f(projection).mul(view);
            Vec3d center = portal.getDestinationCenter().add(0.0, portal.getPortalHeight() / 2.0, 0.0).subtract(camera.getCameraPos());
            Vec3d side = Vec3d.of(PortalTransform.right(portal.getDestinationFacing()).getVector()).multiply(portal.getPortalWidth() / 2.0);
            Vector4f clipCenter = viewProjection.transform(new Vector4f(center.toVector3f(), 1.0F));
            Vector4f clipSide = viewProjection.transform(new Vector4f(side.toVector3f(), 0.0F));
            Vector4f clipUp = viewProjection.transform(new Vector4f(0.0F, portal.getPortalHeight() / 2.0F, 0.0F, 0.0F));
            PortalShaders.setOpening(clipCenter, clipSide, clipUp, target.framebuffer.textureWidth, target.framebuffer.textureHeight);
            target.scene.setOpening(PortalShaders.getOpening(), clipCenter, clipSide, clipUp, target.near);
        }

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
        activeCamera = camera;
        visibleLayers = layers;
        try {
            world.render(camera, view, clipped, cullProjection, blockOutline);
            if (shaders) {
                drawPortals(layers, camera, view);
                RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                        client.getFramebuffer().getColorAttachment(), target.framebuffer.getColorAttachment(),
                        0, 0, 0, 0, 0, target.framebuffer.textureWidth, target.framebuffer.textureHeight);
            }
        } finally {
            PortalShaders.setClip(null, 1, 1);
            activeView = null;
            activeCamera = null;
            visibleLayers = Map.of();
            client.chunkCullingEnabled = savedCulling;
            state.pos = savedPos;
            state.blockPos = savedBlockPos;
            state.orientation = savedOrientation;
            RenderSystem.setProjectionMatrix(savedProjection, savedType);
            RenderSystem.setGlobalSettingsUniform(savedSettings);
        }
    }

    private static void drawPortals(Map<PortalEntity, PortalView> layers, Camera camera, Matrix4f view) {
        Vec3d pos = camera.getCameraPos();
        RenderSystem.getModelViewStack().pushMatrix().set(view);
        for (Map.Entry<PortalEntity, PortalView> entry : layers.entrySet()) {
            PortalEntity portal = entry.getKey();
            Vector3f origin = portal.getEntityPos().subtract(pos).toVector3f();
            BufferBuilder vertices = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
            PortalShape.draw(vertices, new Matrix4f().translation(origin), portal.getFacing(),
                    portal.getPortalWidth(), portal.getPortalHeight(), entry.getValue().near);
            entry.getValue().drawLayer.draw(vertices.end());
        }
        RenderSystem.getModelViewStack().popMatrix();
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

    @Nullable
    private static Vector4f clipPlane(Matrix4f view, Vec3d cameraPos, Vec3d eye, Vec3d planePoint, Direction facing) {
        Vec3d normal = Vec3d.of(facing.getVector());
        if (eye.subtract(planePoint).dotProduct(normal) > -MIN_CLIP_DISTANCE) return null;

        double distance = cameraPos.subtract(planePoint).dotProduct(normal) + SEAM_OVERLAP;
        return new Matrix4f(view).invert().transpose().transform(new Vector4f(normal.toVector3f(), (float) distance));
    }

    private static Matrix4f clipBehind(Matrix4f projection, @Nullable Vector4f plane) {
        if (plane == null) return new Matrix4f(projection);

        Matrix4f inverse = new Matrix4f(projection).invert();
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
