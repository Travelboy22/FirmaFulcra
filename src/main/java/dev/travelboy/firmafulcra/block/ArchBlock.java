package dev.travelboy.firmafulcra.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import dev.travelboy.firmafulcra.FFConfig;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * One stone of a masonry arch. Arches are built whole by {@code ArchItem} between two piers (columns or
 * capitals). {@link #DEPTH} gives the curve: stones next to a pier are full blocks, the crown is a thin slab.
 *
 * <p>An arch must stay closed: a stone that no longer has an arch stone or pier on both sides of its axis
 * falls on the next tick as a falling block of the rock's bricks (or breaks with drops if the server config
 * turns falling off). The neighbours then lose their side too, so the whole arch comes down.
 */
public class ArchBlock extends Block implements KindPart {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final IntegerProperty DEPTH = IntegerProperty.create("depth", 0, 3);

    private static final VoxelShape[] SHAPES = {
        box(0, 10, 0, 16, 16, 16), box(0, 7, 0, 16, 16, 16), box(0, 4, 0, 16, 16, 16), box(0, 0, 0, 16, 16, 16)
    };

    private final Supplier<? extends Block> fallsAs;
    private final Supplier<? extends Item> item;

    public ArchBlock(Supplier<? extends Block> fallsAs, Supplier<? extends Item> item, Properties properties) {
        super(properties);
        this.fallsAs = fallsAs;
        this.item = item;
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(DEPTH, 0));
    }

    @Override
    public Kind kind() {
        return Kind.MASONRY_ARCH;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, DEPTH);
    }

    /** Depth of the stone at index {@code i} (0-based) in an arch of {@code n} stones. */
    public static int depthFor(int i, int n) {
        int fromEnd = Math.min(i, n - 1 - i);
        return Math.max(0, 3 - fromEnd);
    }

    /** Arch stones rest on columns and capitals of any rock. */
    public static boolean isPier(BlockState state) {
        return state.getBlock() instanceof ColumnBlock || state.getBlock() instanceof CapitalBlock;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction d = Direction.fromAxisAndDirection(state.getValue(AXIS), Direction.AxisDirection.POSITIVE);
        return holds(level.getBlockState(pos.relative(d)), state) && holds(level.getBlockState(pos.relative(d.getOpposite())), state);
    }

    private static boolean holds(BlockState neighbour, BlockState self) {
        return isPier(neighbour) || (neighbour.getBlock() instanceof ArchBlock && neighbour.getValue(AXIS) == self.getValue(AXIS));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        if (facing.getAxis() == state.getValue(AXIS) && !canSurvive(state, level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (canSurvive(state, level, pos)) return;
        if (FFConfig.SERVER.archFallsWhenOpen.get()) {
            FallingBlockEntity falling = FallingBlockEntity.fall(level, pos, fallsAs.get().defaultBlockState());
            falling.setHurtsEntities(2.0F, 40);
        } else {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(DEPTH)];
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, net.minecraft.world.level.BlockGetter level, BlockPos pos, Player player) {
        return new ItemStack(item.get());
    }
}
