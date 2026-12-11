package dev.travelboy.firmafulcra.item;

import java.util.function.BiFunction;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.MinecraftForge;

import dev.travelboy.firmafulcra.api.SupportSpanEvent;
import dev.travelboy.firmafulcra.kind.Kind;

/**
 * Fills a span between two anchors, shared by every spanning item. The player clicks the side of one anchor;
 * the builder walks straight out from that face, through air or water only, until it meets another anchor.
 *
 * <ul>
 *   <li>No anchor within reach, or the path is blocked: refused with a message.</li>
 *   <li>Gap longer than the kind's span: refused, and the message gives the limit.</li>
 *   <li>Not enough items in hand (survival): refused; a span costs one item per block filled.</li>
 *   <li>{@link SupportSpanEvent} cancelled: refused.</li>
 * </ul>
 * All checks happen before anything is placed, so a refused span changes nothing.
 */
public final class SpanBuilder {
    /** How far past the longest allowed span we still look, so "too far" can name the real gap. */
    private static final int LOOK_PAST = 8;

    /** Places the piece at index {@code i} of a span of {@code n} blocks running in {@code dir}. */
    @FunctionalInterface
    public interface PieceFactory {
        BlockState piece(int i, int n, Direction dir, BlockState existing);
    }

    private SpanBuilder() {}

    /**
     * @param anchor  which blocks a span may end on
     * @param maxSpan longest allowed span, given the start and end anchor states (lets trusses check shoes)
     * @param tooFarHint extra text appended to the "too far" message, or null
     * @param endCheck  extra check on the far anchor's position; returns a refusal message, or null if fine
     */
    public static InteractionResult build(UseOnContext ctx, Kind kind, Predicate<BlockState> anchor,
                                          BiFunction<BlockState, BlockState, Integer> maxSpan, int longestSpan,
                                          PieceFactory pieces, Component itemName, Component tooFarHint,
                                          java.util.function.Function<BlockPos, Component> endCheck) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos from = ctx.getClickedPos();
        Direction dir = ctx.getClickedFace();
        BlockState start = level.getBlockState(from);
        ItemStack stack = ctx.getItemInHand();

        int limit = longestSpan + LOOK_PAST;
        int found = -1;
        for (int i = 1; i <= limit + 1; i++) {
            BlockPos p = from.relative(dir, i);
            BlockState st = level.getBlockState(p);
            if (anchor.test(st)) {
                found = i;
                break;
            }
            if (!isOpen(st)) {
                if (i == 1) return InteractionResult.PASS;
                return refuse(player, Component.translatable("firmafulcra.msg.blocked", i));
            }
        }
        if (found < 0) {
            return refuse(player, Component.translatable("firmafulcra.msg.no_anchor", kind.displayName(), limit));
        }
        int gap = found - 1;
        if (gap == 0) {
            return refuse(player, Component.translatable("firmafulcra.msg.adjacent"));
        }
        BlockState end = level.getBlockState(from.relative(dir, found));
        int max = maxSpan.apply(start, end);
        if (gap > max) {
            Component msg = Component.translatable("firmafulcra.msg.too_far", kind.displayName(), max, gap);
            if (tooFarHint != null) msg = msg.copy().append(" ").append(tooFarHint);
            return refuse(player, msg);
        }
        if (endCheck != null) {
            Component problem = endCheck.apply(from.relative(dir, found));
            if (problem != null) return refuse(player, problem);
        }
        boolean free = player != null && player.getAbilities().instabuild;
        if (!free && stack.getCount() < gap) {
            return refuse(player, Component.translatable("firmafulcra.msg.need_items", gap, itemName));
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        SupportSpanEvent event = new SupportSpanEvent(level, player, kind, from, dir, gap, max);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            String m = event.getMessage();
            return refuse(player, m != null ? Component.literal(m) : Component.translatable("firmafulcra.msg.cancelled"));
        }

        for (int i = 0; i < gap; i++) {
            BlockPos p = from.relative(dir, i + 1);
            level.setBlock(p, pieces.piece(i, gap, dir, level.getBlockState(p)), Block.UPDATE_ALL);
        }
        if (!free) stack.shrink(gap);
        BlockState first = level.getBlockState(from.relative(dir));
        level.playSound(null, from.relative(dir, (gap + 1) / 2), first.getSoundType(level, from, player).getPlaceSound(),
            SoundSource.BLOCKS, 1.0F, 0.9F);
        return InteractionResult.CONSUME;
    }

    /** Air, plants, snow and water may be built through; anything solid blocks the span. */
    public static boolean isOpen(BlockState state) {
        return state.canBeReplaced() && (state.getFluidState().isEmpty() || state.getFluidState().is(Fluids.WATER));
    }

    static InteractionResult refuse(Player player, Component message) {
        if (player != null && !player.level().isClientSide) {
            player.displayClientMessage(message, true);
        }
        return InteractionResult.FAIL;
    }
}
