package dev.travelboy.firmafulcra.registry;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dev.travelboy.firmafulcra.FirmaFulcra;

/** The mod's creative tab, ordered by age: rubble, timber, masonry, iron, steel, concrete. */
public final class FFCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FirmaFulcra.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.firmafulcra"))
        .icon(() -> FFItems.STEEL_TRUSS.get().getDefaultInstance())
        .displayItems((params, out) -> {
            for (Rock r : Rock.VALUES) out.accept(FFItems.RUBBLE_SUPPORTS.get(r).get());
            for (Wood w : Wood.VALUES) out.accept(FFItems.TIMBER_FRAMES.get(w).get());
            FFItems.COMPAT_TIMBER_FRAMES.values().forEach(i -> out.accept(i.get()));
            for (Rock r : Rock.VALUES) {
                out.accept(FFItems.COLUMNS.get(r).get());
                out.accept(FFItems.CAPITALS.get(r).get());
                out.accept(FFItems.ARCH_STONES.get(r).get());
            }
            out.accept(FFItems.WROUGHT_IRON_GIRDER.get());
            out.accept(FFItems.STEEL_TRUSS.get());
            out.accept(FFItems.STEEL_TRUSS_SHOE.get());
            out.accept(FFItems.FORMWORK.get());
            out.accept(FFItems.CONCRETE_MIX.get());
            out.accept(FFItems.ROMAN_CONCRETE_BUCKET.get());
            out.accept(FFItems.ROMAN_CONCRETE_VAULT.get());
            for (var r : dev.travelboy.firmafulcra.custom.CustomSupports.registered()) {
                out.accept(r.item().get());
                if (r.secondItem() != null) out.accept(r.secondItem().get());
            }
        })
        .build());

    private FFCreativeTab() {}
}
