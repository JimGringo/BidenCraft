package net.thog.bidencraft.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.thog.bidencraft.helper.HiddenTabNames;

public class BidenCommands {
    public static void registerCommands(){
        CommandRegistrationCallback.EVENT.register(((commandDispatcher,
                                                     commandRegistryAccess,
                                                     registrationEnvironment) -> {
            commandDispatcher
                    .register(CommandManager.literal("bidencraft")
                            .requires(source -> source.hasPermissionLevel(2))
                            .then(CommandManager.literal("reloadtab")
                            .executes(BidenCommands::reloadTabCommand)));
        }));
    }

    private static int reloadTabCommand(CommandContext<ServerCommandSource> source) {
        HiddenTabNames.reload();

        return Command.SINGLE_SUCCESS;
    }
}
