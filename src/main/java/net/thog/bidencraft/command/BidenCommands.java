package net.thog.bidencraft.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;

public class BidenCommands {
    public static void registerCommands(){
        CommandRegistrationCallback.EVENT.register(((commandDispatcher,
                                                     commandRegistryAccess,
                                                     registrationEnvironment) -> {
            commandDispatcher
                    .register(CommandManager.literal("bidencraft")
                            .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                            .then(PortalCommand.build()));
        }));
    }
}
