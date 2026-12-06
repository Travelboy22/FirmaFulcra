package dev.travelboy.firmafulcra.block;

import com.mojang.serialization.MapCodec;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.IForgeBlockExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.firmafulcra.kind.Kind;

/**
 * A diagonal knee brace nailed to the side of a timber frame post. It needs no post or footing of its own,
 * only the frame post behind it, and it is itself a support in TFC's data (a smaller area than the beam).
 * {@code FACING} points away from the post.
 */
public class FrameBraceBlock extends HorizontalDirectionalBlock implements IForgeBlockExtension {
    public static final MapCodec<FrameBraceBlock> CODEC = simpleCodec(p -> {
        throw new UnsupportedOperationException("FrameBraceBlock is not data-driven");
    });
    private static final VoxelShape NS = box(5, 0, 0, 11, 16, 16);
    private static final VoxelShape EW = box(0, 0, 5, 16, 16, 11);

    private final ExtendedProperties extended;

    public FrameBraceBlock(ExtendedProperties properties) {
        super(properties.properties());
        this.extended = properties;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public ExtendedProperties getExtendedProperties() {
        return extended;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (!face.getAxis().isHorizontal()) return null;
        BlockState state = defaultBlockState().setValue(FACING, face);
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState behind = level.getBlockState(pos.relative(state.getValue(FACING).getOpposite()));
        return behind.getBlock() instanceof KindPostBlock p && p.kind() == Kind.TIMBER_FRAME;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        if (facing == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)) {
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
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW;
    }
}
