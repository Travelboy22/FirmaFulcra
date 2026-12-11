package dev.travelboy.firmafulcra.custom;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.block.CapitalBlock;
import dev.travelboy.firmafulcra.block.ColumnBlock;
import dev.travelboy.firmafulcra.block.KindBeamBlock;
import dev.travelboy.firmafulcra.block.KindPostBlock;
import dev.travelboy.firmafulcra.item.ColumnItem;
import dev.travelboy.firmafulcra.item.SpanSupportItem;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * Supports defined by a modpack. Collected once, in the mod's constructor (after KubeJS has loaded its startup
 * scripts), from:
 * <ol>
 *   <li>JSON files in {@code config/firmafulcra/supports/*.json} (see {@code _example.json.txt} there), and</li>
 *   <li>the KubeJS startup event {@code FirmaFulcraEvents.registerSupports} (only when KubeJS is installed).</li>
 * </ol>
 * Each definition becomes a support {@link Kind} plus its blocks and item, registered under the definition's own
 * namespace. Their models, names, loot, mining tags and TFC support data come from {@link CustomSupportPack}, a
 * resource and data pack built in memory from the same definitions, so a pack maker only supplies textures (or
 * uses existing ones) and recipes.
 *
 * <p>Definitions must be the same on server and client: both read the same config folder and scripts.
 */
public final class CustomSupports {
    public static final String EXAMPLE = """
        {
          "id": "mypack:bamboo_support",
          "type": "span",
          "name": "Bamboo Support",
          "post_texture": "minecraft:block/bamboo_block",
          "beam_texture": "minecraft:block/bamboo_planks",
          "post_height": 4,
          "span": 6,
          "reach": { "up": 2, "down": 2, "horizontal": 4 },
          "post_width": 6,
          "beam_depth": 6,
          "hardness": 1.5,
          "sound": "bamboo",
          "tool": "axe",
          "requires_tool": false,
          "flammable": true
        }
        """;

    /** A registered custom support: its kind, blocks and items. */
    public record Registered(CustomSupportDef def, Kind kind, RegistryObject<?> main, RegistryObject<?> second,
                             RegistryObject<? extends Item> item, RegistryObject<? extends Item> secondItem) {}

    private static final List<CustomSupportDef> DEFS = new ArrayList<>();
    private static final List<Registered> REGISTERED = new ArrayList<>();
    private static final Map<String, DeferredRegister<net.minecraft.world.level.block.Block>> BLOCKS = new HashMap<>();
    private static final Map<String, DeferredRegister<net.minecraft.world.item.Item>> ITEMS = new HashMap<>();

    private CustomSupports() {}

    public static List<Registered> registered() {
        return REGISTERED;
    }

    /** Called by the KubeJS event and the JSON loader. A second definition of the same id is an error. */
    public static void add(CustomSupportDef def) {
        def.validate();
        for (CustomSupportDef d : DEFS) {
            if (d.id.equals(def.id)) throw new IllegalArgumentException("Custom support " + def.id + " is defined twice ("
                + d.source + " and " + def.source + ")");
        }
        DEFS.add(def);
    }

    /** Reads every definition and registers blocks, items and kinds. Call from the mod constructor. */
    public static void load(IEventBus modBus) {
        loadJsonFiles();
        if (ModList.get().isLoaded("kubejs")) {
            try {
                dev.travelboy.firmafulcra.compat.kubejs.FFKubeJS.postRegisterSupports();
            } catch (Throwable t) {
                FirmaFulcra.LOGGER.error("KubeJS registerSupports event failed", t);
            }
        }
        for (CustomSupportDef def : DEFS) {
            register(def);
        }
        BLOCKS.values().forEach(r -> r.register(modBus));
        ITEMS.values().forEach(r -> r.register(modBus));
        if (!DEFS.isEmpty()) FirmaFulcra.LOGGER.info("Registered {} custom supports: {}", DEFS.size(), DEFS.stream().map(d -> d.id).toList());
    }

    private static void loadJsonFiles() {
        Path dir = FMLPaths.CONFIGDIR.get().resolve("firmafulcra").resolve("supports");
        try {
            Files.createDirectories(dir);
            Path example = dir.resolve("_example.json.txt");
            if (!Files.exists(example)) {
                Files.writeString(example, "Copy this into a file ending in .json to add a support. See the Firma Fulcra README for every option.\n\n" + EXAMPLE);
            }
            try (Stream<Path> files = Files.list(dir)) {
                for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                    try (Reader r = Files.newBufferedReader(file)) {
                        JsonElement root = JsonParser.parseReader(r);
                        List<JsonObject> objects = new ArrayList<>();
                        if (root.isJsonArray()) root.getAsJsonArray().forEach(e -> objects.add(e.getAsJsonObject()));
                        else objects.add(root.getAsJsonObject());
                        for (JsonObject o : objects) add(fromJson(o, file.getFileName().toString()));
                    } catch (RuntimeException | IOException e) {
                        throw new IllegalStateException("Firma Fulcra: bad custom support file " + file + ": " + e.getMessage(), e);
                    }
                }
            }
        } catch (IOException e) {
            FirmaFulcra.LOGGER.error("Could not read {}", dir, e);
        }
    }

    static CustomSupportDef fromJson(JsonObject o, String source) {
        CustomSupportDef d = new CustomSupportDef(new ResourceLocation(o.get("id").getAsString()));
        d.source = source;
        if (o.has("type")) d.type(o.get("type").getAsString());
        if (o.has("name")) d.displayName(o.get("name").getAsString());
        if (o.has("texture")) d.texture(o.get("texture").getAsString());
        if (o.has("post_texture")) d.postTexture(o.get("post_texture").getAsString());
        if (o.has("beam_texture")) d.beamTexture(o.get("beam_texture").getAsString());
        if (o.has("capital_texture")) d.capitalTexture(o.get("capital_texture").getAsString());
        if (o.has("capital_top_texture")) d.capitalTopTexture(o.get("capital_top_texture").getAsString());
        if (o.has("post_height")) d.postHeight(o.get("post_height").getAsInt());
        if (o.has("span")) d.span(o.get("span").getAsInt());
        if (o.has("reach")) {
            JsonObject r = o.getAsJsonObject("reach");
            d.reach(r.has("up") ? r.get("up").getAsInt() : d.reachUp, r.has("down") ? r.get("down").getAsInt() : d.reachDown,
                r.has("horizontal") ? r.get("horizontal").getAsInt() : d.reachHorizontal);
        }
        if (o.has("post_width")) d.postWidth(o.get("post_width").getAsInt());
        if (o.has("beam_depth")) d.beamDepth(o.get("beam_depth").getAsInt());
        if (o.has("hardness")) d.hardness(o.get("hardness").getAsFloat());
        if (o.has("resistance")) d.resistance(o.get("resistance").getAsFloat());
        if (o.has("sound")) d.sound(o.get("sound").getAsString());
        if (o.has("tool")) d.tool(o.get("tool").getAsString());
        if (o.has("requires_tool")) d.requiresTool(o.get("requires_tool").getAsBoolean());
        if (o.has("flammable")) d.flammable(o.get("flammable").getAsBoolean());
        return d;
    }

    private static DeferredRegister<net.minecraft.world.level.block.Block> blocks(String ns) {
        return BLOCKS.computeIfAbsent(ns, n -> DeferredRegister.create(ForgeRegistries.BLOCKS, n));
    }

    private static DeferredRegister<net.minecraft.world.item.Item> items(String ns) {
        return ITEMS.computeIfAbsent(ns, n -> DeferredRegister.create(ForgeRegistries.ITEMS, n));
    }

    private static void register(CustomSupportDef def) {
        String ns = def.id.getNamespace();
        String path = def.id.getPath();
        KindStats stats = new KindStats(def.postHeight, def.type == CustomSupportDef.Type.SPAN ? def.span : 0, 0, 0);
        Kind kind = Kind.custom(def.id.toString(), stats, def.postMin(), def.postMax(), def.beamBottom(), def.displayNameOrDefault());
        if (def.type == CustomSupportDef.Type.SPAN) {
            @SuppressWarnings("unchecked")
            RegistryObject<? extends Item>[] item = new RegistryObject[1];
            @SuppressWarnings("unchecked")
            RegistryObject<KindBeamBlock>[] beam = new RegistryObject[1];
            RegistryObject<KindPostBlock> post = blocks(ns).register(path + "_post", () -> new KindPostBlock(kind, props(def)));
            beam[0] = blocks(ns).register(path + "_beam", () -> new KindBeamBlock(kind, () -> (Item) item[0].get(), props(def)));
            item[0] = items(ns).register(path, () -> new SpanSupportItem(post.get(), kind, beam[0], new Item.Properties()));
            REGISTERED.add(new Registered(def, kind, post, beam[0], item[0], null));
        } else {
            RegistryObject<CapitalBlock> capital = blocks(ns).register(path + "_capital", () -> new CapitalBlock(kind, props(def).properties()));
            RegistryObject<ColumnBlock> drum = blocks(ns).register(path, () -> new ColumnBlock(kind, props(def).properties()));
            RegistryObject<ColumnItem> drumItem = items(ns).register(path, () -> new ColumnItem(drum.get(), capital.get(), new Item.Properties()));
            RegistryObject<ColumnItem> capitalItem = items(ns).register(path + "_capital", () -> new ColumnItem(capital.get(), capital.get(), new Item.Properties()));
            REGISTERED.add(new Registered(def, kind, drum, capital, drumItem, capitalItem));
        }
    }

    private static ExtendedProperties props(CustomSupportDef def) {
        ExtendedProperties p = ExtendedProperties.of(def.flammable ? MapColor.WOOD : MapColor.STONE)
            .strength(def.hardness, def.resistanceOrDefault()).sound(sound(def.sound)).noOcclusion();
        if (def.requiresTool) p = p.requiresCorrectToolForDrops();
        if (def.flammable) p = p.flammableLikeLogs();
        return p;
    }

    private static SoundType sound(String name) {
        return switch (name == null ? "" : name.toLowerCase(java.util.Locale.ROOT)) {
            case "stone" -> SoundType.STONE;
            case "metal" -> SoundType.METAL;
            case "deepslate" -> SoundType.DEEPSLATE;
            case "bamboo" -> SoundType.BAMBOO_WOOD;
            case "nether_wood" -> SoundType.NETHER_WOOD;
            case "copper" -> SoundType.COPPER;
            case "mud_bricks" -> SoundType.MUD_BRICKS;
            case "chain" -> SoundType.CHAIN;
            case "gravel" -> SoundType.GRAVEL;
            case "wool" -> SoundType.WOOL;
            default -> SoundType.WOOD;
        };
    }
}
