package net.thog.bidencraft.client.portal;

import net.minecraft.client.render.Camera;
import net.minecraft.world.attribute.EnvironmentAttributeInterpolator;
import net.thog.bidencraft.portal.PortalTransform;

public class PortalCamera extends Camera {
    private final Camera source;

    public PortalCamera(Camera source, PortalTransform transform) {
        this.source = source;
        this.update(source.getFocusedEntity().getEntityWorld(), source.getFocusedEntity(), true, false, source.getLastTickProgress());
        this.setRotation(source.getYaw() + transform.yawOffset(), source.getPitch());
        this.setPos(transform.position(source.getCameraPos()));
    }

    @Override
    public EnvironmentAttributeInterpolator getEnvironmentAttributeInterpolator() {
        return this.source.getEnvironmentAttributeInterpolator();
    }
}
