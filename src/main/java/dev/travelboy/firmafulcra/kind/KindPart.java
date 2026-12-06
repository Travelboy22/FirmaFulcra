package dev.travelboy.firmafulcra.kind;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by every block that belongs to a support kind. Spans only join parts of the same kind, so a
 * steel truss never hangs from a timber post and TFC's own beams never join ours.
 */
public interface KindPart {
    Kind kind();

    /** True for blocks a span may start or end on (posts, truss shoes, columns and capitals). */
    default boolean isAnchor() {
        return false;
    }

    static boolean isPartOf(BlockState state, Kind kind) {
        return state.getBlock() instanceof KindPart p && p.kind() == kind;
    }

    static boolean isAnchorOf(BlockState state, Kind kind) {
        return state.getBlock() instanceof KindPart p && p.kind() == kind && p.isAnchor();
    }
}
