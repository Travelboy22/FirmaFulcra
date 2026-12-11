package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * The {@code FirmaFulcraEvents} group:
 * <ul>
 *   <li>{@code FirmaFulcraEvents.registerSupports(e => ...)}, startup: define new supports (see
 *       {@link RegisterSupportsKubeEvent}).</li>
 *   <li>{@code FirmaFulcraEvents.span(e => ...)}, server: before any span is filled; {@code e.cancel()} refuses it.</li>
 *   <li>{@code FirmaFulcraEvents.vaultCured(e => ...)}, server: a formwork has cured into a vault.</li>
 * </ul>
 */
public final class FFKubeEvents {
    public static final EventGroup GROUP = EventGroup.of("FirmaFulcraEvents");
    public static final EventHandler REGISTER_SUPPORTS = GROUP.startup("registerSupports", () -> RegisterSupportsKubeEvent.class);
    public static final EventHandler SPAN = GROUP.server("span", () -> SpanKubeEvent.class).hasResult();
    public static final EventHandler VAULT_CURED = GROUP.server("vaultCured", () -> VaultCuredKubeEvent.class);

    private FFKubeEvents() {}
}
