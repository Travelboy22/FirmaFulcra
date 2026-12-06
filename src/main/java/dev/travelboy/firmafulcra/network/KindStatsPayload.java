package dev.travelboy.firmafulcra.network;

import java.util.Map;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import dev.travelboy.firmafulcra.FirmaFulcra;
import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;
import dev.travelboy.firmafulcra.kind.KindStatsManager;

/**
 * Server to client: the loaded {@link KindStats} of every kind, sent on login and after {@code /reload}, so
 * tooltips, Jade and EMI show the server's numbers. Optional: a client without the mod is not refused by it.
 */
public record KindStatsPayload(Map<String, KindStats> stats) implements CustomPacketPayload {
    public static final Type<KindStatsPayload> TYPE = new Type<>(FirmaFulcra.id("kind_stats"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KindStatsPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, KindStats.STREAM_CODEC.cast()), KindStatsPayload::stats,
        KindStatsPayload::new);

    public static KindStatsPayload current() {
        Map<String, KindStats> map = new java.util.HashMap<>();
        KindStatsManager.all().forEach((k, v) -> map.put(k.id(), v));
        return new KindStatsPayload(map);
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            Map<Kind, KindStats> map = new java.util.EnumMap<>(Kind.class);
            stats.forEach((id, s) -> {
                Kind k = Kind.byId(id);
                if (k != null) map.put(k, s);
            });
            KindStatsManager.set(map);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
