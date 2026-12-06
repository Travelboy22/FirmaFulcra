package dev.travelboy.firmafulcra.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.block.FormworkBlockEntity;

/** The one block entity: formwork holding concrete while it cures. */
public final class FFBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FirmaFulcra.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FormworkBlockEntity>> FORMWORK = TYPES.register("formwork",
        () -> BlockEntityType.Builder.of(FormworkBlockEntity::new, FFBlocks.FORMWORK.get()).build(null));

    private FFBlockEntities() {}
}
