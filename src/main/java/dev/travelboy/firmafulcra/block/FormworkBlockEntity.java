package dev.travelboy.firmafulcra.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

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

    private final FluidTank tank = new FluidTank(CAPACITY, fluid -> fluid.getFluid().is(FFFluids.ROMAN_CONCRETE_TAG)) {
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

    // Forge capability: buckets, TFC barrels' outputs, Create pipes and spouts fill the formwork through it
    private LazyOptional<FluidTank> tankCap = LazyOptional.of(() -> tank);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == ForgeCapabilities.FLUID_HANDLER ? tankCap.cast() : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        tankCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        tankCap = LazyOptional.of(() -> tank);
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

        VaultCuredEvent event = new VaultCuredEvent(level, pos, FFConfig.SERVER.returnFormwork.get());
        MinecraftForge.EVENT_BUS.post(event);
        level.setBlock(pos, FFBlocks.ROMAN_CONCRETE_VAULT.get().defaultBlockState(), Block.UPDATE_ALL);
        if (event.returnsFormwork()) {
            Block.popResource(level, pos.below(), new ItemStack(FFBlocks.FORMWORK.get()));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tank", tank.writeToNBT(new CompoundTag()));
        tag.putLong("pouredAt", pouredAt);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("tank"));
        pouredAt = tag.contains("pouredAt") ? tag.getLong("pouredAt") : -1;
    }
}
