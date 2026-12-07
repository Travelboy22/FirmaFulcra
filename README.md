# Firma Fulcra

Mine supports for TerraFirmaCraft beyond the timber beam. Rubble supports, timber frames, masonry arches and columns, wrought iron girders, steel trusses and poured Roman concrete vaults each hold up a different area of rock, stand at a different height, span a different gap and are built in their own way.

Every support is registered through TFC's own support data, so TFC's collapses, the TFC Support Indicator and other TFC addons all see exactly the area each one holds. There is no second collapse system.

- Minecraft 1.21.1, NeoForge 21.1
- TerraFirmaCraft 4.2.16 or newer (required)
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
TFC 4.2.16 has two ways of asking whether a support holds a block. The check made when you mine reads `support_up` as the reach above a support, as the name says. The other check, used for random rock collapses, landslides and by the TFC Support Indicator, reads it the other way round, and also looks for supports in a box that is flipped the same way. TFC's own timber beam reaches 2 up and 2 down, so this never showed. Supports that reach further up than down (capitals, arches, vaults) would be wrong there, so Firma Fulcra corrects it with a small mixin (`SupportCheckMixin`). Symmetric supports such as TFC's beam behave exactly as before. The server config option `fixSupportDirection` turns this off.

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
| `data/firmafulcra/tfc/support/*.json` | The area each block holds. TFC's own format: `{"ingredient": [blocks], "support_up": 2, "support_down": 2, "support_horizontal": 5}`. Override a file of the same path to change it. |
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
All recipes are plain JSON under `data/firmafulcra/recipe/`:
- `crafting/rock/rubble_support/<rock>` (TFC advanced shaped crafting, damages the chisel)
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

### KubeJS
No KubeJS plugin is needed. Two NeoForge events can be used from server scripts with `NativeEvents`:

```js
// Gate long trusses behind a stage, and keep formwork when a vault cures
NativeEvents.onEvent('dev.travelboy.firmafulcra.api.SupportSpanEvent', e => {
  // e.getKind().id(), e.getGap(), e.getMaxSpan(), e.getFrom(), e.getTo(), e.getPlayer(), e.getLevel()
  if (e.getKind().id() == 'steel_truss' && e.getGap() > 11) {
    e.setCanceled(true)
    e.setMessage('Long trusses are locked by the pack')
  }
})
NativeEvents.onEvent('dev.travelboy.firmafulcra.api.VaultCuredEvent', e => {
  // e.getLevel(), e.getPos()
  e.setReturnsFormwork(false)
})
```
`SupportSpanEvent` fires just before any span (frame beam, arch, girder, truss) is filled and can be cancelled. `VaultCuredEvent` fires when formwork turns into a vault.

## Building from source
```
gradlew build
```
The jar is `build/libs/firmafulcra-<version>+1.21.1.jar`. `gradlew runGameTestServer` runs the GameTests (one per support kind, built with the real items and checked against TFC's own support code). `gradlew runClient -PwithKubeJS` adds KubeJS to the dev client.

The textures, models and data files are generated: `python tools/generate_assets.py`, `python tools/generate_textures.py` (needs Pillow) and `python tools/generate_guide.py`.

## Branches
- `1.21.1`: NeoForge 1.21.1 (this branch). There is no 1.20.1 version.

## License and credit
MIT, see `LICENSE`. Made by Travelboy22.
