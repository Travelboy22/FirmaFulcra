package dev.travelboy.firmafulcra.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;

/**
 * Posted on {@code MinecraftForge.EVENT_BUS} (server side) when a filled formwork has cured and is about to become a
 * Roman concrete vault. Listeners may decide whether the formwork item drops back out.
 *
 * <p>KubeJS (server script): {@code NativeEvents.onEvent('dev.travelboy.firmafulcra.api.VaultCuredEvent', e => { e.setReturnsFormwork(false) })}
 */
public class VaultCuredEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private boolean returnsFormwork;

    public VaultCuredEvent(Level level, BlockPos pos, boolean returnsFormwork) {
        this.level = level;
        this.pos = pos;
        this.returnsFormwork = returnsFormwork;
    }

    public Level getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public boolean returnsFormwork() {
        return returnsFormwork;
    }

    public void setReturnsFormwork(boolean value) {
        this.returnsFormwork = value;
    }
}
