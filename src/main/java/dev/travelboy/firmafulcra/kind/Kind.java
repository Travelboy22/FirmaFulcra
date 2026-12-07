package dev.travelboy.firmafulcra.kind;

import java.util.Locale;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import dev.travelboy.firmafulcra.FirmaFulcra;

/**
 * The seven support kinds this mod adds. Each kind has its own way of building; the numbers that tune it
 * (post height, span, cure time) live in {@link KindStats}, loaded from data. How far a kind supports rock
 * is never stored here: that is TFC's own {@code tfc/support} data, so TFC's collapse code, the TFC Support
 * Indicator and every other TFC addon read the same reach.
 */
public enum Kind {
    RUBBLE(new KindStats(3, 5, 0, 0)),
    TIMBER_FRAME(new KindStats(4, 5, 0, 0)),
    MASONRY_ARCH(new KindStats(5, 7, 0, 0)),
    MASONRY_COLUMN(new KindStats(8, 0, 0, 0)),
    WROUGHT_IRON_GIRDER(new KindStats(4, 9, 0, 0)),
    STEEL_TRUSS(new KindStats(6, 9, 13, 0)),
    ROMAN_CONCRETE(new KindStats(0, 0, 0, 24000));

    /** Values used when no data file defines the kind (and the defaults shipped in the mod's own data). */
    public final KindStats defaults;

    Kind(KindStats defaults) {
        this.defaults = defaults;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ResourceLocation location() {
        return FirmaFulcra.id(id());
    }

    /** Current numbers: from data on the server, from the synced copy on a client. */
    public KindStats stats() {
        return KindStatsManager.get(this);
    }

    public Component displayName() {
        return Component.translatable("firmafulcra.kind." + id());
    }

    public static Kind byId(String id) {
        for (Kind k : values()) {
            if (k.id().equals(id)) return k;
        }
        return null;
    }
}
