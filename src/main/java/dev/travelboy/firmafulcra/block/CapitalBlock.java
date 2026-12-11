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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * The head of a masonry column. It must sit on a column drum, and it is the block listed in TFC's support
 * data (tall reach upwards, little sideways), which suits stopes and tall chambers.
 */
public class CapitalBlock extends Block implements KindPart {

    private final Kind kind;
    private final VoxelShape shape;

    public CapitalBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.shape = Shapes.or(box(kind.postMin, 0, kind.postMin, kind.postMax, 8, kind.postMax), box(0, 8, 0, 16, 16, 16));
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
        return level.getBlockState(pos.below()).getBlock() instanceof ColumnBlock;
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
}
