package dev.travelboy.firmafulcra.custom;

import java.util.Locale;

import net.minecraft.resources.ResourceLocation;

/**
 * One support defined by a modpack, either in a KubeJS startup script ({@code FirmaFulcraEvents.registerSupports})
 * or in a JSON file in {@code config/firmafulcra/supports/}. The setters return {@code this} so scripts can chain
 * them. Everything has a sensible default, so only the id is required.
 *
 * <p>Two types:
 * <ul>
 *   <li><b>span</b> (default): an item that raises posts and fills beams between them, like a timber frame.
 *       Registers item {@code <id>}, blocks {@code <id>_post} and {@code <id>_beam}; the beam supports rock.</li>
 *   <li><b>column</b>: stackable drums crowned by a capital, like a masonry column. Registers block and item
 *       {@code <id>} (the drum) and {@code <id>_capital}; the capital supports rock. Columns also serve as arch
 *       piers.</li>
 * </ul>
 * Sizes are in pixels (a block is 16). Textures are resource locations such as {@code mypack:block/bamboo_beam}
 * (a KubeJS pack puts them in {@code kubejs/assets/mypack/textures/block/}) or any existing texture.
 */
public class CustomSupportDef {
    public enum Type { SPAN, COLUMN }

    public final ResourceLocation id;
    public Type type = Type.SPAN;
    public String name;
    public String postTexture = "minecraft:block/stripped_oak_log";
    public String beamTexture;
    public String capitalTexture;
    public String capitalTopTexture;
    public int postHeight = 3;
    public int span = 5;
    public int reachUp = 2;
    public int reachDown = 2;
    public int reachHorizontal = 4;
    public int postWidth = 8;
    public int beamDepth = 8;
    public float hardness = 2.0F;
    public float resistance = -1;
    public String sound = "wood";
    public String tool = "axe";
    public boolean requiresTool = false;
    public boolean flammable = true;
    /** Where it came from, for error messages: a script or a file name. */
    public String source = "?";

    public CustomSupportDef(ResourceLocation id) {
        this.id = id;
    }

    // ---- chainable setters, named for scripts ----

    /** "span" or "column". */
    public CustomSupportDef type(String type) {
        this.type = Type.valueOf(type.trim().toUpperCase(Locale.ROOT));
        return this;
    }

    public CustomSupportDef displayName(String name) {
        this.name = name;
        return this;
    }

    /** Sets the post (or drum) and beam (or capital) texture at once. */
    public CustomSupportDef texture(String texture) {
        this.postTexture = texture;
        this.beamTexture = texture;
        return this;
    }

    public CustomSupportDef postTexture(String texture) {
        this.postTexture = texture;
        return this;
    }

    public CustomSupportDef beamTexture(String texture) {
        this.beamTexture = texture;
        return this;
    }

    /** Column type: the capital's sides (default: the drum texture). */
    public CustomSupportDef capitalTexture(String texture) {
        this.capitalTexture = texture;
        return this;
    }

    /** Column type: the top slab of the capital (default: the capital texture). */
    public CustomSupportDef capitalTopTexture(String texture) {
        this.capitalTopTexture = texture;
        return this;
    }

    /** How many posts (or drums) may stand in one stack. 1 to 64. */
    public CustomSupportDef postHeight(int height) {
        this.postHeight = height;
        return this;
    }

    /** Span type: the most beam blocks between two posts. 1 to 64. */
    public CustomSupportDef span(int span) {
        this.span = span;
        return this;
    }

    /** How far the beam (or capital) holds rock: blocks above it, below it, and to every side. */
    public CustomSupportDef reach(int up, int down, int horizontal) {
        this.reachUp = up;
        this.reachDown = down;
        this.reachHorizontal = horizontal;
        return this;
    }

    /** Thickness of the post (and beam) in pixels, 2 to 16. */
    public CustomSupportDef postWidth(int pixels) {
        this.postWidth = pixels;
        return this;
    }

    /** Span type: how deep the beam hangs from the top of its block, in pixels, 2 to 16. */
    public CustomSupportDef beamDepth(int pixels) {
        this.beamDepth = pixels;
        return this;
    }

    public CustomSupportDef hardness(float hardness) {
        this.hardness = hardness;
        return this;
    }

    public CustomSupportDef resistance(float resistance) {
        this.resistance = resistance;
        return this;
    }

    /** wood, stone, metal, deepslate, bamboo, nether_wood, copper, mud_bricks, chain, gravel or wool. */
    public CustomSupportDef sound(String sound) {
        this.sound = sound;
        return this;
    }

    /** axe, pickaxe, shovel, hoe or none: which tool mines it (and the matching mineable tag). */
    public CustomSupportDef tool(String tool) {
        this.tool = tool;
        return this;
    }

    public CustomSupportDef requiresTool(boolean requires) {
        this.requiresTool = requires;
        return this;
    }

    public CustomSupportDef flammable(boolean flammable) {
        this.flammable = flammable;
        return this;
    }

    /** Shortcut: wood sound, axe, burns. */
    public CustomSupportDef wood() {
        return sound("wood").tool("axe").requiresTool(false).flammable(true);
    }

    /** Shortcut: stone sound, pickaxe, needs the tool, does not burn. */
    public CustomSupportDef stone() {
        return sound("stone").tool("pickaxe").requiresTool(true).flammable(false);
    }

    /** Shortcut: metal sound, pickaxe, needs the tool, does not burn. */
    public CustomSupportDef metal() {
        return sound("metal").tool("pickaxe").requiresTool(true).flammable(false);
    }

    // ---- derived values ----

    public String displayNameOrDefault() {
        if (name != null && !name.isBlank()) return name;
        StringBuilder sb = new StringBuilder();
        for (String w : id.getPath().replace('/', '_').split("_")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.toString();
    }

    public String beamTextureOrPost() {
        return beamTexture != null ? beamTexture : postTexture;
    }

    public String capitalTextureOrDrum() {
        return capitalTexture != null ? capitalTexture : postTexture;
    }

    public String capitalTopOrCapital() {
        return capitalTopTexture != null ? capitalTopTexture : capitalTextureOrDrum();
    }

    public int postMin() {
        return (16 - clamp(postWidth, 2, 16)) / 2;
    }

    public int postMax() {
        return 16 - postMin();
    }

    public int beamBottom() {
        return 16 - clamp(beamDepth, 2, 16);
    }

    public float resistanceOrDefault() {
        return resistance >= 0 ? resistance : hardness * 1.5F;
    }

    /** Throws with a readable message if a value is out of range. */
    public void validate() {
        check(postHeight >= 1 && postHeight <= 64, "postHeight must be 1 to 64");
        check(type == Type.COLUMN || (span >= 1 && span <= 64), "span must be 1 to 64");
        check(reachUp >= 0 && reachDown >= 0 && reachHorizontal >= 0 && reachUp <= 32 && reachDown <= 32 && reachHorizontal <= 32,
            "reach values must be 0 to 32");
        check(postWidth >= 2 && postWidth <= 16, "postWidth must be 2 to 16");
        check(beamDepth >= 2 && beamDepth <= 16, "beamDepth must be 2 to 16");
        check(hardness >= 0, "hardness must not be negative");
        check(postTexture != null && ResourceLocation.tryParse(postTexture) != null, "postTexture is not a valid id: " + postTexture);
    }

    private void check(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException("Custom support " + id + " (" + source + "): " + message);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
