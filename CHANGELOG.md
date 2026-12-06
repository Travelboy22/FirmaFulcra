# Firma Fulcra 1.0.1 for Minecraft 1.21.1 (NeoForge)

## New
- Timber frames and frame braces in the woods of ArborFirmaCraft (araucaria, baobab, beech, cypress, eucalyptus, fig, ginkgo, hevea, ipe, ironwood, mahoe, mahogany, teak, tualang) and Beneath (crimson, warped). Same numbers as the TFC woods: posts 4, span 5, holds 2/2/5, braces 1/2/4.
- Crimson and warped frames do not burn, like vanilla Nether wood. The other woods burn like TFC's supports.

## Fixed
- Frame braces showed see-through gaps and stray pink and green pixels at their ends: the tilted plank had no texture coordinates past the block edge. They now have explicit UVs.
- Timber frame posts, beams and braces all use the wood's planed "sheet" texture, as TFC and ArborFirmaCraft supports do. Before, posts used bark and beams used planks, so smooth-barked woods such as baobab looked like stone posts under a wooden beam.

## How it works
- The blocks and items (`firmafulcra:wood/timber_frame/<wood>`, `wood/frame_post/<wood>`, `wood/frame_beam/<wood>`, `wood/frame_brace/<wood>`) are registered only when `afc` or `beneath` is installed, so the mod still runs without them.
- Their recipes use the addon's own lumber (`afc:wood/lumber/<wood>`, `beneath:wood/lumber/<wood>`) and, like their loot tables, carry a `neoforge:mod_loaded` condition. Block tag entries are optional.
- Their TFC support data lives in built-in datapacks (`resourcepacks/compat_afc`, `resourcepacks/compat_beneath`) that are added only when the addon is installed, because TFC's support loader does not read load conditions. To change their reach, override `data/firmafulcra/tfc/support/timber_frame_beam_afc.json` (and `_brace_afc`, `_beam_beneath`, `_brace_beneath`).

# Firma Fulcra 1.0.0 for Minecraft 1.21.1 (NeoForge)

First release. Requires TerraFirmaCraft 4.2.16 or newer.

## New
- Six support kinds, each with its own post height, span and supported area:
  - Timber Frame (`wood/timber_frame/<wood>`, every TFC wood): posts 4, span 5, holds 2/2/5 (up/down/around).
  - Frame Brace (`wood/frame_brace/<wood>`): knee brace on the side of a frame post, holds 1/2/4, needs no footing.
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
- Recipes: `crafting/wood/timber_frame/<wood>`, `crafting/wood/frame_brace/<wood>`, `crafting/rock/column/<rock>`, `crafting/rock/capital/<rock>`, `crafting/rock/arch_stones/<rock>`, `anvil/wrought_iron_girder` (tier 3), `anvil/steel_truss` and `anvil/steel_truss_shoe` (tier 4), `crafting/formwork`, `crafting/concrete_mix`, `barrel/roman_concrete`.
- Tags: `#firmafulcra:pozzolana` (item, default TFC wood ash), `#firmafulcra:roman_concrete` (fluid), `#firmafulcra:supports` (block). Roman concrete is added to `#tfc:usable_in_barrel` and the TFC bucket fluid tags.
- Server config: `fixSupportDirection`, `archFallsWhenOpen`, `returnFormwork`. Client config: `showTooltips`.
- KubeJS (no plugin needed, use `NativeEvents.onEvent`): `dev.travelboy.firmafulcra.api.SupportSpanEvent` (cancellable, `setMessage`), fired before any span is filled; `dev.travelboy.firmafulcra.api.VaultCuredEvent` (`setReturnsFormwork`), fired when a vault cures.
