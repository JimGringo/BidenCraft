package net.thog.bidencraft.mixin;

import net.minecraft.entity.ai.pathing.PathContext;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.PathNodeMaker;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.mob.MobEntity;
import net.thog.bidencraft.portal.PortalPaths;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PathNodeMaker.class)
public abstract class PathNodeMakerPortalMixin implements PortalPaths.NodeSource {
    @Shadow
    protected PathContext context;

    @Shadow
    protected abstract PathNode getNode(int x, int y, int z);

    @Shadow
    public abstract PathNodeType getNodeType(PathContext context, int x, int y, int z, MobEntity mob);

    @Override
    public PathNode bidencraft$getNode(int x, int y, int z) {
        return this.getNode(x, y, z);
    }

    @Override
    public PathNodeType bidencraft$getType(int x, int y, int z, MobEntity mob) {
        return this.getNodeType(this.context, x, y, z, mob);
    }
}
