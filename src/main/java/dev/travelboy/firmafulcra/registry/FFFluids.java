package dev.travelboy.firmafulcra.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;


import dev.travelboy.firmafulcra.FirmaFulcra;

/**
 * Roman concrete as a real fluid, so it goes in TFC barrels and wooden buckets (fluid tags), vanilla buckets,
 * and Create pipes and spouts. It is thick and slow; it only sets into a vault inside formwork.
 */
public final class FFFluids {
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, FirmaFulcra.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, FirmaFulcra.MOD_ID);

    /** Fluids that formwork accepts: {@code #firmafulcra:roman_concrete}. */
    public static final TagKey<Fluid> ROMAN_CONCRETE_TAG = TagKey.create(Registries.FLUID, FirmaFulcra.id("roman_concrete"));

    public static final RegistryObject<FluidType> ROMAN_CONCRETE_TYPE = TYPES.register("roman_concrete",
        () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid.firmafulcra.roman_concrete")
            .density(2400).viscosity(6000).canSwim(false).canDrown(true).motionScale(0.002)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
            @Override
            public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                consumer.accept(new net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions() {
                    @Override
                    public net.minecraft.resources.ResourceLocation getStillTexture() {
                        return FirmaFulcra.id("block/roman_concrete_still");
                    }

                    @Override
                    public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                        return FirmaFulcra.id("block/roman_concrete_flow");
                    }
                });
            }
        });

    public static final RegistryObject<ForgeFlowingFluid.Source> ROMAN_CONCRETE = FLUIDS.register("roman_concrete",
        () -> new ForgeFlowingFluid.Source(properties()));
    public static final RegistryObject<ForgeFlowingFluid.Flowing> ROMAN_CONCRETE_FLOWING = FLUIDS.register("flowing_roman_concrete",
        () -> new ForgeFlowingFluid.Flowing(properties()));

    public static final RegistryObject<LiquidBlock> ROMAN_CONCRETE_BLOCK = FFBlocks.BLOCKS.register("fluid/roman_concrete",
        () -> new LiquidBlock(ROMAN_CONCRETE, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE)
            .replaceable().noCollission().strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid()));

    private static ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(ROMAN_CONCRETE_TYPE, ROMAN_CONCRETE, ROMAN_CONCRETE_FLOWING)
            .bucket(FFItems.ROMAN_CONCRETE_BUCKET).block(ROMAN_CONCRETE_BLOCK)
            .slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);
    }

    private FFFluids() {}
}
