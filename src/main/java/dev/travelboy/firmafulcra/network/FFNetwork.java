package dev.travelboy.firmafulcra.network;

import java.util.Optional;

import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import dev.travelboy.firmafulcra.FirmaFulcra;

/**
 * The mod's network channel. One message: {@link KindStatsPayload}, server to client. The channel accepts clients
 * and servers without the mod (the numbers only feed tooltips, Jade and EMI).
 */
public final class FFNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(FirmaFulcra.id("main"), () -> VERSION,
        v -> true, v -> true);

    private FFNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, KindStatsPayload.class, KindStatsPayload::encode, KindStatsPayload::decode,
            KindStatsPayload::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
