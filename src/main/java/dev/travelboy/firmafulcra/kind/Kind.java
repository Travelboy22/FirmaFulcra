package dev.travelboy.firmafulcra.kind;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.network.chat.Component;

/**
 * A support kind: a family of supports that build the same way and share their numbers. The mod's own kinds are
 * the constants below; modpacks add more through {@code CustomSupports} (a KubeJS startup script or JSON files in
 * {@code config/firmafulcra/supports/}), each registered here before any block exists.
 *
 * <p>The building numbers (post height, span, cure time) live in {@link KindStats}, loaded from data. How far a
 * kind supports rock is never stored here: that is TFC's own {@code tfc/support} data, so TFC's collapse code, the
 * TFC Support Indicator and every other TFC addon read the same reach.
 *
 * <p>Kinds are compared by identity ({@code ==}); there is exactly one instance per id.
 */
public final class Kind {
    private static final Map<String, Kind> BY_ID = new LinkedHashMap<>();

    public static final Kind RUBBLE = builtin("rubble", new KindStats(3, 5, 0, 0), 4, 12, 8);
    public static final Kind TIMBER_FRAME = builtin("timber_frame", new KindStats(4, 5, 0, 0), 4, 12, 8);
    public static final Kind MASONRY_ARCH = builtin("masonry_arch", new KindStats(5, 7, 0, 0), 4, 12, 8);
    public static final Kind MASONRY_COLUMN = builtin("masonry_column", new KindStats(8, 0, 0, 0), 2, 14, 0);
    public static final Kind WROUGHT_IRON_GIRDER = builtin("wrought_iron_girder", new KindStats(4, 9, 0, 0), 5, 11, 8);
    public static final Kind STEEL_TRUSS = builtin("steel_truss", new KindStats(6, 9, 13, 0), 3, 13, 4);
    public static final Kind ROMAN_CONCRETE = builtin("roman_concrete", new KindStats(0, 0, 0, 24000), 0, 16, 0);

    private final String id;
    /** Values used when no data file defines the kind (and the defaults shipped in the mod's own data). */
    public final KindStats defaults;
    /** Post (or column) outline: from {@code postMin} to {@code postMax} pixels across. */
    public final int postMin;
    public final int postMax;
    /** Height in pixels where a beam of this kind starts (it always reaches the top of its block). */
    public final int beamBottom;
    private final String fallbackName;
    private final boolean custom;

    private Kind(String id, KindStats defaults, int postMin, int postMax, int beamBottom, String fallbackName, boolean custom) {
        this.id = id;
        this.defaults = defaults;
        this.postMin = postMin;
        this.postMax = postMax;
        this.beamBottom = beamBottom;
        this.fallbackName = fallbackName;
        this.custom = custom;
    }

    private static Kind builtin(String id, KindStats defaults, int postMin, int postMax, int beamBottom) {
        Kind k = new Kind(id, defaults, postMin, postMax, beamBottom, null, false);
        BY_ID.put(id, k);
        return k;
    }

    /**
     * Adds a modpack-defined kind. Its id is the full {@code namespace:path} of the support, and its data file is
     * {@code data/<namespace>/firmafulcra/support_kind/<path>.json}. Must be called before blocks are registered.
     */
    public static synchronized Kind custom(String id, KindStats defaults, int postMin, int postMax, int beamBottom, String displayName) {
        if (BY_ID.containsKey(id)) throw new IllegalArgumentException("Support kind " + id + " is already defined");
        Kind k = new Kind(id, defaults, postMin, postMax, beamBottom, displayName, true);
        BY_ID.put(id, k);
        return k;
    }

    /** The kind's id: a plain name for the mod's own kinds ({@code steel_truss}), {@code namespace:path} for custom ones. */
    public String id() {
        return id;
    }

    public boolean isCustom() {
        return custom;
    }

    /** Current numbers: from data on the server, from the synced copy on a client. */
    public KindStats stats() {
        return KindStatsManager.get(this);
    }

    public Component displayName() {
        String key = "firmafulcra.kind." + id.replace(':', '.');
        return fallbackName == null ? Component.translatable(key) : Component.translatableWithFallback(key, fallbackName);
    }

    public static Collection<Kind> values() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static Kind byId(String id) {
        return BY_ID.get(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
