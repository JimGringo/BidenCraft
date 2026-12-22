package net.thog.bidencraft.client.portal;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class PortalScene {
    public final Matrix3f opening = new Matrix3f();
    public final Vector3f clipZ = new Vector3f();
    public final Vector3f clipW = new Vector3f();
    public boolean near;
    public int texture;
    public int width;
    public int height;
    public int format;
    public int frame = -1;

    public void setOpening(Matrix4f window, Vector4f center, Vector4f side, Vector4f up, boolean near) {
        window.get3x3(this.opening);
        this.clipZ.set(side.z, up.z, center.z);
        this.clipW.set(side.w, up.w, center.w);
        this.near = near;
    }
}
