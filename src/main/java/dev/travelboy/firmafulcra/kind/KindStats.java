package dev.travelboy.firmafulcra.kind;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;

/**
 * The building numbers of one support kind, read from {@code data/<ns>/firmafulcra/support_kind/<kind>.json}.
 *
 * @param postHeight    how many posts (or column drums) may stand in one stack; 0 when the kind has no posts
 * @param span          the most beam blocks one span may fill between two anchors; 0 when the kind has no spans
 * @param spanWithShoes steel truss only: the longer span allowed when both ends sit on truss shoes (0 = unused)
 * @param cureTicks     Roman concrete only: game ticks a filled formwork takes to cure into a vault
 */
public record KindStats(int postHeight, int span, int spanWithShoes, int cureTicks) {
    public static final Codec<KindStats> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(0, 64).optionalFieldOf("post_height", 0).forGetter(KindStats::postHeight),
        Codec.intRange(0, 64).optionalFieldOf("span", 0).forGetter(KindStats::span),
        Codec.intRange(0, 64).optionalFieldOf("span_with_shoes", 0).forGetter(KindStats::spanWithShoes),
        Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("cure_ticks", 0).forGetter(KindStats::cureTicks)
    ).apply(i, KindStats::new));

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(postHeight);
        buf.writeVarInt(span);
        buf.writeVarInt(spanWithShoes);
        buf.writeVarInt(cureTicks);
    }

    public static KindStats read(FriendlyByteBuf buf) {
        return new KindStats(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }
}
