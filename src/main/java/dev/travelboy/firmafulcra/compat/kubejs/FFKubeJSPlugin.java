package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;

/**
 * KubeJS plugin, listed in {@code kubejs.plugins.txt}; KubeJS loads it only when KubeJS is installed, so nothing
 * here is ever touched without KubeJS. Adds the {@code FirmaFulcraEvents} group and the {@code FirmaFulcra} binding.
 */
public class FFKubeJSPlugin extends KubeJSPlugin {
    @Override
    public void registerEvents() {
        FFKubeEvents.GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent bindings) {
        bindings.add("FirmaFulcra", FFKubeBindings.class);
    }
}
