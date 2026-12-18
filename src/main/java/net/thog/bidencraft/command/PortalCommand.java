package net.thog.bidencraft.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.thog.bidencraft.portal.PortalEntity;

import java.util.Comparator;
import java.util.List;

public class PortalCommand {
    private static final int MAX_SIZE = 16;
    private static final SimpleCommandExceptionType BAD_FACING =
            new SimpleCommandExceptionType(Text.literal("Facing must be north, south, east or west"));
    private static final SimpleCommandExceptionType NO_PORTAL =
            new SimpleCommandExceptionType(Text.literal("No portal within 16 blocks"));

    public static LiteralArgumentBuilder<ServerCommandSource> build() {
        return CommandManager.literal("portal")
                .then(CommandManager.literal("create")
                        .then(position("from").then(facing("fromFacing")
                                .then(position("to").then(facing("toFacing")
                                        .executes(context -> create(context, 1, 2))
                                        .then(size("width").then(size("height")
                                                .executes(context -> create(context,
                                                        IntegerArgumentType.getInteger(context, "width"),
                                                        IntegerArgumentType.getInteger(context, "height"))))))))))
                .then(CommandManager.literal("remove").executes(PortalCommand::remove));
    }

    private static ArgumentBuilder<ServerCommandSource, ?> position(String name) {
        return CommandManager.argument(name, BlockPosArgumentType.blockPos());
    }

    private static ArgumentBuilder<ServerCommandSource, ?> size(String name) {
        return CommandManager.argument(name, IntegerArgumentType.integer(1, MAX_SIZE));
    }

    private static ArgumentBuilder<ServerCommandSource, ?> facing(String name) {
        return CommandManager.argument(name, StringArgumentType.word())
                .suggests((context, builder) -> CommandSource.suggestMatching(
                        Direction.Type.HORIZONTAL.stream().map(Direction::asString), builder));
    }

    private static Direction getFacing(CommandContext<ServerCommandSource> context, String name) throws CommandSyntaxException {
        Direction direction = Direction.byId(StringArgumentType.getString(context, name));
        if (direction == null || direction.getAxis().isVertical()) throw BAD_FACING.create();
        return direction;
    }

    private static int create(CommandContext<ServerCommandSource> context, int width, int height) throws CommandSyntaxException {
        ServerWorld world = context.getSource().getWorld();
        BlockPos from = BlockPosArgumentType.getLoadedBlockPos(context, "from");
        BlockPos to = BlockPosArgumentType.getLoadedBlockPos(context, "to");
        Direction fromFacing = getFacing(context, "fromFacing");
        Direction toFacing = getFacing(context, "toFacing");

        world.spawnEntity(PortalEntity.create(world, from, fromFacing, to, toFacing, width, height));
        world.spawnEntity(PortalEntity.create(world, to, toFacing, from, fromFacing, width, height));
        context.getSource().sendFeedback(() -> Text.literal("Linked " + from.toShortString() + " and " + to.toShortString()), true);
        return 1;
    }

    private static int remove(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();
        PortalEntity nearest = world.getEntitiesByClass(PortalEntity.class,
                        Box.of(source.getPosition(), 32.0, 32.0, 32.0), portal -> true).stream()
                .min(Comparator.comparingDouble(portal -> portal.squaredDistanceTo(source.getPosition())))
                .orElseThrow(NO_PORTAL::create);

        List<PortalEntity> partners = world.getEntitiesByClass(PortalEntity.class,
                Box.of(nearest.getDestinationCenter(), 2.0, 2.0, 2.0),
                portal -> portal != nearest && nearest.leadsTo(portal) && portal.leadsTo(nearest));
        partners.forEach(PortalEntity::discard);
        nearest.discard();
        source.sendFeedback(() -> Text.literal("Removed " + (partners.size() + 1) + " portals"), true);
        return 1;
    }
}
