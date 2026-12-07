package dev.travelboy.firmafulcra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * A steel bearing that sits on top of a steel post. A steel truss may run its longer span
 * ({@code span_with_shoes}) only when both of its ends rest on shoes. The shoe itself supports no rock.
 * The side booleans mark where a truss meets the shoe, so the model shows a bracket joining the two.
 */
public class TrussShoeBlock extends Block implements KindPart {
    private static final VoxelShape SHAPE = Shapes.or(box(4, 0, 4, 12, 10, 12), box(1, 10, 1, 15, 16, 15));

    private static final BooleanProperty[] SIDES = {PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST};

    public TrussShoeBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (BooleanProperty p : SIDES) state = state.setValue(p, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIDES);
    }

    private static BooleanProperty side(Direction d) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(d);
    }

    private static boolean joins(BlockState neighbour) {
        return neighbour.getBlock() instanceof KindBeamBlock b && b.kind() == Kind.STEEL_TRUSS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            state = state.setValue(side(d), joins(context.getLevel().getBlockState(context.getClickedPos().relative(d))));
        }
        return state;
    }

    @Override
    public Kind kind() {
        return Kind.STEEL_TRUSS;
    }

    @Override
    public boolean isAnchor() {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof KindPostBlock p && p.kind() == Kind.STEEL_TRUSS;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        if (facing.getAxis().isHorizontal()) {
            return state.setValue(side(facing), joins(facingState));
        }
        if (facing == Direction.DOWN && !canSurvive(state, level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
