package net.thog.bidencraft.client.fog;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.thog.bidencraft.block.BidenBlocks;
import org.jspecify.annotations.Nullable;

public class HotDogMeatFogModifier extends FogModifier {
    private static final int FOG_COLOR = ColorHelper.fromFloats(1.0F, 0.8F, 0.3F, 0.25F);

    @Override
    public int getFogColor(ClientWorld world, Camera camera, int viewDistance, float skyDarkness) {
        return FOG_COLOR;
    }

    @Override
    public void applyStartEndModifier(FogData data, Camera camera, ClientWorld world, float viewDistance, RenderTickCounter tickCounter) {
        data.environmentalStart = 0.0F;
        data.environmentalEnd = 2.0F;
        data.skyEnd = data.environmentalEnd;
        data.cloudEnd = data.environmentalEnd;
    }

    @Override
    public boolean shouldApply(@Nullable CameraSubmersionType submersionType, Entity cameraEntity) {
        if (cameraEntity == null) return false;
        BlockPos head = BlockPos.ofFloored(cameraEntity.getX(), cameraEntity.getEyeY(), cameraEntity.getZ());
        return cameraEntity.getEntityWorld().getBlockState(head).isOf(BidenBlocks.HOT_DOG_MEAT_BLOCK);
    }
}
