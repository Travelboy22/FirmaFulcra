package dev.travelboy.firmafulcra.compat.kubejs;

import java.util.List;

import net.dries007.tfc.util.Support;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dev.travelboy.firmafulcra.custom.CustomSupports;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;

/**
 * The {@code FirmaFulcra} binding for scripts (read only):
 * <pre>{@code
 * FirmaFulcra.kinds()                    // ['rubble', 'timber_frame', ..., 'mypack:bamboo_support']
 * FirmaFulcra.postHeight('steel_truss')  // 6 (current data value)
 * FirmaFulcra.span('steel_truss')        // 9
 * FirmaFulcra.spanWithShoes('steel_truss') // 13
 * FirmaFulcra.customSupports()           // ids defined by this pack
 * FirmaFulcra.isSupported(level, pos)    // TFC's own check, with Firma Fulcra's up/down fix
 * FirmaFulcra.reach(blockState)          // [up, down, horizontal] or null if the block supports nothing
 * }</pre>
 */
public final class FFKubeBindings {
    private FFKubeBindings() {}

    public static List<String> kinds() {
        return Kind.values().stream().map(Kind::id).toList();
    }

    public static List<String> customSupports() {
        return CustomSupports.registered().stream().map(r -> r.def().id.toString()).toList();
    }

    private static KindStats stats(String kind) {
        Kind k = Kind.byId(kind);
        if (k == null) throw new IllegalArgumentException("Unknown support kind " + kind + "; known: " + kinds());
        return k.stats();
    }

    public static int postHeight(String kind) {
        return stats(kind).postHeight();
    }

    public static int span(String kind) {
        return stats(kind).span();
    }

    public static int spanWithShoes(String kind) {
        return stats(kind).spanWithShoes();
    }

    public static int cureTicks(String kind) {
        return stats(kind).cureTicks();
    }

    public static boolean isSupported(Level level, BlockPos pos) {
        return Support.isSupported(level, pos);
    }

    public static int[] reach(BlockState state) {
        Support s = Support.get(state);
        return s == null ? null : new int[] {s.getSupportUp(), s.getSupportDown(), s.getSupportHorizontal()};
    }
}
