"""Writes Firma Fulcra's chapter in TFC's own field guide (a Patchouli book that loads from resource packs, so
an addon adds pages by placing files under assets/tfc/patchouli_books/field_guide/). The diagrams use TFC's
"tfc:multimultiblock" page type, the same one TFC's own support beam page uses.
Run from the repo root: python tools/generate_guide.py
"""
import json
import os

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'tfc', 'patchouli_books',
                    'field_guide', 'en_us')
NS = 'firmafulcra'
CAT = 'tfc:firmafulcra'


def write(path, data):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


def entry(name, title, icon, sortnum, pages):
    write('entries/firmafulcra/%s.json' % name, {'name': title, 'category': CAT, 'icon': icon, 'sortnum': sortnum,
                                                  'read_by_default': True, 'pages': pages})


def text(t, title=None):
    p = {'type': 'patchouli:text', 'text': t}
    if title:
        p['title'] = title
    return p


def crafting(recipe, t, title=None):
    p = {'type': 'patchouli:crafting', 'recipe': recipe, 'text': t}
    if title:
        p['title'] = title
    return p


def diagram(t, *multiblocks):
    return {'type': 'tfc:multimultiblock', 'text': t, 'multiblocks': list(multiblocks)}


def mb(layers, mapping):
    # TFC's multiblock pages run each pattern row north to south, so spans in a row use north/south states
    return {'pattern': [[row] for row in layers], 'mapping': mapping}


ROCK = 'tfc:rock/raw/andesite'


def main():
    write('categories/firmafulcra.json', {
        'name': 'Mine Supports',
        'description': 'Supports stronger than the timber beam: timber frames, masonry arches and columns, iron girders, steel trusses and Roman concrete. Each one holds up a different area of rock and builds in its own way.',
        'icon': '%s:steel_truss' % NS, 'sortnum': 8})

    entry('overview', 'Beyond the Timber Beam', '%s:wood/timber_frame/oak' % NS, 0, [
        text('A $(l:core_mechanics/support_beams)Support Beam$() holds the rock in a $(bold)9 x 5 x 9$() area, its posts stand $(bold)3$() high and its beams span $(bold)5$() blocks. Deeper mines and bigger halls need more.$(br2)Each support on the next pages is listed in the same support data as the timber beam, so collapses respect it in exactly the same way.', 'Mine Supports'),
        text('$(li)$(thing)Rubble Support$(): posts 3, span 5, holds 2 up, 2 down, 4 around.$(li)$(thing)Timber Frame$(): posts 4, span 5, holds 2 up, 2 down, 5 around.$(li)$(thing)Masonry Arch$(): piers 5, span 7, holds 3 up, 2 down, 5 around.$(li)$(thing)Masonry Column$(): 8 high, the capital holds 4 up, 2 down, 3 around.$(li)$(thing)Wrought Iron Girder$(): posts 4, span 9, holds 2/2/6.$(li)$(thing)Steel Truss$(): posts 6, span 9 or 13, holds 3/3/8.$(li)$(thing)Roman Concrete$(): no posts, holds 4/2/6.', 'At a Glance'),
        text('Every spanning support is placed like a timber beam. Use it on top of a block to raise its posts. Use it on the $(thing)side$() of a post to fill the gap to the next post in line, if that post is close enough. A span costs one item per block it fills.$(br2)Timber burns. Stone, iron and concrete do not, and neither do timber frames of $(thing)Crimson$() or $(thing)Warped$() wood from Beneath.', 'Building'),
    ])

    rub = '%s:rock/rubble_post/granite' % NS
    entry('rubble', 'Rubble Supports', '%s:rock/rubble_support/granite' % NS, 1, [
        crafting('%s:crafting/rock/rubble_support/granite' % NS, 'Loose rocks of one kind, a $(thing)Chisel$() and $(thing)Mortar$() make eight. Posts stand up to $(bold)3$() high and a beam spans up to $(bold)5$() blocks.', 'Rubble Supports'),
        diagram('Rubble posts and a beam. They hold 2 up, 2 down and 4 around, like a timber beam, and they do not burn.',
                mb(['TBBBBBQ', 'P     P', 'P     P', 'GGG0GGG'],
                   {'P': rub, 'T': rub + '[south=true]', 'Q': rub + '[north=true]',
                    'B': '%s:rock/rubble_beam/granite[north=true,south=true]' % NS, 'G': ROCK, '0': ROCK})),
    ])

    oak_post = '%s:wood/frame_post/oak' % NS
    oak_beam = '%s:wood/frame_beam/oak[north=true,south=true]' % NS
    entry('timber_frame', 'Timber Frame', '%s:wood/timber_frame/oak' % NS, 2, [
        crafting('%s:crafting/wood/timber_frame/oak' % NS, 'Lumber held together with $(thing)Copper Rods$(). Posts stand up to $(bold)4$() high and a beam spans up to $(bold)5$() blocks.', 'Timber Frame'),
        diagram('A frame: two posts and a beam.',
                mb(['TBBBBBQ', 'P     P', 'P     P', 'P     P', 'GGG0GGG'],
                   {'P': oak_post, 'T': oak_post + '[south=true]', 'Q': oak_post + '[north=true]', 'B': oak_beam,
                    'G': ROCK, '0': ROCK})),
    ])

    col = '%s:rock/column/granite' % NS
    arch = '%s:rock/arch/granite' % NS

    def stone(d):
        return '%s[axis=z,depth=%d]' % (arch, d)

    entry('masonry', 'Masonry Arches and Columns', '%s:rock/capital/granite' % NS, 3, [
        crafting('%s:crafting/rock/column/granite' % NS, 'Column drums are made from bricks and $(thing)Mortar$(). Stack them one at a time, up to $(bold)8$() high.', 'Column Drums'),
        crafting('%s:crafting/rock/capital/granite' % NS, 'A $(thing)Capital$() crowns a column. Only the capital supports, but it reaches $(bold)4$() blocks up, good for tall chambers and stopes.', 'Capital'),
        diagram('A column with its capital.',
                mb(['C', 'D', 'D', 'D', 'D', '0'], {'C': '%s:rock/capital/granite' % NS, 'D': col, '0': ROCK})),
        crafting('%s:crafting/rock/arch_stones/granite' % NS, 'Use $(thing)Arch Stones$() on the side of a column or capital to build a whole arch to the next pier in line, up to $(bold)7$() blocks away. Piers may be $(bold)5$() high.', 'Arch Stones'),
        diagram('An arch between two piers. It holds 3 up, 2 down and 5 around.',
                mb(['D3218123D', 'D       D', 'D       D', 'GGGG0GGGG'],
                   {'D': col, '3': stone(3), '2': stone(2), '1': stone(1), '8': stone(0), 'G': ROCK, '0': ROCK})),
        text('An arch must stay closed. If a stone or a pier is taken out, the whole arch falls as loose bricks and the rock above it is no longer held. Never mine out a pier under a working arch.', 'Keep It Closed'),
    ])

    iron_post = '%s:wrought_iron_post' % NS
    entry('wrought_iron_girder', 'Wrought Iron Girder', '%s:wrought_iron_girder' % NS, 4, [
        {'type': 'tfc:anvil_recipe', 'recipe': '%s:anvil/wrought_iron_girder' % NS,
         'text': 'Two girders are worked from a $(thing)Double Wrought Iron Sheet$() on an anvil.'},
        text('Iron posts stand up to $(bold)4$() high, and a girder spans up to $(bold)9$() blocks between them. It holds 2 up, 2 down and $(bold)6$() around, enough for a wide gallery.', 'Girders'),
        diagram('A girder spanning 9 blocks.',
                mb(['TGGGGGGGGGQ', 'P         P', 'P         P', 'P         P', 'RRRRR0RRRRR'],
                   {'P': iron_post, 'T': iron_post + '[south=true]', 'Q': iron_post + '[north=true]',
                    'G': '%s:wrought_iron_girder[north=true,south=true]' % NS, 'R': ROCK, '0': ROCK})),
    ])

    steel_post = '%s:steel_post' % NS
    shoe = '%s:steel_truss_shoe' % NS
    entry('steel_truss', 'Steel Truss', '%s:steel_truss' % NS, 5, [
        {'type': 'tfc:anvil_recipe', 'recipe': '%s:anvil/steel_truss' % NS,
         'text': 'Two truss pieces are worked from a $(thing)Double Steel Sheet$().'},
        {'type': 'tfc:anvil_recipe', 'recipe': '%s:anvil/steel_truss_shoe' % NS,
         'text': 'A $(thing)Truss Shoe$() is forged from a $(thing)Double Steel Ingot$() and set on top of a steel post.'},
        text('Steel posts stand up to $(bold)6$() high. A truss spans $(bold)9$() blocks from post to post, or $(bold)13$() when it rests on a truss shoe at both ends.$(br2)It holds 3 up, 3 down and $(bold)8$() around: a single truss keeps a hall 29 blocks wide standing.', 'Trusses'),
        diagram('A long truss on two shoes.',
                mb(['STTTTTTTTTTTTTS', 'P             P', 'P             P', 'P             P', 'RRRRRRR0RRRRRRR'],
                   {'S': shoe, 'P': steel_post, 'T': '%s:steel_truss[north=true,south=true]' % NS, 'R': ROCK, '0': ROCK})),
    ])

    entry('roman_concrete', 'Roman Concrete', '%s:roman_concrete_vault' % NS, 6, [
        crafting('%s:crafting/concrete_mix' % NS, '$(thing)Opus caementicium$(). Mortar, lime, sand and a pozzolana such as $(thing)Wood Ash$() make the dry mix.', 'Concrete Mix'),
        {'type': 'tfc:instant_barrel_recipe', 'recipe': '%s:barrel/roman_concrete' % NS,
         'text': 'Stir the mix into a barrel of water: each mix makes 250 mB of $(thing)Roman Concrete$(). Carry it in a bucket.'},
        crafting('%s:crafting/formwork' % NS, 'Pour a full bucket into $(thing)Formwork$(). The wet concrete then needs a day to cure, even while you are away.', 'Formwork'),
        diagram('Formwork filled with concrete, and the cured vault.',
                mb(['FFF', 'F0F', 'FFF'], {'F': '%s:formwork[filled=true]' % NS, '0': '%s:formwork[filled=true]' % NS}),
                mb(['VVV', 'V0V', 'VVV'], {'V': '%s:roman_concrete_vault' % NS, '0': '%s:roman_concrete_vault' % NS})),
        text('Cured, the formwork comes loose and the block becomes a $(thing)Roman Concrete Vault$(). A vault needs no posts at all and holds 4 up, 2 down and 6 around.$(br2)A vault cannot be taken down and used again: breaking it leaves nothing.', 'The Vault'),
    ])
    print('guide written')


if __name__ == '__main__':
    main()
