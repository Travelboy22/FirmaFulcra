package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import dev.travelboy.firmafulcra.api.VaultCuredEvent;

/** {@code FirmaFulcraEvents.vaultCured(e => ...)}: formwork has cured into a vault. {@code e.setReturnsFormwork(false)} keeps the formwork. */
public class VaultCuredKubeEvent implements KubeEvent {
    private final VaultCuredEvent event;

    public VaultCuredKubeEvent(VaultCuredEvent event) {
        this.event = event;
    }

    public Level getLevel() {
        return event.getLevel();
    }

    public BlockPos getPos() {
        return event.getPos();
    }

    public boolean getReturnsFormwork() {
        return event.returnsFormwork();
    }

    public void setReturnsFormwork(boolean value) {
        event.setReturnsFormwork(value);
    }
}
