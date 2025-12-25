package net.thog.bidencraft.mixin;

import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.thog.bidencraft.helper.HiddenTabNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PlayerListS2CPacket.Entry.class)
public class HidePlayerJoin {
    @ModifyConstant(method = "<init>(Lnet/minecraft/server/network/ServerPlayerEntity;)V", constant = @Constant(intValue = 1, ordinal = 0))
    private static int styledPlayerList$hideRealPlayer(int constant, ServerPlayerEntity player) {
        System.out.println(HiddenTabNames.isHidden(player.getName().getString()));
        return HiddenTabNames.isHidden(player.getName().getString()) ? 0 : 1;
    }
}