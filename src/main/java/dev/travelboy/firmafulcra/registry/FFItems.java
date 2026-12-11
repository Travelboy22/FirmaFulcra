package dev.travelboy.firmafulcra.registry;

import java.util.EnumMap;
import java.util.Map;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.item.ArchItem;
import dev.travelboy.firmafulcra.item.ColumnItem;
import dev.travelboy.firmafulcra.item.SpanSupportItem;
import dev.travelboy.firmafulcra.item.TooltipBlockItem;
import dev.travelboy.firmafulcra.kind.Kind;

/**
 * Items. Spanning kinds use one item for post and span (like TFC's support item): {@code wood/timber_frame/<wood>},
 * {@code wrought_iron_girder}, {@code steel_truss}. Arches use {@code rock/arch_stones/<rock>}.
 */
public final class FFItems {
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, FirmaFulcra.MOD_ID);

    public static final Map<Wood, RegistryObject<SpanSupportItem>> TIMBER_FRAMES = new EnumMap<>(Wood.class);
    public static final Map<String, RegistryObject<SpanSupportItem>> COMPAT_TIMBER_FRAMES = new java.util.LinkedHashMap<>();
    public static final Map<Rock, RegistryObject<SpanSupportItem>> RUBBLE_SUPPORTS = new EnumMap<>(Rock.class);
    public static final Map<Rock, RegistryObject<ColumnItem>> COLUMNS = new EnumMap<>(Rock.class);
    public static final Map<Rock, RegistryObject<ColumnItem>> CAPITALS = new EnumMap<>(Rock.class);
    public static final Map<Rock, RegistryObject<ArchItem>> ARCH_STONES = new EnumMap<>(Rock.class);

    static {
        for (Wood wood : Wood.VALUES) {
            String w = wood.getSerializedName();
            TIMBER_FRAMES.put(wood, ITEMS.register("wood/timber_frame/" + w, () -> new SpanSupportItem(
                FFBlocks.FRAME_POSTS.get(wood).get(), Kind.TIMBER_FRAME, FFBlocks.FRAME_BEAMS.get(wood), new Item.Properties())));
        }
        for (CompatWoods.Entry e : CompatWoods.loaded()) {
            String w = e.wood();
            COMPAT_TIMBER_FRAMES.put(w, ITEMS.register("wood/timber_frame/" + w, () -> new SpanSupportItem(
                FFBlocks.COMPAT_FRAME_POSTS.get(w).get(), Kind.TIMBER_FRAME, FFBlocks.COMPAT_FRAME_BEAMS.get(w), new Item.Properties())));
        }
        for (Rock rock : Rock.VALUES) {
            String r = rock.getSerializedName();
            RUBBLE_SUPPORTS.put(rock, ITEMS.register("rock/rubble_support/" + r, () -> new SpanSupportItem(
                FFBlocks.RUBBLE_POSTS.get(rock).get(), Kind.RUBBLE, FFBlocks.RUBBLE_BEAMS.get(rock), new Item.Properties())));
            COLUMNS.put(rock, ITEMS.register("rock/column/" + r, () -> new ColumnItem(
                FFBlocks.COLUMNS.get(rock).get(), FFBlocks.CAPITALS.get(rock).get(), new Item.Properties())));
            CAPITALS.put(rock, ITEMS.register("rock/capital/" + r, () -> new ColumnItem(
                FFBlocks.CAPITALS.get(rock).get(), FFBlocks.CAPITALS.get(rock).get(), new Item.Properties())));
            ARCH_STONES.put(rock, ITEMS.register("rock/arch_stones/" + r, () -> new ArchItem(
                FFBlocks.ARCHES.get(rock), new Item.Properties())));
        }
    }

    public static final RegistryObject<SpanSupportItem> WROUGHT_IRON_GIRDER = ITEMS.register("wrought_iron_girder",
        () -> new SpanSupportItem(FFBlocks.WROUGHT_IRON_POST.get(), Kind.WROUGHT_IRON_GIRDER, FFBlocks.WROUGHT_IRON_GIRDER, new Item.Properties()));
    public static final RegistryObject<SpanSupportItem> STEEL_TRUSS = ITEMS.register("steel_truss",
        () -> new SpanSupportItem(FFBlocks.STEEL_POST.get(), Kind.STEEL_TRUSS, FFBlocks.STEEL_TRUSS, new Item.Properties()));
    public static final RegistryObject<TooltipBlockItem> STEEL_TRUSS_SHOE = ITEMS.register("steel_truss_shoe",
        () -> new TooltipBlockItem(FFBlocks.STEEL_TRUSS_SHOE.get(), "firmafulcra.tooltip.truss_shoe", new Item.Properties()));
    public static final RegistryObject<TooltipBlockItem> FORMWORK = ITEMS.register("formwork",
        () -> new TooltipBlockItem(FFBlocks.FORMWORK.get(), "firmafulcra.tooltip.formwork", new Item.Properties()));
    public static final RegistryObject<TooltipBlockItem> ROMAN_CONCRETE_VAULT = ITEMS.register("roman_concrete_vault",
        () -> new TooltipBlockItem(FFBlocks.ROMAN_CONCRETE_VAULT.get(), "firmafulcra.tooltip.vault", new Item.Properties()));
    public static final RegistryObject<Item> CONCRETE_MIX = ITEMS.register("concrete_mix", () -> new Item(new Item.Properties()));
    public static final RegistryObject<BucketItem> ROMAN_CONCRETE_BUCKET = ITEMS.register("roman_concrete_bucket",
        () -> new BucketItem(FFFluids.ROMAN_CONCRETE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private FFItems() {}
}
