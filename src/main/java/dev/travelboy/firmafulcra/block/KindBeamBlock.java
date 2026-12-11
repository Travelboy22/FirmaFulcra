package dev.travelboy.firmafulcra.block;

import java.util.function.Supplier;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.HorizontalSupportBlock;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * A horizontal span piece (timber frame beam, wrought iron girder, steel truss). Extends TFC's
 * {@link HorizontalSupportBlock}; the area it supports comes from TFC's support data, listed in
 * {@code data/firmafulcra/tfc/support/}.
 *
 * <p>Spans are built by {@code SpanSupportItem}, never by placing one block. A piece stays while both
 * neighbours on one horizontal axis are parts of its own kind; otherwise it breaks with drops on the next
 * tick, so removing a post brings down the whole span it carried, piece by piece.
 */
public class KindBeamBlock extends HorizontalSupportBlock implements KindPart {
    private final Kind kind;
    private final Supplier<? extends Item> item;

    public KindBeamBlock(Kind kind, Supplier<? extends Item> item, ExtendedProperties properties) {
        super(properties);
        this.kind = kind;
        this.item = item;
    }

    @Override
    public Kind kind() {
        return kind;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        // TFC fills its 5-block gap here. Our spans are filled by SpanSupportItem with the kind's own span.
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        FluidHelpers.tickFluid(level, pos, state);
        if (facing.getAxis().isHorizontal()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(facing), KindPart.isPartOf(facingState, kind));
            if (!canSurvive(state, level, pos)) {
                level.scheduleTick(pos, this, 1);
            }
        }
        return state;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return held(level, pos, Direction.EAST) || held(level, pos, Direction.NORTH);
    }

    private boolean held(LevelReader level, BlockPos pos, Direction d) {
        return KindPart.isPartOf(level.getBlockState(pos.relative(d)), kind)
            && KindPart.isPartOf(level.getBlockState(pos.relative(d.getOpposite())), kind);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, net.minecraft.world.level.BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(item.get());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SupportShapes.get(state, kind, false);
    }
}
