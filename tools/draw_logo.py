"""Draws the Firma Fulcra logo: original 80x80 pixel art (a stone arch on two piers holding up a dark rock
ceiling, with a riveted girder above it), scaled 5x with nearest neighbour to 400x400.
Run: python tools/draw_logo.py <out.png> [<mod logo out.png>]
"""
import random
import sys

from PIL import Image

S = 80
img = Image.new('RGB', (S, S))
rnd = random.Random(22)


def px(x, y, c):
    if 0 <= x < S and 0 <= y < S:
        img.putpixel((x, y), c)


def shade(c, d):
    return tuple(max(0, min(255, v + d)) for v in c)


def rect(x0, y0, x1, y1, c, n=0):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px(x, y, shade(c, rnd.randint(-n, n)) if n else c)


ROCK = (74, 66, 70)
STONE = (196, 178, 150)
IRON = (92, 94, 104)
SKY = (34, 30, 38)

# background: dark mine rock with a warm lit opening below the arch
rect(0, 0, S, S, ROCK, 8)
for y in range(S):
    for x in range(S):
        if (x // 8 + y // 6) % 3 == 0 and rnd.random() < 0.08:
            px(x, y, shade(ROCK, -18))
# opening (cavity) under the arch
rect(16, 34, 64, 72, (40, 34, 36), 3)
for y in range(34, 72):
    for x in range(16, 64):
        glow = max(0, 30 - abs(x - 40)) // 3 + max(0, y - 52) // 3
        px(x, y, shade((40, 34, 36), glow))

# girder across the top
rect(4, 14, 76, 22, IRON, 4)
rect(4, 14, 76, 15, shade(IRON, 40))
rect(4, 21, 76, 22, shade(IRON, -40))
for x in range(7, 76, 6):
    px(x, 17, shade(IRON, 60))
    px(x + 1, 18, shade(IRON, -50))

# piers
for x0 in (10, 60):
    rect(x0, 30, x0 + 10, 72, STONE, 6)
    for y in range(30, 72, 7):
        rect(x0, y, x0 + 10, y + 1, shade(STONE, -40))
    rect(x0, 30, x0 + 1, 72, shade(STONE, 25))
    rect(x0 + 9, 30, x0 + 10, 72, shade(STONE, -35))
    rect(x0 - 2, 26, x0 + 12, 30, shade(STONE, 12), 4)
    rect(x0 - 2, 29, x0 + 12, 30, shade(STONE, -40))

# arch: voussoirs following a semicircle between the piers
cx, cy, r_out, r_in = 40, 44, 26, 18
for y in range(18, 46):
    for x in range(14, 67):
        d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if r_in <= d <= r_out and y <= cy:
            ang = (x - cx) / max(1, d)
            seg = int((ang + 1) * 6)
            c = shade(STONE, (seg % 2) * 10 - 5 + rnd.randint(-5, 5))
            if abs(d - r_in) < 1 or abs(d - r_out) < 1:
                c = shade(STONE, -38)
            px(x, y, c)
# joints between voussoirs
import math
for k in range(1, 12):
    a = math.pi * k / 12
    for t in range(r_in, r_out + 1):
        px(int(cx - math.cos(a) * t), int(cy - math.sin(a) * t), shade(STONE, -45))
# keystone
rect(37, 16, 44, 27, shade(STONE, 18), 4)
rect(37, 16, 38, 27, shade(STONE, -40))
rect(43, 16, 44, 27, shade(STONE, -40))

# floor
rect(0, 72, S, S, (98, 90, 84), 6)
rect(0, 72, S, 73, (60, 54, 52))

# frame
for i in range(S):
    for t in range(2):
        px(i, t, (28, 24, 28)); px(i, S - 1 - t, (28, 24, 28))
        px(t, i, (28, 24, 28)); px(S - 1 - t, i, (28, 24, 28))

big = img.resize((400, 400), Image.NEAREST)
big.save(sys.argv[1])
if len(sys.argv) > 2:
    img.resize((160, 160), Image.NEAREST).save(sys.argv[2])
print('logo written')
