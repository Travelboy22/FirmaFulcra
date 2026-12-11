package dev.travelboy.firmafulcra.network;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindStats;
import dev.travelboy.firmafulcra.kind.KindStatsManager;

/**
 * Server to client: the loaded {@link KindStats} of every kind, sent on login and after {@code /reload}, so
 * tooltips, Jade and EMI show the server's numbers.
 */
public record KindStatsPayload(Map<String, KindStats> stats) {
    public static KindStatsPayload current() {
        Map<String, KindStats> map = new HashMap<>();
        KindStatsManager.all().forEach((k, v) -> map.put(k.id(), v));
        return new KindStatsPayload(map);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(stats.size());
        stats.forEach((id, s) -> {
            buf.writeUtf(id);
            s.write(buf);
        });
    }

    public static KindStatsPayload decode(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        Map<String, KindStats> map = new HashMap<>();
        for (int i = 0; i < n; i++) map.put(buf.readUtf(), KindStats.read(buf));
        return new KindStatsPayload(map);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            Map<Kind, KindStats> map = new HashMap<>();
            stats.forEach((id, s) -> {
                Kind k = Kind.byId(id);
                if (k != null) map.put(k, s);
            });
            KindStatsManager.set(map);
        });
        context.get().setPacketHandled(true);
    }
}
