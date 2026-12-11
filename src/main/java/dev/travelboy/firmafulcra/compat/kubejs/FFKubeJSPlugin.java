package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;

/**
 * KubeJS plugin, listed in {@code kubejs.plugins.txt}; KubeJS loads it only when KubeJS is installed, so nothing
 * here is ever touched without KubeJS. Adds the {@code FirmaFulcraEvents} group and the {@code FirmaFulcra} binding.
 */
public class FFKubeJSPlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(FFKubeEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("FirmaFulcra", FFKubeBindings.class);
    }
}
