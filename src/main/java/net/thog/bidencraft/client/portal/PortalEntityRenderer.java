package net.thog.bidencraft.client.portal;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.thog.bidencraft.portal.PortalEntity;

public class PortalEntityRenderer extends EntityRenderer<PortalEntity, PortalEntityRenderState> {

    public PortalEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(PortalEntity portal, Frustum frustum, double x, double y, double z) {
        return PortalRenderer.getView(portal) != null;
    }

    @Override
    public PortalEntityRenderState createRenderState() {
        return new PortalEntityRenderState();
    }

    @Override
    public void updateRenderState(PortalEntity portal, PortalEntityRenderState state, float tickProgress) {
        super.updateRenderState(portal, state, tickProgress);
        PortalView view = PortalRenderer.getView(portal);
        state.layer = view == null ? null : view.drawLayer;
        state.near = view != null && view.near;
        state.facing = portal.getFacing();
        state.portalWidth = portal.getPortalWidth();
        state.portalHeight = portal.getPortalHeight();
    }

    @Override
    public void render(PortalEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        if (state.layer == null) return;
        queue.submitCustom(matrices, state.layer, (entry, vertices) -> PortalShape.draw(vertices, entry.getPositionMatrix(),
                state.facing, state.portalWidth, state.portalHeight, state.near));
    }
}
