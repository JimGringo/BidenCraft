package net.thog.bidencraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.PathNodeMaker;
import net.minecraft.entity.ai.pathing.PathNodeNavigator;
import net.minecraft.entity.ai.pathing.TargetPathNode;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkCache;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalPaths;
import net.thog.bidencraft.portal.PortalReach;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

@Mixin(PathNodeNavigator.class)
public class PathNodeNavigatorPortalMixin {
    @Unique
    private List<PortalEntity> bidencraft$portals = List.of();
    @Unique
    private MobEntity bidencraft$mob;
    @Unique
    private float bidencraft$followRange;

    @Inject(method = "findPathToAny(Lnet/minecraft/world/chunk/ChunkCache;Lnet/minecraft/entity/mob/MobEntity;Ljava/util/Set;FIF)Lnet/minecraft/entity/ai/pathing/Path;", at = @At("HEAD"))
    private void bidencraft$findPortals(ChunkCache world, MobEntity mob, Set<BlockPos> positions, float followRange, int distance,
                                        float rangeMultiplier, CallbackInfoReturnable<Path> cir) {
        this.bidencraft$mob = mob;
        this.bidencraft$followRange = followRange;
        this.bidencraft$portals = PortalReach.findNear(mob.getEntityWorld(), mob.getBoundingBox().expand(followRange));
    }

    @Inject(method = "findPathToAny(Lnet/minecraft/world/chunk/ChunkCache;Lnet/minecraft/entity/mob/MobEntity;Ljava/util/Set;FIF)Lnet/minecraft/entity/ai/pathing/Path;", at = @At("RETURN"))
    private void bidencraft$forgetPortals(CallbackInfoReturnable<Path> cir) {
        this.bidencraft$mob = null;
        this.bidencraft$portals = List.of();
    }

    @WrapOperation(method = "findPathToAny(Lnet/minecraft/entity/ai/pathing/PathNode;Ljava/util/Map;FIF)Lnet/minecraft/entity/ai/pathing/Path;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/PathNodeMaker;getSuccessors([Lnet/minecraft/entity/ai/pathing/PathNode;Lnet/minecraft/entity/ai/pathing/PathNode;)I"))
    private int bidencraft$connectPortals(PathNodeMaker maker, PathNode[] successors, PathNode node, Operation<Integer> original) {
        int count = original.call(maker, successors, node);
        return this.bidencraft$portals.isEmpty() ? count
                : PortalPaths.connect(this.bidencraft$portals, this.bidencraft$mob, (PortalPaths.NodeSource) maker, successors, node, count);
    }

    @WrapOperation(method = "findPathToAny(Lnet/minecraft/entity/ai/pathing/PathNode;Ljava/util/Map;FIF)Lnet/minecraft/entity/ai/pathing/Path;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/PathNodeNavigator;getDistance(Lnet/minecraft/entity/ai/pathing/PathNode;Lnet/minecraft/entity/ai/pathing/PathNode;)F"))
    private float bidencraft$stepDistance(PathNodeNavigator navigator, PathNode from, PathNode to, Operation<Float> original) {
        float direct = original.call(navigator, from, to);
        return this.bidencraft$portals.isEmpty() ? direct
                : PortalPaths.distance(this.bidencraft$portals, this.bidencraft$mob, from, to, direct);
    }

    @WrapOperation(method = "calculateDistances",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/PathNode;getDistance(Lnet/minecraft/entity/ai/pathing/PathNode;)F"))
    private float bidencraft$targetDistance(PathNode from, PathNode to, Operation<Float> original) {
        float direct = original.call(from, to);
        return this.bidencraft$portals.isEmpty() ? direct
                : PortalPaths.distance(this.bidencraft$portals, this.bidencraft$mob, from, to, direct);
    }

    @WrapOperation(method = "calculateDistances",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/pathing/TargetPathNode;updateNearestNode(FLnet/minecraft/entity/ai/pathing/PathNode;)V"))
    private void bidencraft$keepOpeningsClear(TargetPathNode target, float distance, PathNode node, Operation<Void> original) {
        if (this.bidencraft$portals.isEmpty() || target.getNearestNode() == null
                || PortalPaths.canStopAt(this.bidencraft$portals, this.bidencraft$mob, node, distance, this.bidencraft$followRange)) {
            original.call(target, distance, node);
        }
    }
}
