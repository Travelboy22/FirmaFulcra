package dev.travelboy.firmafulcra.kind;

import java.util.EnumMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import dev.travelboy.firmafulcra.FirmaFulcra;

/**
 * Loads {@link KindStats} from {@code data/<any namespace>/firmafulcra/support_kind/<kind>.json}. The file's
 * path (not its namespace) names the kind, so a datapack overrides a kind with a file of the same path in any
 * namespace that loads later. Kinds without a file keep their built-in defaults.
 *
 * <p>The server's copy is sent to clients on login and after {@code /reload} ({@code KindStatsPayload}),
 * so tooltips, Jade and EMI show the server's numbers.
 */
public class KindStatsManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<Kind, KindStats> current = defaults();

    public KindStatsManager() {
        super(GSON, "firmafulcra/support_kind");
    }

    public static KindStats get(Kind kind) {
        return current.getOrDefault(kind, kind.defaults);
    }

    public static Map<Kind, KindStats> all() {
        return current;
    }

    /** Client side: replace the numbers with the server's. */
    public static void set(Map<Kind, KindStats> values) {
        Map<Kind, KindStats> map = defaults();
        map.putAll(values);
        current = map;
    }

    private static Map<Kind, KindStats> defaults() {
        Map<Kind, KindStats> map = new EnumMap<>(Kind.class);
        for (Kind k : Kind.values()) map.put(k, k.defaults);
        return map;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<Kind, KindStats> map = defaults();
        files.forEach((id, json) -> {
            Kind kind = Kind.byId(id.getPath());
            if (kind == null) {
                FirmaFulcra.LOGGER.warn("Unknown support kind file {} (known kinds: rubble, timber_frame, masonry_arch, "
                    + "masonry_column, wrought_iron_girder, steel_truss, roman_concrete)", id);
                return;
            }
            KindStats.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> FirmaFulcra.LOGGER.error("Bad support kind file {}: {}", id, err))
                .ifPresent(stats -> map.put(kind, stats));
        });
        current = map;
        FirmaFulcra.LOGGER.info("Loaded support kinds: {}", map);
    }
}
