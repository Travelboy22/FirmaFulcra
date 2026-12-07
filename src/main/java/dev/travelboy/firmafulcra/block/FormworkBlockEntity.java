package dev.travelboy.firmafulcra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import dev.travelboy.firmafulcra.FFConfig;
import dev.travelboy.firmafulcra.api.VaultCuredEvent;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.registry.FFBlocks;
import dev.travelboy.firmafulcra.registry.FFFluids;

/**
 * Holds the concrete poured into a formwork block. It takes 1000 mB of Roman concrete and never gives it back
 * (it sets). The moment it is full the pour time is stored; after the Roman concrete kind's {@code cure_ticks}
 * of game time the block becomes a {@link ConcreteVaultBlock} and, by default, the formwork drops back out.
 * Curing only advances while the chunk is loaded, but it counts game time, so it catches up when you return.
 */
public class FormworkBlockEntity extends BlockEntity {
    public static final int CAPACITY = 1000;

    private final FluidTank tank = new FluidTank(CAPACITY, fluid -> fluid.is(FFFluids.ROMAN_CONCRETE_TAG)) {
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        protected void onContentsChanged() {
            onFilled();
        }
    };
    private long pouredAt = -1;

    public FormworkBlockEntity(BlockPos pos, BlockState state) {
        super(dev.travelboy.firmafulcra.registry.FFBlockEntities.FORMWORK.get(), pos, state);
    }

    public FluidTank tank() {
        return tank;
    }

    /** Game ticks left until the vault cures, or -1 while the formwork is not yet full. */
    public long ticksLeft() {
        if (pouredAt < 0 || level == null) return -1;
        return Math.max(0, pouredAt + Kind.ROMAN_CONCRETE.stats().cureTicks() - level.getGameTime());
    }

    /** Fill level shown by the model: 0 when empty, otherwise the eighth the concrete has reached (1 to 8). */
    public static int levelFor(int amount) {
        return amount <= 0 ? 0 : Math.min(8, (amount * 8 + CAPACITY - 1) / CAPACITY);
    }

    private void onFilled() {
        setChanged();
        if (level == null || level.isClientSide) return;
        int shown = levelFor(tank.getFluidAmount());
        if (getBlockState().getValue(FormworkBlock.LEVEL) != shown) {
            level.setBlock(worldPosition, getBlockState().setValue(FormworkBlock.LEVEL, shown), Block.UPDATE_ALL);
        }
        if (tank.getFluidAmount() >= CAPACITY && pouredAt < 0) {
            pouredAt = level.getGameTime();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FormworkBlockEntity be) {
        if (level.getGameTime() % 20 != 0) return;
        // a full mould whose pour time was never recorded (placed full by a command or a structure) starts now
        if (be.pouredAt < 0 && be.tank.getFluidAmount() >= CAPACITY) {
            be.pouredAt = level.getGameTime();
            be.setChanged();
        }
        if (be.pouredAt < 0) return;
        if (level.getGameTime() - be.pouredAt < Kind.ROMAN_CONCRETE.stats().cureTicks()) return;

        VaultCuredEvent event = NeoForge.EVENT_BUS.post(new VaultCuredEvent(level, pos, FFConfig.SERVER.returnFormwork.get()));
        level.setBlock(pos, FFBlocks.ROMAN_CONCRETE_VAULT.get().defaultBlockState(), Block.UPDATE_ALL);
        if (event.returnsFormwork()) {
            Block.popResource(level, pos.below(), new ItemStack(FFBlocks.FORMWORK.get()));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putLong("pouredAt", pouredAt);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("tank"));
        pouredAt = tag.contains("pouredAt") ? tag.getLong("pouredAt") : -1;
    }
}
