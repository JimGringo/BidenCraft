package net.thog.bidencraft.mixin.voicechat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.maxhenkel.voicechat.voice.server.ServerPlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalHearing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = ServerPlayerManager.class, remap = false)
public class ServerPlayerManagerMixin {
    private static final double EYE_HEIGHT_MARGIN = 2.0;

    @ModifyReturnValue(method = "getPlayersInRange", at = @At("RETURN"))
    private static Collection<ServerPlayerEntity> bidencraft$addPlayersNearThroughPortals(
            Collection<ServerPlayerEntity> players, @Local(argsOnly = true) ServerWorld world, @Local(argsOnly = true) Vec3d pos,
            @Local(argsOnly = true) double range, @Local(argsOnly = true) Predicate<ServerPlayerEntity> filter) {
        List<PortalHearing.Opening> openings = PortalHearing.getOpenings(world);
        if (openings.isEmpty()) return players;

        List<ServerPlayerEntity> hearing = new ArrayList<>(players);
        List<ServerPlayerEntity> everyone = world.getPlayers();
        for (int i = 0; i < everyone.size(); i++) {
            ServerPlayerEntity player = everyone.get(i);
            if (!players.contains(player) && (filter == null || filter.test(player))
                    && PortalHearing.canHear(openings, player.getEntityPos(), pos, range + EYE_HEIGHT_MARGIN)) {
                hearing.add(player);
            }
        }
        return hearing;
    }
}
