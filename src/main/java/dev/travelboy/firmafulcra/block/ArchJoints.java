package dev.travelboy.firmafulcra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.PipeBlock;

/**
 * Shared by column drums and capitals: one boolean per side that is true when an arch stone springs from that
 * side, so the model can show a stone joint filling the gap between the round drum and the square arch stone.
 * Purely visual; it changes no shape or support.
 */
final class ArchJoints {
    static final BooleanProperty NORTH = PipeBlock.NORTH;
    static final BooleanProperty EAST = PipeBlock.EAST;
    static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    static final BooleanProperty WEST = PipeBlock.WEST;

    private ArchJoints() {}

    static BooleanProperty property(Direction d) {
        return switch (d) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> EAST;
        };
    }

    static void addTo(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    static BlockState defaults(BlockState state) {
        return state.setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false);
    }

    /** True if the block on side {@code d} is an arch stone running along that side's axis. */
    static boolean joins(BlockState neighbour, Direction d) {
        return neighbour.getBlock() instanceof ArchBlock && neighbour.getValue(ArchBlock.AXIS) == d.getAxis();
    }

    static BlockState update(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            state = state.setValue(property(d), joins(level.getBlockState(pos.relative(d)), d));
        }
        return state;
    }
}
