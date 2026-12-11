package dev.travelboy.firmafulcra.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.block.FormworkBlockEntity;

/** The one block entity: formwork holding concrete while it cures. */
public final class FFBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FirmaFulcra.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<FormworkBlockEntity>> FORMWORK = TYPES.register("formwork",
        () -> BlockEntityType.Builder.of(FormworkBlockEntity::new, FFBlocks.FORMWORK.get()).build(null));

    private FFBlockEntities() {}
}
