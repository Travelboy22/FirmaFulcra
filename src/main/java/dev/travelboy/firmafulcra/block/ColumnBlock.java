package dev.travelboy.firmafulcra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * A masonry column drum. Drums stack up to the masonry column's post height (checked by {@code ColumnItem});
 * a capital on top makes the column a support. Columns are also the piers of a masonry arch. A drum without a
 * drum or solid ground below breaks on the next tick.
 */
public class ColumnBlock extends Block implements KindPart {

    private final Kind kind;
    private final VoxelShape shape;

    public ColumnBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.shape = box(kind.postMin, 0, kind.postMin, kind.postMax, 16, kind.postMax);
        registerDefaultState(ArchJoints.defaults(stateDefinition.any()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        ArchJoints.addTo(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return ArchJoints.update(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    public Kind kind() {
        return kind;
    }

    @Override
    public boolean isAnchor() {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState b = level.getBlockState(below);
        return b.getBlock() instanceof ColumnBlock || b.isFaceSturdy(level, below, Direction.UP, SupportType.CENTER);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        if (facing.getAxis().isHorizontal()) {
            return state.setValue(ArchJoints.property(facing), ArchJoints.joins(facingState, facing));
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
        return shape;
    }

    /** Counts the drums in the stack that ends at {@code top} (inclusive), walking down. */
    public static int stackHeight(BlockGetter level, BlockPos top) {
        int n = 0;
        BlockPos.MutableBlockPos p = top.mutable();
        while (level.getBlockState(p).getBlock() instanceof ColumnBlock && n < 256) {
            n++;
            p.move(Direction.DOWN);
        }
        return n;
    }
}
