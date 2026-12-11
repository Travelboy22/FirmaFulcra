package dev.travelboy.firmafulcra.compat.kubejs;

import java.util.ArrayList;
import java.util.List;

import dev.latvian.mods.kubejs.event.KubeStartupEvent;
import net.minecraft.resources.ResourceLocation;

import dev.travelboy.firmafulcra.custom.CustomSupportDef;

/**
 * {@code FirmaFulcraEvents.registerSupports(event => { ... })} in a startup script. Each call returns a builder whose
 * setters chain; see {@link CustomSupportDef} for every option.
 * <pre>{@code
 * FirmaFulcraEvents.registerSupports(event => {
 *   event.span('mypack:bamboo_support')
 *     .displayName('Bamboo Support')
 *     .postTexture('minecraft:block/bamboo_block')
 *     .beamTexture('minecraft:block/bamboo_planks')
 *     .postHeight(4).span(6).reach(2, 2, 4)
 *     .postWidth(6).beamDepth(6)
 *     .wood()
 *   event.column('mypack:sandstone_column')
 *     .displayName('Sandstone Column')
 *     .postTexture('minecraft:block/sandstone')
 *     .capitalTexture('minecraft:block/cut_sandstone')
 *     .postHeight(10).reach(5, 2, 3)
 *     .stone()
 * })
 * }</pre>
 */
public class RegisterSupportsKubeEvent implements KubeStartupEvent {
    final List<CustomSupportDef> defs = new ArrayList<>();

    /** A post-and-beam support: item {@code id}, blocks {@code id_post} and {@code id_beam}. */
    public CustomSupportDef span(String id) {
        return make(id, CustomSupportDef.Type.SPAN);
    }

    /** A column: drum block and item {@code id}, capital {@code id_capital}. */
    public CustomSupportDef column(String id) {
        return make(id, CustomSupportDef.Type.COLUMN);
    }

    private CustomSupportDef make(String id, CustomSupportDef.Type type) {
        CustomSupportDef d = new CustomSupportDef(ResourceLocation.parse(id));
        d.type = type;
        d.source = "KubeJS startup script";
        defs.add(d);
        return d;
    }
}
