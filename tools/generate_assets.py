"""Generates Firma Fulcra's JSON resources: blockstates, models, loot tables, recipes, tags, TFC support data,
support kind data and the English lang file. Run from the repo root: python tools/generate_assets.py

Wood and rock lists match TFC 4.2.16's Wood and Rock enums. Wood and stone parts use TFC's own textures by
reference (tfc:block/wood/planks/<wood>, tfc:block/rock/bricks/<rock>), so every variant matches TFC's look;
the metal and concrete textures are the mod's own (tools/generate_textures.py).
"""
import json
import os

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
NS = 'firmafulcra'

WOODS = ['acacia', 'ash', 'aspen', 'birch', 'blackwood', 'chestnut', 'douglas_fir', 'hickory', 'kapok', 'mangrove',
         'maple', 'oak', 'palm', 'pine', 'rosewood', 'sequoia', 'spruce', 'sycamore', 'white_cedar', 'willow']
ROCKS = ['granite', 'diorite', 'gabbro', 'shale', 'claystone', 'limestone', 'conglomerate', 'dolomite', 'chert',
         'chalk', 'rhyolite', 'basalt', 'andesite', 'dacite', 'quartzite', 'slate', 'phyllite', 'schist',
         'gneiss', 'marble']
# Woods from TFC addons: (mod id, wood). Their blocks exist only when the addon is installed (CompatWoods.java),
# so their recipes, loot tables and support data go in built-in datapacks (resourcepacks/compat_<mod>) that
# FirmaFulcra.addPacks enables only when that addon is installed.
# This is the Forge 1.20.1 / TFC 3.2 branch: plural data folders, older recipe formats, forge: tags.
# ArborFirmaCraft for 1.20.1 has 10 woods (araucaria, beech, ginkgo and mahoe exist only in its 1.21.1 version)
COMPAT = [('afc', w) for w in ['baobab', 'cypress', 'eucalyptus', 'fig', 'hevea', 'ipe',
                               'ironwood', 'mahogany', 'teak', 'tualang']] + [('beneath', 'crimson'), ('beneath', 'warped')]
FACES = ['north', 'east', 'south', 'west', 'up', 'down']

lang = {}


def title(s):
    return ' '.join(w.capitalize() for w in s.split('_'))


def write(path, data):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


def box(f, t, tex='#texture', updown=None, full_v=False):
    faces = {d: {'texture': (updown if updown and d in ('up', 'down') else tex)} for d in FACES}
    if full_v:
        # side faces show the whole texture height even when the element is shorter than a block (girders,
        # trusses), so their bottom flange or chord is not cut off; u still follows the position, so the pieces
        # of one block (centre and arms) line up into one picture
        faces['south']['uv'] = [f[0], 0, t[0], 16]
        faces['north']['uv'] = [16 - t[0], 0, 16 - f[0], 16]
        faces['east']['uv'] = [16 - t[2], 0, 16 - f[2], 16]
        faces['west']['uv'] = [f[2], 0, t[2], 16]
    return {'from': f, 'to': t, 'faces': faces}


def model(parent, **textures):
    return {'parent': parent, 'textures': textures}


# ---------- shared parent models ----------
def parent_models():
    m = 'assets/%s/models/block/template/' % NS
    # posts and beams, one shape set per kind: (post min, post max, beam bottom y)
    shapes = {
        'frame': (4, 12, 8),    # timber frame: 8 wide post, beam from y=8
        'girder': (5, 11, 8),   # wrought iron: slim post and girder
        'truss': (3, 13, 4),    # steel truss: deep truss from y=4
    }
    for name, (a, b, y) in shapes.items():
        base = {'parent': 'block/block', 'render_type': 'minecraft:cutout'}
        # a steel truss is open lattice on its sides; seen from above or below it shows its solid chords
        ud = '#chord' if name == 'truss' else None
        fv = name in ('truss', 'girder')

        def chords(lo, hi, bottom, name=name):
            # 2 px steel plates just inside the top and bottom of the truss, so its chords are solid when you look
            # up or down from inside the lattice (the outer box's own top and bottom only face outwards)
            if name != 'truss':
                return []
            e = 0.02
            return [box([lo[0], 14, lo[1] + e], [hi[0], 16 - e, hi[1] - e], '#chord'),
                    box([lo[0], bottom + e, lo[1] + e], [hi[0], bottom + 2, hi[1] - e], '#chord')]
        write(m + name + '_post.json', {**base, 'textures': {'particle': '#post'},
                                        'elements': [box([a, 0, a], [b, 16, b], '#post')]})
        write(m + name + '_beam.json', {**base, 'textures': {'particle': '#beam'},
                                        'elements': [box([a, y, a], [b, 16, b], '#beam', ud, fv)] + chords([a, a], [b, b], y)})
        write(m + name + '_connection.json', {**base, 'textures': {'particle': '#beam'},
                                              'elements': [box([b, y, a], [16, 16, b], '#beam', ud, fv)] + chords([b, a], [16, b], y)})
        # inventory: a post with beam stubs, like TFC's support item
        write(m + name + '_inventory.json', {**base, 'textures': {'particle': '#post'},
                                             'elements': [box([a, 0, a], [b, 16, b], '#post'),
                                                          box([b, y, a], [16, 16, b], '#beam', ud, fv),
                                                          box([0, y, a], [a, 16, b], '#beam', ud, fv)]})
    # stone joint between a round column drum and an arch stone springing from it (east side; rotated per side)
    write(m + 'arch_joint.json', {'parent': 'block/block', 'textures': {'particle': '#texture'},
                                  'elements': [box([14, 0, 1], [16, 16, 15])]})
    write(m + 'arch_joint_capital.json', {'parent': 'block/block', 'textures': {'particle': '#texture'},
                                          'elements': [box([14, 0, 1], [16, 11, 15])]})
    # steel bracket joining a truss shoe to a truss on its east side: under the top plate, and the strip past it
    write(m + 'truss_shoe_bracket.json', {'parent': 'block/block', 'textures': {'particle': '#texture'},
                                          'elements': [box([12, 4, 3], [15, 10, 13]), box([15, 4, 3], [16, 16, 13])]})
    write(m + 'column.json', {'parent': 'block/block', 'textures': {'particle': '#side'},
                              'elements': [{'from': [2, 0, 2], 'to': [14, 16, 14], 'faces': {
                                  'north': {'texture': '#side'}, 'east': {'texture': '#side'}, 'south': {'texture': '#side'},
                                  'west': {'texture': '#side'}, 'up': {'texture': '#end', 'cullface': 'up'},
                                  'down': {'texture': '#end', 'cullface': 'down'}}},
                                  box([1.5, 14, 1.5], [14.5, 16, 14.5], '#end')]})
    write(m + 'capital.json', {'parent': 'block/block', 'textures': {'particle': '#side'},
                               'elements': [box([2, 0, 2], [14, 8, 14], '#side'),
                                            box([1, 8, 1], [15, 11, 15], '#end'),
                                            box([0, 11, 0], [16, 16, 16], '#top')]})
    for d, y0 in enumerate([10, 7, 4, 0]):
        write(m + 'arch_%d.json' % d, {'parent': 'block/block', 'textures': {'particle': '#texture'},
                                       'elements': [box([0, y0, 0], [16, 16, 16])]})
    write(m + 'truss_shoe.json', {'parent': 'block/block', 'textures': {'particle': '#texture'},
                                  'elements': [box([4, 0, 4], [12, 10, 12]), box([1, 10, 1], [15, 16, 15])]})


def multipart(center, conn):
    return {'multipart': [
        {'apply': {'model': center}},
        {'when': {'north': 'true'}, 'apply': {'model': conn, 'y': 270}},
        {'when': {'east': 'true'}, 'apply': {'model': conn}},
        {'when': {'south': 'true'}, 'apply': {'model': conn, 'y': 90}},
        {'when': {'west': 'true'}, 'apply': {'model': conn, 'y': 180}},
    ]}


def cond(mod):
    # 1.20.1: addon recipes and loot live in the compat datapacks instead of carrying load conditions
    return {}


def prefix(mod):
    return '' if mod is None else 'resourcepacks/compat_%s/' % mod


def joint_multipart(base, joint):
    # the joint model is drawn on the east side; rotate it for the others (as the post connections are)
    return {'multipart': [{'apply': {'model': base}}] + [
        {'when': {side: 'true'}, 'apply': ({'model': joint, 'y': rot} if rot else {'model': joint})}
        for side, rot in [('east', 0), ('south', 90), ('west', 180), ('north', 270)]]}


def loot(block_path, item, mod=None):
    write(prefix(mod) + 'data/%s/loot_tables/blocks/%s.json' % (NS, block_path), {
        'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': item}],
                                              'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


def post_beam(post_path, beam_path, item_path, shape, post_tex, beam_tex, mod=None, chord_tex=None):
    t = 'assets/%s/' % NS
    extra = {'chord': chord_tex} if chord_tex else {}
    write(t + 'models/block/%s.json' % post_path, model('%s:block/template/%s_post' % (NS, shape), post=post_tex))
    write(t + 'models/block/%s.json' % beam_path, model('%s:block/template/%s_beam' % (NS, shape), beam=beam_tex, **extra))
    write(t + 'models/block/%s_connection.json' % beam_path, model('%s:block/template/%s_connection' % (NS, shape), beam=beam_tex, **extra))
    write(t + 'blockstates/%s.json' % post_path, multipart('%s:block/%s' % (NS, post_path), '%s:block/%s_connection' % (NS, beam_path)))
    write(t + 'blockstates/%s.json' % beam_path, multipart('%s:block/%s' % (NS, beam_path), '%s:block/%s_connection' % (NS, beam_path)))
    write(t + 'models/item/%s.json' % item_path, model('%s:block/template/%s_inventory' % (NS, shape), post=post_tex, beam=beam_tex, **extra))
    loot(post_path, '%s:%s' % (NS, item_path), mod)
    loot(beam_path, '%s:%s' % (NS, item_path), mod)


def recipe(path, data, mod=None):
    write(prefix(mod) + 'data/%s/recipes/%s.json' % (NS, path), data)


def shaped(pattern, key, result, count):
    return {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': pattern,
            'key': key, 'result': {'item': result, 'count': count}}


def anvil(ingredient_tag, result, count, rules, tier):
    return {'type': 'tfc:anvil', 'input': {'tag': ingredient_tag}, 'result': {'item': result, 'count': count},
            'rules': rules, 'tier': tier}


def main():
    parent_models()
    t = 'assets/%s/' % NS
    support = {k: [] for k in ['rubble_beam', 'timber_frame_beam', 'masonry_arch', 'masonry_capital',
                               'wrought_iron_girder', 'steel_truss', 'roman_concrete_vault']}
    axe, pick, all_supports = [], [], []

    for tex_ns, w, mod in [('tfc', w, None) for w in WOODS] + [(m, w, m) for m, w in COMPAT]:
        # the planed-wood "sheet" texture TFC and its addons use for their own supports, on posts and beams
        sheet = '%s:block/wood/sheet/%s' % (tex_ns, w)
        post_beam('wood/frame_post/' + w, 'wood/frame_beam/' + w, 'wood/timber_frame/' + w, 'frame', sheet, sheet, mod)
        key = 'timber_frame_beam' if mod is None else 'timber_frame_beam_' + mod
        support.setdefault(key, []).append('%s:wood/frame_beam/%s' % (NS, w))
        for p in ['wood/frame_post/', 'wood/frame_beam/']:
            bid = '%s:%s%s' % (NS, p, w)
            axe.append(bid if mod is None else {'id': bid, 'required': False})
        name = title(w)
        lang['block.%s.wood.frame_post.%s' % (NS, w)] = '%s Timber Frame Post' % name
        lang['block.%s.wood.frame_beam.%s' % (NS, w)] = '%s Timber Frame Beam' % name
        lang['item.%s.wood.timber_frame.%s' % (NS, w)] = '%s Timber Frame' % name
        L, R = {'item': '%s:wood/lumber/%s' % (tex_ns, w)}, {'tag': 'forge:rods/copper'}
        recipe('crafting/wood/timber_frame/' + w, shaped(['LRL', 'L L'], {'L': L, 'R': R}, '%s:wood/timber_frame/%s' % (NS, w), 4), mod)

    for r in ROCKS:
        # rubble supports: mortared loose rock
        raw = 'tfc:block/rock/cobble/%s' % r  # cobble, so a post stands out against the raw rock around it
        post_beam('rock/rubble_post/' + r, 'rock/rubble_beam/' + r, 'rock/rubble_support/' + r, 'frame', raw, raw)
        support['rubble_beam'].append('%s:rock/rubble_beam/%s' % (NS, r))
        pick += ['%s:rock/rubble_post/%s' % (NS, r), '%s:rock/rubble_beam/%s' % (NS, r)]
        lang['block.%s.rock.rubble_post.%s' % (NS, r)] = '%s Rubble Post' % title(r)
        lang['block.%s.rock.rubble_beam.%s' % (NS, r)] = '%s Rubble Beam' % title(r)
        lang['item.%s.rock.rubble_support.%s' % (NS, r)] = '%s Rubble Support' % title(r)
        recipe('crafting/rock/rubble_support/' + r, {
            'type': 'tfc:damage_inputs_shaped_crafting',
            'recipe': {'type': 'minecraft:crafting_shaped', 'pattern': ['ABA', 'CAC'],
                       'key': {'A': [{'item': 'tfc:rock/loose/' + r}, {'item': 'tfc:rock/mossy_loose/' + r}],
                               'B': {'tag': 'tfc:chisels'}, 'C': {'item': 'tfc:mortar'}},
                       'result': {'item': '%s:rock/rubble_support/%s' % (NS, r), 'count': 8}}})

        smooth = 'tfc:block/rock/smooth/%s' % r
        bricks = 'tfc:block/rock/bricks/%s' % r
        col, cap, arch = 'rock/column/' + r, 'rock/capital/' + r, 'rock/arch/' + r
        write(t + 'models/block/%s.json' % col, model('%s:block/template/column' % NS, side=smooth, end=bricks))
        write(t + 'models/block/%s.json' % cap, model('%s:block/template/capital' % NS, side=smooth, end=smooth, top=bricks))
        write(t + 'models/block/rock/arch_joint/%s.json' % r, model('%s:block/template/arch_joint' % NS, texture=bricks))
        write(t + 'models/block/rock/arch_joint/%s_capital.json' % r, model('%s:block/template/arch_joint_capital' % NS, texture=bricks))
        write(t + 'blockstates/%s.json' % col, joint_multipart('%s:block/%s' % (NS, col), '%s:block/rock/arch_joint/%s' % (NS, r)))
        write(t + 'blockstates/%s.json' % cap, joint_multipart('%s:block/%s' % (NS, cap), '%s:block/rock/arch_joint/%s_capital' % (NS, r)))
        for d in range(4):
            write(t + 'models/block/%s_%d.json' % (arch, d), model('%s:block/template/arch_%d' % (NS, d), texture=bricks))
        write(t + 'blockstates/%s.json' % arch, {'variants': {
            'axis=%s,depth=%d' % (a, d): ({'model': '%s:block/%s_%d' % (NS, arch, d), 'y': 90} if a == 'z'
                                          else {'model': '%s:block/%s_%d' % (NS, arch, d)})
            for a in ['x', 'z'] for d in range(4)}})
        write(t + 'models/item/%s.json' % col, {'parent': '%s:block/%s' % (NS, col)})
        write(t + 'models/item/%s.json' % cap, {'parent': '%s:block/%s' % (NS, cap)})
        write(t + 'models/item/rock/arch_stones/%s.json' % r, {'parent': '%s:block/%s_2' % (NS, arch)})
        loot(col, '%s:%s' % (NS, col))
        loot(cap, '%s:%s' % (NS, cap))
        loot(arch, '%s:rock/arch_stones/%s' % (NS, r))
        support['masonry_arch'].append('%s:%s' % (NS, arch))
        support['masonry_capital'].append('%s:%s' % (NS, cap))
        pick += ['%s:%s' % (NS, x) for x in [col, cap, arch]]
        name = title(r)
        lang['block.%s.rock.column.%s' % (NS, r)] = '%s Column Drum' % name
        lang['block.%s.rock.capital.%s' % (NS, r)] = '%s Capital' % name
        lang['block.%s.rock.arch.%s' % (NS, r)] = '%s Arch' % name
        lang['item.%s.rock.arch_stones.%s' % (NS, r)] = '%s Arch Stones' % name
        B, M = {'item': 'tfc:brick/' + r}, {'item': 'tfc:mortar'}
        recipe('crafting/rock/column/' + r, shaped(['BMB', 'BMB'], {'B': B, 'M': M}, '%s:%s' % (NS, col), 2))
        recipe('crafting/rock/capital/' + r, shaped(['BBB', 'MCM'], {'B': B, 'M': M, 'C': {'item': '%s:%s' % (NS, col)}}, '%s:%s' % (NS, cap), 1))
        recipe('crafting/rock/arch_stones/' + r, shaped(['BMB', 'B B'], {'B': B, 'M': M}, '%s:rock/arch_stones/%s' % (NS, r), 3))

    # metal kinds
    post_beam('wrought_iron_post', 'wrought_iron_girder', 'wrought_iron_girder', 'girder',
              '%s:block/wrought_iron_post' % NS, '%s:block/wrought_iron_girder' % NS)
    post_beam('steel_post', 'steel_truss', 'steel_truss', 'truss', '%s:block/steel_post' % NS, '%s:block/steel_truss' % NS,
              chord_tex='%s:block/steel_truss_chord' % NS)
    write(t + 'models/block/steel_truss_shoe.json', model('%s:block/template/truss_shoe' % NS, texture='%s:block/steel_truss_shoe' % NS))
    write(t + 'models/block/steel_truss_shoe_bracket.json', model('%s:block/template/truss_shoe_bracket' % NS, texture='%s:block/steel_truss_shoe' % NS))
    write(t + 'blockstates/steel_truss_shoe.json', joint_multipart('%s:block/steel_truss_shoe' % NS, '%s:block/steel_truss_shoe_bracket' % NS))
    write(t + 'models/item/steel_truss_shoe.json', {'parent': '%s:block/steel_truss_shoe' % NS})
    loot('steel_truss_shoe', '%s:steel_truss_shoe' % NS)
    support['wrought_iron_girder'].append('%s:wrought_iron_girder' % NS)
    support['steel_truss'].append('%s:steel_truss' % NS)
    pick += ['%s:%s' % (NS, x) for x in ['wrought_iron_post', 'wrought_iron_girder', 'steel_post', 'steel_truss',
                                         'steel_truss_shoe', 'roman_concrete_vault']]
    recipe('anvil/wrought_iron_girder', anvil('forge:double_sheets/wrought_iron', '%s:wrought_iron_girder' % NS, 2,
                                              ['hit_last', 'bend_second_last', 'punch_not_last'], 3))
    recipe('anvil/steel_truss', anvil('forge:double_sheets/steel', '%s:steel_truss' % NS, 2, ['hit_last', 'bend_not_last', 'draw_not_last'], 4))
    recipe('anvil/steel_truss_shoe', anvil('forge:double_ingots/steel', '%s:steel_truss_shoe' % NS, 1,
                                           ['hit_last', 'upset_not_last', 'punch_not_last'], 4))

    # Roman concrete
    # formwork: an open board mould (floor and four 2 px walls); the concrete inside rises in eighths
    walls = [box([0, 0, 0], [16, 1, 16], '#boards'),
             box([0, 1, 0], [16, 16, 2], '#boards'), box([0, 1, 14], [16, 16, 16], '#boards'),
             box([0, 1, 2], [2, 16, 14], '#boards'), box([14, 1, 2], [16, 16, 14], '#boards')]
    for lvl in range(9):
        elements = list(walls)
        if lvl:
            top = 1 + 15 * lvl / 8
            elements.append(box([2, 1, 2], [14, top, 14], '#concrete'))
        write(t + 'models/block/formwork/level_%d.json' % lvl, {
            'parent': 'block/block', 'textures': {'particle': '%s:block/formwork_side' % NS,
                                                   'boards': '%s:block/formwork_side' % NS,
                                                   'concrete': '%s:block/wet_concrete' % NS},
            'elements': elements})
    write(t + 'blockstates/formwork.json', {'variants': {
        'level=%d' % lvl: {'model': '%s:block/formwork/level_%d' % (NS, lvl)} for lvl in range(9)}})
    write(t + 'models/item/formwork.json', {'parent': '%s:block/formwork/level_0' % NS})
    loot('formwork', '%s:formwork' % NS)
    axe.append('%s:formwork' % NS)
    write(t + 'models/block/roman_concrete_vault.json', model('block/cube_all', all='%s:block/roman_concrete_vault' % NS))
    write(t + 'blockstates/roman_concrete_vault.json', {'variants': {'': {'model': '%s:block/roman_concrete_vault' % NS}}})
    write(t + 'models/item/roman_concrete_vault.json', {'parent': '%s:block/roman_concrete_vault' % NS})
    write('data/%s/loot_tables/blocks/roman_concrete_vault.json' % NS, {'type': 'minecraft:block', 'pools': []})
    support['roman_concrete_vault'].append('%s:roman_concrete_vault' % NS)
    write(t + 'models/block/fluid/roman_concrete.json', {'textures': {'particle': '%s:block/roman_concrete_still' % NS}})
    write(t + 'blockstates/fluid/roman_concrete.json', {'variants': {'': {'model': '%s:block/fluid/roman_concrete' % NS}}})
    write(t + 'models/item/concrete_mix.json', model('item/generated', layer0='%s:item/concrete_mix' % NS))
    write(t + 'models/item/roman_concrete_bucket.json', model('item/generated', layer0='%s:item/roman_concrete_bucket' % NS))
    recipe('crafting/formwork', shaped(['LLL', 'S S'], {'L': {'tag': 'tfc:lumber'}, 'S': {'tag': 'forge:rods/wooden'}}, '%s:formwork' % NS, 2))
    recipe('crafting/concrete_mix', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [
        {'item': 'tfc:mortar'}, {'item': 'tfc:powder/lime'}, {'tag': '%s:pozzolana' % NS}, {'tag': 'forge:sand'}],
        'result': {'item': '%s:concrete_mix' % NS, 'count': 2}})
    recipe('barrel/roman_concrete', {'type': 'tfc:barrel_instant',
                                     'input_item': {'ingredient': {'item': '%s:concrete_mix' % NS}, 'count': 1},
                                     'input_fluid': {'ingredient': 'minecraft:water', 'amount': 250},
                                     'output_fluid': {'fluid': '%s:roman_concrete' % NS, 'amount': 250}})

    # TFC support data: reach of each supporting block (TFC's own format and loader)
    reach = {'rubble_beam': (2, 2, 4), 'timber_frame_beam': (2, 2, 5), 'masonry_arch': (3, 2, 5),
             'masonry_capital': (4, 2, 3), 'wrought_iron_girder': (2, 2, 6), 'steel_truss': (3, 3, 8),
             'roman_concrete_vault': (4, 2, 6)}
    for name, blocks in support.items():
        mod = 'afc' if name.endswith('_afc') else ('beneath' if name.endswith('_beneath') else None)
        base = name[:-len('_' + mod)] if mod else name
        up, down, hor = reach[base]
        # TFC's support loader ignores neoforge:conditions, so addon woods go in a built-in datapack that
        # FirmaFulcra enables only when that addon is installed (resourcepacks/compat_<mod>)
        prefix = '' if mod is None else 'resourcepacks/compat_%s/' % mod
        write(prefix + 'data/%s/tfc/supports/%s.json' % (NS, name), {'ingredient': blocks, 'support_up': up,
                                                                    'support_down': down, 'support_horizontal': hor})
        if mod:
            write('resourcepacks/compat_%s/pack.mcmeta' % mod, {'pack': {'pack_format': 15,
                  'description': 'Firma Fulcra support data for %s woods' % mod}})
        all_supports += blocks if mod is None else [{'id': b, 'required': False} for b in blocks]

    # support kind data: building numbers
    kinds = {'rubble': {'post_height': 3, 'span': 5}, 'timber_frame': {'post_height': 4, 'span': 5}, 'masonry_arch': {'post_height': 5, 'span': 7},
             'masonry_column': {'post_height': 8}, 'wrought_iron_girder': {'post_height': 4, 'span': 9},
             'steel_truss': {'post_height': 6, 'span': 9, 'span_with_shoes': 13},
             'roman_concrete': {'cure_ticks': 24000}}
    for k, v in kinds.items():
        write('data/%s/%s/support_kind/%s.json' % (NS, NS, k), v)

    # tags
    write('data/minecraft/tags/blocks/mineable/axe.json', {'values': axe})
    write('data/minecraft/tags/blocks/mineable/pickaxe.json', {'values': pick})
    write('data/%s/tags/blocks/supports.json' % NS, {'values': all_supports})
    write('data/%s/tags/items/pozzolana.json' % NS, {'values': ['tfc:powder/wood_ash']})
    write('data/%s/tags/fluids/roman_concrete.json' % NS, {'values': ['%s:roman_concrete' % NS]})
    # TFC 3.2's self test wants fluid blocks to be replaceable
    write('data/minecraft/tags/blocks/replaceable.json', {'replace': False, 'values': ['%s:fluid/roman_concrete' % NS]})
    for tag in ['usable_in_barrel', 'usable_in_wooden_bucket', 'usable_in_red_steel_bucket', 'usable_in_blue_steel_bucket']:
        write('data/tfc/tags/fluids/%s.json' % tag, {'replace': False, 'values': ['%s:roman_concrete' % NS]})

    with open(os.path.join(os.path.dirname(__file__), 'lang_static.json'), encoding='utf-8') as f:
        lang.update(json.load(f))
    write('assets/%s/lang/en_us.json' % NS, dict(sorted(lang.items())))
    print('done:', len(lang), 'lang keys')


if __name__ == '__main__':
    main()
