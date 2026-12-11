package dev.travelboy.firmafulcra.custom;

import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import java.util.function.Consumer;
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
 * Supports defined by a modpack. Collected once, at the first registry event (Forge constructs mods in parallel,
 * so this is the first point where KubeJS has certainly run its startup scripts), from:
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
    public record Registered(CustomSupportDef def, Kind kind, Supplier<? extends Block> main, Supplier<? extends Block> second,
                             Supplier<? extends Item> item, Supplier<? extends Item> secondItem) {}

    /** Filled in when the registry event creates the object. */
    private static final class Ref<T> implements Supplier<T> {
        private final String name;
        private T value;

        Ref(String name) {
            this.name = name;
        }

        T set(T v) {
            value = v;
            return v;
        }

        @Override
        public T get() {
            if (value == null) throw new IllegalStateException("Custom support object " + name + " is not registered yet");
            return value;
        }
    }

    private record Pending(Consumer<RegisterEvent> blocks, Consumer<RegisterEvent> items) {}

    private static final List<CustomSupportDef> DEFS = new ArrayList<>();
    private static final List<Registered> REGISTERED = new ArrayList<>();
    private static final List<Pending> PENDING = new ArrayList<>();
    private static boolean collected;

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

    /** Call from the mod constructor: definitions are read and registered during the registry events. */
    public static void load(IEventBus modBus) {
        modBus.addListener(EventPriority.HIGHEST, CustomSupports::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        collect();
        if (event.getRegistryKey().equals(Registries.BLOCK)) PENDING.forEach(p -> p.blocks().accept(event));
        else if (event.getRegistryKey().equals(Registries.ITEM)) PENDING.forEach(p -> p.items().accept(event));
    }

    private static synchronized void collect() {
        if (collected) return;
        collected = true;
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

    private static ResourceLocation rl(String ns, String path) {
        return new ResourceLocation(ns, path);
    }

    private static void register(CustomSupportDef def) {
        String ns = def.id.getNamespace();
        String path = def.id.getPath();
        KindStats stats = new KindStats(def.postHeight, def.type == CustomSupportDef.Type.SPAN ? def.span : 0, 0, 0);
        Kind kind = Kind.custom(def.id.toString(), stats, def.postMin(), def.postMax(), def.beamBottom(), def.displayNameOrDefault());
        if (def.type == CustomSupportDef.Type.SPAN) {
            Ref<KindPostBlock> post = new Ref<>(def.id + "_post");
            Ref<KindBeamBlock> beam = new Ref<>(def.id + "_beam");
            Ref<SpanSupportItem> item = new Ref<>(def.id.toString());
            PENDING.add(new Pending(e -> {
                e.register(Registries.BLOCK, rl(ns, path + "_post"), () -> post.set(new KindPostBlock(kind, props(def))));
                e.register(Registries.BLOCK, rl(ns, path + "_beam"), () -> beam.set(new KindBeamBlock(kind, item::get, props(def))));
            }, e -> e.register(Registries.ITEM, rl(ns, path), () -> item.set(new SpanSupportItem(post.get(), kind, beam, new Item.Properties())))));
            REGISTERED.add(new Registered(def, kind, post, beam, item, null));
        } else {
            Ref<CapitalBlock> capital = new Ref<>(def.id + "_capital");
            Ref<ColumnBlock> drum = new Ref<>(def.id.toString());
            Ref<ColumnItem> drumItem = new Ref<>(def.id.toString());
            Ref<ColumnItem> capitalItem = new Ref<>(def.id + "_capital");
            PENDING.add(new Pending(e -> {
                e.register(Registries.BLOCK, rl(ns, path + "_capital"), () -> capital.set(new CapitalBlock(kind, props(def).properties())));
                e.register(Registries.BLOCK, rl(ns, path), () -> drum.set(new ColumnBlock(kind, props(def).properties())));
            }, e -> {
                e.register(Registries.ITEM, rl(ns, path), () -> drumItem.set(new ColumnItem(drum.get(), capital.get(), new Item.Properties())));
                e.register(Registries.ITEM, rl(ns, path + "_capital"), () -> capitalItem.set(new ColumnItem(capital.get(), capital.get(), new Item.Properties())));
            }));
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
