package dev.travelboy.firmafulcra.block;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import dev.travelboy.firmafulcra.kind.Kind;

/**
 * Outline and collision shapes for posts and beams, matching each kind's models
 * ({@code models/block/template/<frame|girder|truss>_*.json}): the thickness and beam depth come from the kind
 * ({@link Kind#postMin}, {@link Kind#postMax}, {@link Kind#beamBottom}), so custom kinds get matching outlines too.
 * TFC's own shapes are for its 6 pixel timber, so they would not fit ours.
 */
final class SupportShapes {
    private static final Map<BlockState, VoxelShape> CACHE = new ConcurrentHashMap<>();

    private SupportShapes() {}

    static VoxelShape get(BlockState state, Kind kind, boolean post) {
        return CACHE.computeIfAbsent(state, s -> build(s, kind, post));
    }

    private static VoxelShape build(BlockState state, Kind kind, boolean post) {
        int a = kind.postMin, b = kind.postMax, y = kind.beamBottom;
        VoxelShape shape = post ? Block.box(a, 0, a, b, 16, b) : Block.box(a, y, a, b, 16, b);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (!state.getValue(KindBeamBlock.PROPERTY_BY_DIRECTION.get(dir))) continue;
            VoxelShape arm = switch (dir) {
                case NORTH -> Block.box(a, y, 0, b, 16, a);
                case SOUTH -> Block.box(a, y, b, b, 16, 16);
                case WEST -> Block.box(0, y, a, a, 16, b);
                default -> Block.box(b, y, a, 16, 16, b);
            };
            shape = Shapes.or(shape, arm);
        }
        return shape;
    }
}
