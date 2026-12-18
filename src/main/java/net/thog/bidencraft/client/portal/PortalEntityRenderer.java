package net.thog.bidencraft.client.portal;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalTransform;
import org.joml.Matrix4f;

public class PortalEntityRenderer extends EntityRenderer<PortalEntity, PortalEntityRenderState> {

    public PortalEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(PortalEntity portal, Frustum frustum, double x, double y, double z) {
        return PortalRenderer.getLayer(portal) != null;
    }

    @Override
    public PortalEntityRenderState createRenderState() {
        return new PortalEntityRenderState();
    }

    @Override
    public void updateRenderState(PortalEntity portal, PortalEntityRenderState state, float tickProgress) {
        super.updateRenderState(portal, state, tickProgress);
        state.layer = PortalRenderer.getLayer(portal);
        state.right = PortalTransform.right(portal.getFacing());
        state.portalWidth = portal.getPortalWidth();
        state.portalHeight = portal.getPortalHeight();
    }

    @Override
    public void render(PortalEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (state.layer == null) return;
        float x = state.right.getOffsetX() * state.portalWidth / 2.0F;
        float z = state.right.getOffsetZ() * state.portalWidth / 2.0F;
        float height = state.portalHeight;
        queue.submitCustom(matrices, state.layer, (entry, vertices) -> {
            Matrix4f matrix = entry.getPositionMatrix();
            vertices.vertex(matrix, -x, 0.0F, -z);
            vertices.vertex(matrix, x, 0.0F, z);
            vertices.vertex(matrix, x, height, z);
            vertices.vertex(matrix, -x, height, -z);
        });
    }
}
