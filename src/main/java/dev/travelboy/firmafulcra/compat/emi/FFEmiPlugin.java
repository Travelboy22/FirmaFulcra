package dev.travelboy.firmafulcra.compat.emi;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.registry.FFItems;

/**
 * Optional EMI integration (EMI finds it by its annotation, only when EMI is installed): one info page per
 * support kind, listing how it is built and its numbers. Crafting, anvil and barrel recipes show through
 * EMI and TFC's own EMI support as usual.
 */
@EmiEntrypoint
public class FFEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        info(registry, Kind.RUBBLE, all(FFItems.RUBBLE_SUPPORTS.values()));
        info(registry, Kind.TIMBER_FRAME, all(FFItems.TIMBER_FRAMES.values(), FFItems.COMPAT_TIMBER_FRAMES.values()));
        info(registry, Kind.MASONRY_ARCH, all(FFItems.ARCH_STONES.values()));
        info(registry, Kind.MASONRY_COLUMN, all(FFItems.COLUMNS.values(), FFItems.CAPITALS.values()));
        info(registry, Kind.WROUGHT_IRON_GIRDER, List.of(EmiStack.of(FFItems.WROUGHT_IRON_GIRDER.get())));
        info(registry, Kind.STEEL_TRUSS, List.of(EmiStack.of(FFItems.STEEL_TRUSS.get()), EmiStack.of(FFItems.STEEL_TRUSS_SHOE.get())));
        for (var r : dev.travelboy.firmafulcra.custom.CustomSupports.registered()) {
            List<EmiIngredient> stacks = new ArrayList<>();
            stacks.add(EmiStack.of(r.item().get()));
            if (r.secondItem() != null) stacks.add(EmiStack.of(r.secondItem().get()));
            var s = r.kind().stats();
            String key = r.secondItem() == null ? "firmafulcra.emi.custom_span" : "firmafulcra.emi.custom_column";
            registry.addRecipe(new EmiInfoRecipe(stacks, List.of(r.kind().displayName(),
                Component.translatable(key, s.postHeight(), s.span())), FirmaFulcra.id("/info/custom/" + r.def().id.getNamespace() + "/" + r.def().id.getPath())));
        }
        info(registry, Kind.ROMAN_CONCRETE, List.of(EmiStack.of(FFItems.FORMWORK.get()), EmiStack.of(FFItems.CONCRETE_MIX.get()),
            EmiStack.of(FFItems.ROMAN_CONCRETE_BUCKET.get()), EmiStack.of(FFItems.ROMAN_CONCRETE_VAULT.get())));
    }

    @SafeVarargs
    private static List<EmiIngredient> all(java.util.Collection<? extends Supplier<? extends Item>>... groups) {
        List<EmiIngredient> list = new ArrayList<>();
        for (var g : groups) for (Supplier<? extends Item> s : g) list.add(EmiStack.of((ItemLike) s.get()));
        return list;
    }

    private static void info(EmiRegistry registry, Kind kind, List<EmiIngredient> stacks) {
        List<Component> text = List.of(
            kind.displayName(),
            Component.translatable("firmafulcra.emi." + kind.id(), kind.stats().postHeight(), kind.stats().span(),
                kind.stats().spanWithShoes(), Math.max(1, kind.stats().cureTicks() / 1000)));
        registry.addRecipe(new EmiInfoRecipe(stacks, text, FirmaFulcra.id("/info/" + kind.id())));
    }
}
