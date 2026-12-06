package dev.travelboy.firmafulcra.block;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.VerticalSupportBlock;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * A post of one support kind (timber frame, wrought iron, steel). Extends TFC's {@link VerticalSupportBlock}
 * so it keeps TFC's shape, waterlogging and fire behaviour, but joins only parts of its own kind.
 *
 * <p>Differences from TFC: stacking several posts at once is done by {@code SpanSupportItem} (with the kind's
 * post height), and a post that loses its footing breaks with drops on the next tick, which then cascades to
 * the posts above it and the beams it carried.
 */
public class KindPostBlock extends VerticalSupportBlock implements KindPart {
    private final Kind kind;

    public KindPostBlock(Kind kind, ExtendedProperties properties) {
        super(properties);
        this.kind = kind;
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
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState other = context.getLevel().getBlockState(context.getClickedPos().relative(d));
            state = state.setValue(PROPERTY_BY_DIRECTION.get(d), connects(other));
        }
        return state.setValue(getFluidProperty(), getFluidProperty().keyForOrEmpty(context.getLevel().getFluidState(context.getClickedPos()).getType()));
    }

    /** Posts show a joint towards beams of their own kind. */
    protected boolean connects(BlockState other) {
        return other.getBlock() instanceof KindBeamBlock b && b.kind() == kind;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        // TFC stacks extra posts here; SpanSupportItem does that instead, using the kind's post height.
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        FluidHelpers.tickFluid(level, pos, state);
        if (facing.getAxis().isHorizontal()) {
            return state.setValue(PROPERTY_BY_DIRECTION.get(facing), connects(facingState));
        }
        if (facing == Direction.DOWN && !canSurvive(state, level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return KindPart.isAnchorOf(belowState, kind) || belowState.isFaceSturdy(level, below, Direction.UP, SupportType.CENTER);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SupportShapes.get(state, kind, true);
    }
}
