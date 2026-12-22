package net.thog.bidencraft.client.portal;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.util.math.Direction;
import org.jspecify.annotations.Nullable;

public class PortalEntityRenderState extends EntityRenderState {
    @Nullable
    public RenderLayer layer;
    public Direction facing = Direction.NORTH;
    public boolean near;
    public float portalWidth;
    public float portalHeight;
}
