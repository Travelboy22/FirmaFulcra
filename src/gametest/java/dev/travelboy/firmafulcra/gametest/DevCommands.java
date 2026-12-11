package dev.travelboy.firmafulcra.gametest;

import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.RegisterCommandsEvent;

import dev.travelboy.firmafulcra.FirmaFulcra;

/**
 * Dev-only (gametest source set, never in the mod jar): {@code /fulcradev mine <pos> [count]} breaks blocks as the
 * player does (ServerPlayerGameMode.destroyBlock, so BlockEvent.BreakEvent fires and TFC's collapse check runs).
 * The test bridge cannot left-click in the world, so in-game collapse tests use this.
 */
@EventBusSubscriber(modid = FirmaFulcra.MOD_ID)
public final class DevCommands {
    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("fulcradev").requires(s -> s.hasPermission(2))
            .then(Commands.literal("mine").then(Commands.argument("pos", BlockPosArgument.blockPos())
                .executes(ctx -> mine(ctx.getSource().getPlayerOrException(), BlockPosArgument.getLoadedBlockPos(ctx, "pos"))))));
    }

    private static int mine(ServerPlayer player, BlockPos pos) {
        String before = player.level().getBlockState(pos).toString();
        boolean ok = player.gameMode.destroyBlock(pos);
        player.sendSystemMessage(Component.literal("mined " + pos.toShortString() + " " + before + " -> " + ok));
        return ok ? 1 : 0;
    }

    private DevCommands() {}
}
