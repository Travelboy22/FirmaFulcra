package dev.travelboy.firmafulcra.registry;

import java.util.List;

import net.minecraftforge.fml.ModList;

/**
 * Woods from TFC addons that get timber frames, registered only when that addon is installed
 * (ModList is filled before any mod is constructed, so this is known when our blocks are registered).
 * Their lumber and textures are referenced by the addon's own ids, which follow TFC's naming:
 * {@code <mod>:wood/lumber/<wood>}, {@code <mod>:block/wood/planks/<wood>}, {@code <mod>:block/wood/log/<wood>}.
 * Recipes, loot tables and support data for them carry a {@code neoforge:mod_loaded} condition.
 *
 * <p>Beneath's crimson and warped woods are Nether woods and, as in vanilla, do not burn.
 */
public final class CompatWoods {
    public record Entry(String modId, String wood, boolean flammable) {
        public boolean loaded() {
            return ModList.get().isLoaded(modId);
        }
    }

    /** ArborFirmaCraft's woods on 1.20.1 (araucaria, beech, ginkgo and mahoe exist only in its 1.21.1 version). */
    private static final String[] AFC = {"baobab", "cypress", "eucalyptus", "fig", "hevea", "ipe", "ironwood", "mahogany",
        "teak", "tualang"};

    public static final List<Entry> ALL;

    static {
        java.util.ArrayList<Entry> list = new java.util.ArrayList<>();
        for (String w : AFC) list.add(new Entry("afc", w, true));
        list.add(new Entry("beneath", "crimson", false));
        list.add(new Entry("beneath", "warped", false));
        ALL = List.copyOf(list);
    }

    /** The entries whose addon is installed right now. */
    public static List<Entry> loaded() {
        return ALL.stream().filter(Entry::loaded).toList();
    }

    private CompatWoods() {}
}
