# Firma Fulcra

Mine supports for TerraFirmaCraft beyond the timber beam. Rubble supports, timber frames, masonry arches and columns, wrought iron girders, steel trusses and poured Roman concrete vaults each hold up a different area of rock, stand at a different height, span a different gap and are built in their own way.

Every support is registered through TFC's own support data, so TFC's collapses, the TFC Support Indicator and other TFC addons all see exactly the area each one holds. There is no second collapse system.

- Minecraft 1.20.1, Forge 47 (this branch; the `1.21.1` branch is for NeoForge 1.21.1 and TFC 4.2)
- TerraFirmaCraft 3.2.0 or newer (required)
- Optional: Jade, EMI, KubeJS

## The supports

| Support | Posts | Span | Holds (up / down / around) | Built from |
|---|---|---|---|---|
| TFC support beam (unchanged) | 3 | 5 | 2 / 2 / 4 | logs and a saw |
| Rubble Support | 3 | 5 | 2 / 2 / 4 | loose rocks, a chisel and mortar |
| Timber Frame | 4 | 5 | 2 / 2 / 5 | lumber and copper rods |
| Masonry Arch | piers up to 5 | 7 | 3 / 2 / 5 | rock bricks and mortar |
| Masonry Column (capital) | 8 drums | none | 4 / 2 / 3 | rock bricks and mortar |
| Wrought Iron Girder | 4 | 9 | 2 / 2 / 6 | double wrought iron sheet (anvil) |
| Steel Truss | 6 | 9, or 13 on truss shoes | 3 / 3 / 8 | double steel sheet (anvil) |
| Roman Concrete Vault | none | none | 4 / 2 / 6 | concrete poured into formwork |

"Holds" means a box around the supporting block: that many blocks above it, below it, and to every side. A steel truss therefore keeps a hall 29 blocks wide standing.

All of these numbers are data and can be changed by a datapack (see "For modpack makers").

### Rubble Support
`firmafulcra:rock/rubble_support/<rock>` for every TFC rock: 3 loose rocks of one kind (mossy ones too), a chisel and 2 mortar make 8. It builds exactly like TFC's support beam (posts 3 high, span 5) and holds the same area, but it is stone: it does not burn, and it is made from what you dig out anyway. The posts and beams show the rock's cobble texture, so they stand out against raw rock.

### Timber Frame
`firmafulcra:wood/timber_frame/<wood>` for every TFC wood, and for the woods of ArborFirmaCraft (14) and Beneath (crimson, warped) when those mods are installed. Use it on top of a block to raise a post up to 4 high in one go (sneak to place one). Use it on the side of a frame post to fill a beam to the next frame post in line, up to 5 blocks away. A span costs one item per block filled.

Timber burns, like TFC's own supports, except Beneath's crimson and warped frames: Nether wood does not burn, which makes them the timber of choice near lava.

### Masonry Column and Arch
Column Drums (`firmafulcra:rock/column/<rock>`) stack one at a time to 8 high. A Capital (`firmafulcra:rock/capital/<rock>`) crowns the column; only the capital supports, and it reaches 4 blocks up, which suits tall chambers and stopes.

Arch Stones (`firmafulcra:rock/arch_stones/<rock>`) are used on the side of a column drum or capital. They build the whole arch to the next pier in line, up to 7 blocks away, with full springer stones at the piers and a thin crown. A drum or capital shows a stone joint where an arch springs from it. Piers may be at most 5 high. An arch must stay closed: if a stone or a pier is removed, the arch falls as loose bricks of its rock.

Every TFC rock has its own drums, capitals and arch stones, using TFC's own brick and smooth stone textures.

### Wrought Iron Girder
`firmafulcra:wrought_iron_girder`. Works like the timber frame: posts up to 4 high, a girder up to 9 blocks between posts.

### Steel Truss
`firmafulcra:steel_truss`. Posts up to 6 high. A truss spans 9 blocks between plain posts, or 13 when both posts carry a Steel Truss Shoe (`firmafulcra:steel_truss_shoe`) on top.

### Roman Concrete
1. Craft Concrete Mix: mortar, lime, a pozzolana (wood ash by default, tag `#firmafulcra:pozzolana`) and sand.
2. In a TFC barrel, each mix stirred into 250 mB of water gives 250 mB of Roman Concrete.
3. Carry it in a bucket (vanilla, TFC wooden, red or blue steel) and pour it into Formwork. A Create pipe or spout can fill formwork too.
4. Formwork is an open mould: the concrete inside rises in eight steps (125 mB each) as it fills. Once full, it cures for one Minecraft day of game time into a Roman Concrete Vault, and the formwork drops back out.

A vault needs no posts. Breaking a vault gives nothing back.

## Behaviour
- A span is refused, with a message giving the limit, when the posts are too far apart, the path is blocked, or you carry too few items. Nothing is placed then.
- Posts need a solid block beneath them, like TFC's. Breaking a post drops it and everything it carried: the posts above and the beams of its spans.
- Spans only join parts of their own kind: a truss never hangs from a timber post, and TFC's beams never join ours.

## TFC fix included
TFC 3.2 (and 4.2) has two ways of asking whether a support holds a block. The check made when you mine reads `support_up` as the reach above a support, as the name says. The other check, used for random rock collapses, landslides and by the TFC Support Indicator, reads it the other way round, and also looks for supports in a box that is flipped the same way. TFC's own timber beam reaches 2 up and 2 down, so this never showed. Supports that reach further up than down (capitals, arches, vaults) would be wrong there, so Firma Fulcra corrects it with a small mixin (`SupportCheckMixin`). Symmetric supports such as TFC's beam behave exactly as before. The server config option `fixSupportDirection` turns this off.

## Guide
Firma Fulcra adds a "Mine Supports" category to TFC's own Field Guide rather than a separate book. Players already read about TFC's support beams there, the guide is always at hand in a TFC world, and TFC's diagram and anvil and barrel recipe pages can be used as they are. It has a page per support kind with recipes and a build diagram.

## Integrations
- **Jade** (optional): looking at a support shows its kind, the area it holds, its span and post height, and the curing time left on formwork.
- **EMI** (optional): an information page per support kind. Recipes show as usual.
- **TFC Support Indicator**: works with every support here, because they are TFC support data.
- **ArborFirmaCraft** and **Beneath** (optional): timber frames in their woods. Their blocks are only registered when the mod is installed; their support data is a built-in datapack that is switched on with them (TFC's support loader does not read load conditions).
- **Create** (optional, no code needed): formwork exposes a fluid tank, so pipes and spouts can fill it.
- **KubeJS** (optional): see below.

## For modpack makers

### Data files
| File | What it sets |
|---|---|
| `data/firmafulcra/tfc/supports/*.json` | The area each block holds. TFC's own format: `{"ingredient": [blocks], "support_up": 2, "support_down": 2, "support_horizontal": 5}`. Override a file of the same path to change it. |
| `data/<any>/firmafulcra/support_kind/<kind>.json` | Building numbers per kind. Fields: `post_height`, `span`, `span_with_shoes`, `cure_ticks`. Kinds: `rubble`, `timber_frame`, `masonry_arch`, `masonry_column`, `wrought_iron_girder`, `steel_truss`, `roman_concrete`. The file name picks the kind, so a pack can put its version in its own namespace. |

Example, a datapack that lets trusses span 15 on shoes and cures concrete in half a day:

`data/mypack/firmafulcra/support_kind/steel_truss.json`
```json
{ "post_height": 6, "span": 9, "span_with_shoes": 15 }
```
`data/mypack/firmafulcra/support_kind/roman_concrete.json`
```json
{ "cure_ticks": 12000 }
```
Changes apply on `/reload`. If you raise a reach, TFC's search range follows automatically.

### Recipes
All recipes are plain JSON under `data/firmafulcra/recipes/`:
- `crafting/rock/rubble_support/<rock>` (TFC damage-inputs shaped crafting, damages the chisel)
- `crafting/wood/timber_frame/<wood>`
- `crafting/rock/column/<rock>`, `crafting/rock/capital/<rock>`, `crafting/rock/arch_stones/<rock>`
- `anvil/wrought_iron_girder` (tier 3), `anvil/steel_truss` (tier 4), `anvil/steel_truss_shoe` (tier 4)
- `crafting/formwork`, `crafting/concrete_mix`, `barrel/roman_concrete` (TFC instant barrel recipe)

### Tags
| Tag | Use |
|---|---|
| `#firmafulcra:pozzolana` (item) | What counts as pozzolana in Concrete Mix. Default: TFC wood ash. Add volcanic ash from another mod here. |
| `#firmafulcra:roman_concrete` (fluid) | Fluids formwork accepts. |
| `#firmafulcra:supports` (block) | Every block of this mod that supports rock. |
| `#tfc:usable_in_barrel`, `#tfc:usable_in_wooden_bucket`, `#tfc:usable_in_red_steel_bucket`, `#tfc:usable_in_blue_steel_bucket` (fluid) | Roman concrete is added to these. |

### Config
`firmafulcra-server.toml` (per world, synced to clients):
| Option | Default | Effect |
|---|---|---|
| `fixSupportDirection` | true | Correct TFC's up/down swap in `Support.isSupported` (see above). |
| `archFallsWhenOpen` | true | An opened arch falls as brick blocks. If false, its stones break and drop as items. |
| `returnFormwork` | true | Formwork drops back out when a vault cures. |

`firmafulcra-client.toml`:
| Option | Default | Effect |
|---|---|---|
| `showTooltips` | true | Post height, span and held area in item tooltips. |

### Your own supports
A modpack can add as many supports as it likes, each with its own textures, post height, span, reach and
thickness. Firma Fulcra registers the blocks and item and generates their models, names, loot, mining tag and TFC
support data itself, so they collapse, show in the Support Indicator, Jade and EMI, and build exactly like the
mod's own supports. You only add textures (or reuse existing ones) and a recipe.

There are two types:
- **span** (default): an item that raises posts and fills a beam between them, like a timber frame. Registers the
  item `<id>` and the blocks `<id>_post` and `<id>_beam`. The beam holds the rock.
- **column**: stackable drums crowned by a capital, like a masonry column. Registers block and item `<id>` (the
  drum) and `<id>_capital`. The capital holds the rock. Custom columns also work as arch piers.

Define them in a KubeJS startup script, or without KubeJS in JSON files in `config/firmafulcra/supports/`. Both
are read at startup and must be the same on the server and every client. A restart is needed after a change.

| Option (script / JSON) | Default | Meaning |
|---|---|---|
| `displayName` / `name` | from the id | Name of the item; posts and beams get " Post" and " Beam" added, the capital " Capital". |
| `texture` / `texture` | | Sets the post and beam (or drum and capital) texture at once. |
| `postTexture` / `post_texture` | stripped oak log | Post or drum texture, e.g. `mypack:block/bamboo_post` (in a KubeJS pack: `kubejs/assets/mypack/textures/block/bamboo_post.png`). |
| `beamTexture` / `beam_texture` | the post texture | Span type: beam texture. |
| `capitalTexture` / `capital_texture` | the drum texture | Column type: capital sides. |
| `capitalTopTexture` / `capital_top_texture` | the capital texture | Column type: the capital's top slab. |
| `postHeight` / `post_height` | 3 | Posts (or drums) in one stack, 1 to 64. |
| `span` / `span` | 5 | Span type: longest beam between two posts, 1 to 64. |
| `reach(up, down, horizontal)` / `reach: {up, down, horizontal}` | 2, 2, 4 | Rock held around the beam or capital, 0 to 32 each. |
| `postWidth` / `post_width` | 8 | Post (and beam) thickness in pixels, 2 to 16. |
| `beamDepth` / `beam_depth` | 8 | Span type: how far the beam hangs from the top of its block, 2 to 16 pixels. |
| `hardness` / `hardness` | 2 | Mining time. |
| `resistance` / `resistance` | hardness x 1.5 | Blast resistance. |
| `sound` / `sound` | wood | wood, stone, metal, deepslate, bamboo, nether_wood, copper, mud_bricks, chain, gravel or wool. |
| `tool` / `tool` | axe | axe, pickaxe, shovel, hoe or none (adds the block to that mineable tag). |
| `requiresTool` / `requires_tool` | false | Drops only when mined with the right tool. |
| `flammable` / `flammable` | true | Burns like TFC logs. |
| `wood()`, `stone()`, `metal()` | | Script shortcuts that set sound, tool, requiresTool and flammable together. |

KubeJS startup script (`kubejs/startup_scripts/supports.js`):
```js
FirmaFulcraEvents.registerSupports(event => {
  event.span('mypack:bamboo_support')
    .displayName('Bamboo Support')
    .postTexture('minecraft:block/bamboo_block')
    .beamTexture('minecraft:block/bamboo_planks')
    .postHeight(4).span(6).reach(2, 2, 5)
    .postWidth(6).beamDepth(6)
    .sound('bamboo').wood()

  event.column('mypack:sandstone_column')
    .displayName('Sandstone Column')
    .postTexture('minecraft:block/sandstone')
    .capitalTexture('minecraft:block/cut_sandstone')
    .capitalTopTexture('minecraft:block/chiseled_sandstone')
    .postHeight(10).reach(5, 2, 3).postWidth(10)
    .stone()
})
```

The same without KubeJS, `config/firmafulcra/supports/bamboo.json` (one object, or a list of them; an example is
written to `_example.json.txt` in that folder on first start):
```json
{
  "id": "mypack:bamboo_support",
  "type": "span",
  "name": "Bamboo Support",
  "post_texture": "minecraft:block/bamboo_block",
  "beam_texture": "minecraft:block/bamboo_planks",
  "post_height": 4,
  "span": 6,
  "reach": { "up": 2, "down": 2, "horizontal": 5 },
  "post_width": 6,
  "beam_depth": 6,
  "sound": "bamboo",
  "tool": "axe",
  "flammable": true
}
```

Then give it a recipe as usual, for example in a KubeJS server script:
```js
ServerEvents.recipes(event => {
  event.shaped('8x mypack:bamboo_support', ['BB', 'B '], { B: 'minecraft:bamboo' })
})
```

The generated files sit in a built-in pack at the bottom of the pack list, so anything can still be overridden:
a hand-made model or other names in a resource pack or `kubejs/assets`, a different reach in
`data/<ns>/tfc/supports/<path>.json`, other numbers in `data/<ns>/firmafulcra/support_kind/<path>.json`.

### KubeJS
Besides `registerSupports` above, the `FirmaFulcraEvents` group has two server events, and scripts get a
`FirmaFulcra` binding:

```js
// Refuse long steel trusses until later, with a message (server script)
FirmaFulcraEvents.span(e => {
  // e.kind ('steel_truss', or 'mypack:bamboo_support' for your own), e.gap, e.maxSpan,
  // e.from, e.to, e.player, e.level
  if (e.kind == 'steel_truss' && e.gap > 11) {
    e.setMessage('Long trusses are locked by the pack')
    e.cancel()
  }
})

// Keep the formwork when concrete cures
FirmaFulcraEvents.vaultCured(e => {
  // e.level, e.pos
  e.setReturnsFormwork(false)
})

// Reading values
FirmaFulcra.kinds()                       // every support kind id, yours included
FirmaFulcra.customSupports()              // just the pack's own
FirmaFulcra.postHeight('steel_truss')     // current value from data
FirmaFulcra.span('mypack:bamboo_support')
FirmaFulcra.spanWithShoes('steel_truss')
FirmaFulcra.cureTicks('roman_concrete')
FirmaFulcra.isSupported(level, pos)       // TFC's support check (with the up/down fix)
FirmaFulcra.reach(blockState)             // [up, down, horizontal], or null
```
The underlying NeoForge events (`dev.travelboy.firmafulcra.api.SupportSpanEvent` and `VaultCuredEvent`) can still
be used from Java or with `NativeEvents`.

## Building from source
```
gradlew build
```
The jar is `build/libs/firmafulcra-<version>+1.20.1.jar`. `gradlew runGameTestServer` runs the GameTests (one per support kind, built with the real items and checked against TFC's own support code). `gradlew runClient -PwithKubeJS` adds KubeJS to the dev client.

The textures, models and data files are generated: `python tools/generate_assets.py`, `python tools/generate_textures.py` (needs Pillow) and `python tools/generate_guide.py`.

## Branches
- `1.21.1`: NeoForge 1.21.1 with TerraFirmaCraft 4.2.
- `1.20.1`: Forge 1.20.1 with TerraFirmaCraft 3.2 (this branch, checked out next to the 1.21.1 folder).

## License and credit
MIT, see `LICENSE`. Made by Travelboy22.
