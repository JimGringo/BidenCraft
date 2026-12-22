package net.thog.bidencraft.mixin.iris;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.irisshaders.iris.uniforms.CelestialUniforms;
import net.thog.bidencraft.client.portal.PortalSky;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CelestialUniforms.class, remap = false)
public class CelestialUniformsMixin {
    @WrapOperation(method = {"getCelestialPosition", "getCelestialPositionInWorldSpace", "getEndFlashPosition", "getEndFlashPositionInWorldSpace"},
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;rotate(Lorg/joml/Quaternionfc;)Lorg/joml/Matrix4f;", ordinal = 0))
    private Matrix4f bidencraft$turnSun(Matrix4f matrix, Quaternionfc rotation, Operation<Matrix4f> original) {
        return original.call(matrix.rotate(PortalSky.getTurn()), rotation);
    }
}
