package dev.travelboy.firmafulcra.block;

import java.util.List;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.IForgeBlockExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.firmafulcra.registry.FFBlockEntities;

/**
 * Wooden centring for a Roman concrete vault. Pour a bucket of Roman concrete in (any bucket TFC allows for
 * it, or a Create pipe or spout through the fluid capability); once full it shows wet concrete
 * ({@link #LEVEL} 8; it rises in eight steps as concrete goes in) and {@link FormworkBlockEntity} turns it into a vault after the kind's cure time.
 */
public class FormworkBlock extends BaseEntityBlock implements IForgeBlockExtension {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 8);

    private final ExtendedProperties extended;

    public FormworkBlock(ExtendedProperties properties) {
        super(properties.properties());
        this.extended = properties;
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    public ExtendedProperties getExtendedProperties() {
        return extended;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FormworkBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, FFBlockEntities.FORMWORK.get(), FormworkBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
