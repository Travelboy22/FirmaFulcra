# Firma Fulcra 1.0.8 for Minecraft 1.20.1 (Forge)

## Fixed
- With ArborFirmaCraft installed, the 1.20.1 version added araucaria, beech, ginkgo and mahoe timber frames, which ArborFirmaCraft for 1.20.1 does not have: they had no textures and no recipe. They are gone; the 10 ArborFirmaCraft woods of 1.20.1 (baobab, cypress, eucalyptus, fig, hevea, ipe, ironwood, mahogany, teak, tualang) are unchanged. The 1.21.1 version is not affected and stays at 1.0.7.

# Firma Fulcra 1.0.7 for Minecraft 1.21.1 (NeoForge) and 1.20.1 (Forge)

## Fixed
- Crafting rubble supports on 1.21.1 used up the chisel. The chisel now stays in the grid and loses one point of durability, as on 1.20.1.
- The rubble support recipe is now laid out rock, chisel, rock over mortar, rock, mortar (same ingredients as before). The field guide on 1.20.1 showed the old layout scrambled.

# Firma Fulcra 1.0.6 for Minecraft 1.21.1 (NeoForge) and 1.20.1 (Forge)

## New
- Modpacks can add their own supports, as many as they like, each with its own textures, post height, span, reach (up, down and around), post and beam thickness, hardness, resistance, sound, mining tool and flammability. Two types: span (post and beam, like a timber frame) and column (drums and a capital, like a masonry column; custom columns also serve as arch piers).
  - In a KubeJS startup script: `FirmaFulcraEvents.registerSupports(event => { event.span('mypack:bamboo_support').postTexture(...).postHeight(4).span(6).reach(2, 2, 5) ... })`, or `event.column(id)`.
  - Without KubeJS: JSON files in `config/firmafulcra/supports/*.json` (an example is written to `_example.json.txt` there on first start).
  - Firma Fulcra registers the blocks and item under the pack's own namespace (span: item `<id>`, blocks `<id>_post`, `<id>_beam`; column: `<id>` and `<id>_capital`) and generates their blockstates, models, English names, loot tables, mineable tags, `#firmafulcra:supports` tag, TFC support data and support kind data in a built-in pack at the bottom of the pack list, so any of it can be overridden. Custom supports collapse, show in the TFC Support Indicator, Jade and EMI, and build like the mod's own.
- KubeJS events `FirmaFulcraEvents.span` (server, cancellable, `e.kind`, `e.gap`, `e.maxSpan`, `e.from`, `e.to`, `e.player`, `e.level`, `e.setMessage`) and `FirmaFulcraEvents.vaultCured` (server, `e.setReturnsFormwork`).
- KubeJS binding `FirmaFulcra`: `kinds()`, `customSupports()`, `postHeight(kind)`, `span(kind)`, `spanWithShoes(kind)`, `cureTicks(kind)`, `isSupported(level, pos)`, `reach(blockState)`.
- Forge 1.20.1 version, for TerraFirmaCraft 3.2. Same content and features as the 1.21.1 version, except tuff supports (TerraFirmaCraft 3.2 has no tuff).

## Changed
- Support kinds are an open registry instead of a fixed list; kind ids of custom supports are their full `namespace:path`.
- Column outlines follow the kind's width.

# Firma Fulcra 1.0.5 for Minecraft 1.21.1 (NeoForge)

## Changed
- Formwork is now an open board mould. The concrete inside rises in eight steps as it fills (125 mB each) and is level with the top when full and curing. The block state `filled` is replaced by `level` (0 to 8); formwork already placed shows as empty until something is poured into it.
- A formwork placed full by a command or structure starts curing on its own.

## Fixed
- Steel trusses look solid at the top and bottom from inside the lattice, not see-through: 2 px steel chord plates inside the top and bottom of every truss piece.

# Firma Fulcra 1.0.4 for Minecraft 1.21.1 (NeoForge)

## Fixed
- Arches no longer look like they float: a column drum or capital that an arch stone springs from shows a stone joint on that side (new `north/east/south/west` block states on columns and capitals, visual only).
- A steel truss now joins its truss shoe: the shoe shows a steel bracket on each side a truss meets it (new side states on the shoe, visual only).
- Steel truss texture redrawn: solid steel along every edge and corner, and the X runs corner to corner. Seen from above or below the truss shows its solid chords (`steel_truss_chord` texture).
- Trusses and girders showed only the top part of their texture, cutting off the bottom chord and the lower flange. Their side faces now show the whole texture.

# Firma Fulcra 1.0.3 for Minecraft 1.21.1 (NeoForge)

## New
- Rubble Supports (`firmafulcra:rock/rubble_support/<rock>`, every TFC rock), the cheap early stone support: posts 3 high, span 5, holds 2 up, 2 down, 4 around, like TFC's timber beam. Stone does not burn.
- Recipe `crafting/rock/rubble_support/<rock>` (`tfc:advanced_shaped_crafting`): 3 loose or mossy loose rocks of one kind, a chisel (damaged) and 2 mortar give 8.
- Blocks `rock/rubble_post/<rock>` and `rock/rubble_beam/<rock>` with the rock's cobble texture. Pickaxe, needs the right tool, hardness 5, resistance 8.
- Support data `data/firmafulcra/tfc/support/rubble_beam.json`, kind data `data/firmafulcra/firmafulcra/support_kind/rubble.json`, a field guide page, an EMI page and Jade lines.

# Firma Fulcra 1.0.2 for Minecraft 1.21.1 (NeoForge)

## Removed
- Frame braces (`wood/frame_brace/<wood>`): the block, its items, recipes, loot tables and support data. Timber frames are posts and beams only. Braces already placed in a world disappear when it is loaded with 1.0.2.

# Firma Fulcra 1.0.1 for Minecraft 1.21.1 (NeoForge)

## New
- Timber frames in the woods of ArborFirmaCraft (araucaria, baobab, beech, cypress, eucalyptus, fig, ginkgo, hevea, ipe, ironwood, mahoe, mahogany, teak, tualang) and Beneath (crimson, warped). Same numbers as the TFC woods: posts 4, span 5, holds 2/2/5.
- Crimson and warped frames do not burn, like vanilla Nether wood. The other woods burn like TFC's supports.

## Fixed
- Timber frame posts and beams both use the wood's planed "sheet" texture, as TFC and ArborFirmaCraft supports do. Before, posts used bark and beams used planks, so smooth-barked woods such as baobab looked like stone posts under a wooden beam.

## How it works
- The blocks and items (`firmafulcra:wood/timber_frame/<wood>`, `wood/frame_post/<wood>`, `wood/frame_beam/<wood>`) are registered only when `afc` or `beneath` is installed, so the mod still runs without them.
- Their recipes use the addon's own lumber (`afc:wood/lumber/<wood>`, `beneath:wood/lumber/<wood>`) and, like their loot tables, carry a `neoforge:mod_loaded` condition. Block tag entries are optional.
- Their TFC support data lives in built-in datapacks (`resourcepacks/compat_afc`, `resourcepacks/compat_beneath`) that are added only when the addon is installed, because TFC's support loader does not read load conditions. To change their reach, override `data/firmafulcra/tfc/support/timber_frame_beam_afc.json` (and `timber_frame_beam_beneath.json`).

# Firma Fulcra 1.0.0 for Minecraft 1.21.1 (NeoForge)

First release. Requires TerraFirmaCraft 4.2.16 or newer.

## New
- Six support kinds, each with its own post height, span and supported area:
  - Timber Frame (`wood/timber_frame/<wood>`, every TFC wood): posts 4, span 5, holds 2/2/5 (up/down/around).
  - Masonry Column (`rock/column/<rock>`, `rock/capital/<rock>`, every TFC rock): drums stack to 8, the capital holds 4/2/3.
  - Masonry Arch (`rock/arch_stones/<rock>`): built whole between two piers up to 7 apart, piers up to 5 high, holds 3/2/5. An opened arch falls as brick blocks.
  - Wrought Iron Girder (`wrought_iron_girder`): posts 4, span 9, holds 2/2/6.
  - Steel Truss (`steel_truss`, `steel_truss_shoe`): posts 6, span 9, or 13 with a truss shoe on both posts, holds 3/3/8.
  - Roman Concrete Vault: Concrete Mix, a TFC barrel of water, a bucket and Formwork. Cures after `cure_ticks` (default 24000) of game time, holds 4/2/6, needs no posts.
- Roman Concrete fluid with bucket. Usable in TFC barrels and wooden, red steel and blue steel buckets; formwork has a fluid capability, so Create pipes and spouts can fill it.
- A "Mine Supports" category in TFC's Field Guide with recipes and build diagrams for each kind.
- Optional Jade provider: kind, supported area, span, post height and formwork curing time.
- Optional EMI information page per support kind.
- GameTests for every kind (`gradlew runGameTestServer`).

## How it works
- The supported area of every block is TFC's own support data in `data/firmafulcra/tfc/support/*.json`. TFC's collapse code, `Support.isSupported` and the TFC Support Indicator read it directly.
- Building numbers are data: `data/<any>/firmafulcra/support_kind/<kind>.json` with `post_height`, `span`, `span_with_shoes`, `cure_ticks`. The file name picks the kind. Values are synced to clients for tooltips, Jade and EMI.
- Posts and beams extend TFC's `VerticalSupportBlock` and `HorizontalSupportBlock`. Spans are filled by the item, not by TFC's 5-block fill, and only join parts of the same kind. A span is refused before anything is placed if it is too long, blocked or short of items, with a message that gives the limit.
- Pieces that lose their footing break on the next tick with drops, so removing a post brings down the span it carried.
- Fixed in TFC through a mixin (`SupportCheckMixin`, server config `fixSupportDirection`, default on): `Support.canSupport` and `Support.getMaximumSupportedAreaAround` treated `support_up` as the reach below a support. The collapse check on mining (`getSupportedArea`) already read it correctly. Only supports with different up and down values were affected; TFC's own beam is unchanged.

## For modpack makers
- Recipes: `crafting/wood/timber_frame/<wood>`, `crafting/rock/column/<rock>`, `crafting/rock/capital/<rock>`, `crafting/rock/arch_stones/<rock>`, `anvil/wrought_iron_girder` (tier 3), `anvil/steel_truss` and `anvil/steel_truss_shoe` (tier 4), `crafting/formwork`, `crafting/concrete_mix`, `barrel/roman_concrete`.
- Tags: `#firmafulcra:pozzolana` (item, default TFC wood ash), `#firmafulcra:roman_concrete` (fluid), `#firmafulcra:supports` (block). Roman concrete is added to `#tfc:usable_in_barrel` and the TFC bucket fluid tags.
- Server config: `fixSupportDirection`, `archFallsWhenOpen`, `returnFormwork`. Client config: `showTooltips`.
- KubeJS (no plugin needed, use `NativeEvents.onEvent`): `dev.travelboy.firmafulcra.api.SupportSpanEvent` (cancellable, `setMessage`), fired before any span is filled; `dev.travelboy.firmafulcra.api.VaultCuredEvent` (`setReturnsFormwork`), fired when a vault cures.
