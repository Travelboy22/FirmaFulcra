"""Draws Firma Fulcra's own 16x16 textures (metal, formwork, concrete) with a fixed random seed, so the output
is the same on every run. Wood and stone parts use TFC's textures by reference and need nothing here.
Run from the repo root: python tools/generate_textures.py   (needs Pillow)
"""
import os
import random

from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'firmafulcra', 'textures')


def save(img, path):
    full = os.path.join(ROOT, path + '.png')
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def noise(base, spread, seed, size=16):
    rnd = random.Random(seed)
    img = Image.new('RGBA', (size, size))
    for y in range(size):
        for x in range(size):
            d = rnd.randint(-spread, spread)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (255,))
    return img


def shade(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)


def rivet(img, x, y, metal):
    img.putpixel((x, y), shade(metal, 45))
    img.putpixel((x + 1, y + 1), shade(metal, -45))


IRON = (88, 86, 90)       # wrought iron: dark, slightly warm grey
STEEL = (132, 140, 150)   # steel: lighter, cool blue grey


def wrought_iron():
    # post: a riveted iron column with darker corner angles
    img = noise(IRON, 6, 1)
    for y in range(16):
        for x in (0, 1, 14, 15):
            img.putpixel((x, y), shade(IRON, -22 if x in (0, 15) else -10))
    for y in (2, 7, 12):
        rivet(img, 3, y, IRON)
        rivet(img, 11, y, IRON)
    save(img, 'block/wrought_iron_post')
    # girder: I-beam seen from the side, flanges top and bottom, riveted web plate
    img = noise(IRON, 5, 2)
    for x in range(16):
        for y in (0, 1, 2):
            img.putpixel((x, y), shade(IRON, 18 if y == 0 else 4))
        for y in (13, 14, 15):
            img.putpixel((x, y), shade(IRON, -6 if y < 15 else -26))
        img.putpixel((x, 3), shade(IRON, -30))
        img.putpixel((x, 12), shade(IRON, -18))
    for x in (1, 5, 9, 13):
        rivet(img, x, 1, IRON)
        rivet(img, x, 13, IRON)
    for y in range(4, 12):
        img.putpixel((7, y), shade(IRON, -12))
    save(img, 'block/wrought_iron_girder')


def steel():
    img = noise(STEEL, 5, 3)
    for y in range(16):
        img.putpixel((0, y), shade(STEEL, -30))
        img.putpixel((15, y), shade(STEEL, -30))
        img.putpixel((1, y), shade(STEEL, 20))
        img.putpixel((7, y), shade(STEEL, -12))
        img.putpixel((8, y), shade(STEEL, 12))
    for y in (1, 14):
        rivet(img, 3, y, STEEL)
        rivet(img, 11, y, STEEL)
    save(img, 'block/steel_post')
    # truss side: a closed frame (2 px chords top and bottom, 2 px posts left and right, so every edge and corner is
    # solid steel) with a 2 px X running corner to corner; only the four triangles between are see-through
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    base = noise(STEEL, 5, 4)

    def put(x, y, d=0):
        img.putpixel((x, y), shade(base.getpixel((x, y)), d))

    for i in range(16):
        put(i, i, 8)
        put(15 - i, i, 8)
        if i < 15:
            put(i + 1, i, -10)
            put(14 - i, i, -10)
    for i in range(16):
        for t in (0, 1):
            put(i, t, 18 if t == 0 else 4)        # top chord
            put(i, 15 - t, -26 if t == 0 else -8)  # bottom chord
            put(t, i, -6 if t == 0 else 6)         # left post
            put(15 - t, i, -18 if t == 0 else -4)  # right post
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        rivet(img, x, y, STEEL)
    save(img, 'block/steel_truss')
    # truss top and bottom: the solid chords seen from above or below, with a seam down the middle
    img = noise(STEEL, 4, 15)
    for i in range(16):
        img.putpixel((7, i), shade(STEEL, -22))
        img.putpixel((8, i), shade(STEEL, 10))
        img.putpixel((0, i), shade(STEEL, -26))
        img.putpixel((15, i), shade(STEEL, -26))
    for y in (2, 7, 12):
        rivet(img, 3, y, STEEL)
        rivet(img, 11, y, STEEL)
    save(img, 'block/steel_truss_chord')
    img = noise(STEEL, 4, 5)
    for x in range(16):
        img.putpixel((x, 0), shade(STEEL, 25))
        img.putpixel((x, 15), shade(STEEL, -30))
    for x, y in ((2, 3), (12, 3), (2, 11), (12, 11)):
        rivet(img, x, y, STEEL)
    save(img, 'block/steel_truss_shoe')


WOOD = (139, 101, 62)
CONCRETE = (186, 178, 162)


def formwork():
    # side: horizontal rough boards with nail heads, the look of wooden centring
    img = noise(WOOD, 7, 6)
    for y in range(16):
        if y % 4 == 3:
            for x in range(16):
                img.putpixel((x, y), shade(WOOD, -40))
    for y in (1, 5, 9, 13):
        for x in (2, 13):
            img.putpixel((x, y), (70, 66, 64, 255))
    for y in range(16):
        img.putpixel((0, y), shade(WOOD, -25))
        img.putpixel((15, y), shade(WOOD, -25))
    save(img, 'block/formwork_side')
    # top: a board rim around the empty mould
    img = noise((52, 40, 30), 4, 7)
    rim = noise(WOOD, 7, 8)
    for y in range(16):
        for x in range(16):
            if x < 2 or x > 13 or y < 2 or y > 13:
                img.putpixel((x, y), rim.getpixel((x, y)))
    for i in range(16):
        img.putpixel((i, 2), shade(WOOD, -45))
        img.putpixel((2, i), shade(WOOD, -45)) if 2 <= i <= 13 else None
    save(img, 'block/formwork_top')
    # wet concrete poured in the mould
    img = noise((118, 114, 108), 8, 9)
    rnd = random.Random(10)
    for _ in range(14):
        img.putpixel((rnd.randint(0, 15), rnd.randint(0, 15)), (150, 146, 140, 255))
    rim = noise(WOOD, 7, 8)
    for y in range(16):
        for x in range(16):
            if x < 1 or x > 14 or y < 1 or y > 14:
                img.putpixel((x, y), rim.getpixel((x, y)))
    save(img, 'block/wet_concrete')


def concrete():
    # cured opus caementicium: warm grey lime matrix with pebbles and broken tile in it
    img = noise(CONCRETE, 7, 11)
    rnd = random.Random(12)
    for _ in range(12):
        x, y = rnd.randint(0, 14), rnd.randint(0, 14)
        c = rnd.choice([(128, 122, 112), (152, 144, 132), (166, 112, 82), (104, 100, 96)])
        img.putpixel((x, y), c + (255,))
        img.putpixel((x + 1, y), shade(c, -15))
        if rnd.random() < 0.5:
            img.putpixel((x, y + 1), shade(c, -25))
    for x in range(16):
        img.putpixel((x, 7), shade(img.getpixel((x, 7)), -14))
    save(img, 'block/roman_concrete_vault')
    still = noise((128, 122, 114), 9, 13)
    save(still, 'block/roman_concrete_still')
    flow = noise((122, 116, 108), 12, 14, 32).resize((16, 16))
    save(flow, 'block/roman_concrete_flow')


def items():
    # concrete mix: a small heap of grey powder with darker grit
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    rnd = random.Random(15)
    rows = {9: (6, 9), 10: (5, 10), 11: (4, 11), 12: (3, 12), 13: (2, 13), 14: (2, 13)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = (168, 162, 150) if y < 12 else (150, 144, 132)
            img.putpixel((x, y), shade(c, rnd.randint(-12, 12)))
    for _ in range(8):
        y = rnd.randint(10, 14)
        a, b = rows[y]
        img.putpixel((rnd.randint(a, b), y), (96, 92, 88, 255))
    for x in range(6, 10):
        img.putpixel((x, 8), (184, 178, 166, 255))
    save(img, 'item/concrete_mix')
    # bucket of concrete: an iron pail drawn from scratch, grey concrete at the top
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    pail = (120, 118, 120)
    for y in range(5, 15):
        inset = (y - 5) // 4
        for x in range(3 + inset, 13 - inset):
            d = -30 if x in (3 + inset, 12 - inset) else (10 if x == 4 + inset else 0)
            img.putpixel((x, y), shade(pail, d - (8 if y == 14 else 0)))
    for x in range(3, 13):
        img.putpixel((x, 5), shade(pail, 30))
        img.putpixel((x, 6), (140, 134, 124, 255) if 3 < x < 12 else shade(pail, -30))
        img.putpixel((x, 7), (124, 118, 110, 255) if 3 < x < 12 else shade(pail, -30))
    for x in range(4, 12):
        img.putpixel((x, 10), shade(pail, -18))
    for x, y in ((3, 4), (4, 3), (5, 2), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (11, 3), (12, 4)):
        img.putpixel((x, y), (70, 70, 74, 255))
    save(img, 'item/roman_concrete_bucket')


if __name__ == '__main__':
    wrought_iron()
    steel()
    formwork()
    concrete()
    items()
    print('textures written')
