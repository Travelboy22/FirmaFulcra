package dev.travelboy.firmafulcra.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraftforge.common.MinecraftForge;

import dev.travelboy.firmafulcra.api.SupportSpanEvent;
import dev.travelboy.firmafulcra.api.VaultCuredEvent;
import dev.travelboy.firmafulcra.custom.CustomSupportDef;
import dev.travelboy.firmafulcra.custom.CustomSupports;

/**
 * The only class the rest of the mod calls into, and only after checking that KubeJS is loaded. Fires the startup
 * event in the mod constructor (KubeJS loads its startup scripts before our mod is constructed, as Firma Fulcra is
 * ordered after it) and forwards the two NeoForge events to KubeJS server scripts.
 */
public final class FFKubeJS {
    private FFKubeJS() {}

    public static void postRegisterSupports() {
        RegisterSupportsKubeEvent event = new RegisterSupportsKubeEvent();
        if (FFKubeEvents.REGISTER_SUPPORTS.hasListeners()) {
            FFKubeEvents.REGISTER_SUPPORTS.post(ScriptType.STARTUP, event);
        }
        for (CustomSupportDef def : event.defs) {
            CustomSupports.add(def);
        }
        MinecraftForge.EVENT_BUS.addListener(FFKubeJS::onSpan);
        MinecraftForge.EVENT_BUS.addListener(FFKubeJS::onVaultCured);
    }

    private static void onSpan(SupportSpanEvent e) {
        if (!FFKubeEvents.SPAN.hasListeners()) return;
        EventResult r = FFKubeEvents.SPAN.post(ScriptType.SERVER, new SpanKubeEvent(e));
        if (r.interruptFalse()) e.setCanceled(true);
    }

    private static void onVaultCured(VaultCuredEvent e) {
        if (FFKubeEvents.VAULT_CURED.hasListeners()) {
            FFKubeEvents.VAULT_CURED.post(ScriptType.SERVER, new VaultCuredKubeEvent(e));
        }
    }
}
