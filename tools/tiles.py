"""Bake the original 32px Freq Wars tiles. Run with Python 3 and Pillow."""
from pathlib import Path
from random import Random
from math import cos, sin, tau
from PIL import Image, ImageDraw

assets = Path(__file__).resolve().parents[1] / 'assets'
tiles = {}
rng = Random(71)
ink, deep, steel, light, white = '#0e131c', '#27303f', '#556478', '#91a1aa', '#dde6de'
amber, rust, gold = '#ffad41', '#a54c26', '#ffe197'
cyan, teal, red = '#6afcef', '#218798', '#fe5153'


def start(name):
    global draw
    tiles[name] = Image.new('RGBA', (32, 32))
    draw = ImageDraw.Draw(tiles[name])


def box(x, y, w, h, c):
    draw.rectangle((x, y, x+w-1, y+h-1), c)


def line(c, *points, width=1):
    draw.line(points, c, width)


def disc(x, y, r, c):
    draw.ellipse((x-r, y-r, x+r, y+r), c)


def plate(x, y, w, h, c, bevel=2):
    a, b, d = x+w-1, y+h-1, bevel
    draw.polygon([(x+d,y),(a-d,y),(a,y+d),(a,b-d),(a-d,b),(x+d,b),(x,b-d),(x,y+d)], c)


def radial(angle, r):
    return round(15.5+r*cos(angle)), round(15.5+r*sin(angle))


# Slight variations of foundry paving, including access panels and drainage grilles.
for i in range(16):
    start(f'floor{i}')
    box(0, 0, 32, 32, '#222733')
    base = rng.randrange(44, 50)
    for _ in range(95):
        v = base+rng.randint(-4, 4)
        box(rng.randrange(31), rng.randrange(31), rng.randint(1, 7), rng.randint(1, 4), (v,v+5,v+15))
        if _ == 0:
            box(0, 0, 31, 31, (v,v+5,v+15))
    line('#404551', 0,30, 0,0, 30,0)
    for x in (2,28):
        for y in (2,28):
            box(x,y,2,2,'#242834')
            box(x,y+2,2,1,'#404651')
    if i == 0:
        plate(6,9,19,13,'#414652')
        plate(6,8,19,13,'#242933')
        for x in range(9,24,3):
            box(x,10,1,9,'#414652')
    if i == 1:
        line('#212631', 30,16, 22,16, 17,21, 17,30)
        box(21,20,3,3,'#655240')

# Bits mark exposed N, E, S, W cliff edges.
for mask in range(16):
    start(f'cliff{mask}')
    box(0,0,32,32,'#514b50')
    for _ in range(21):
        x,y = rng.randrange(-6,30),rng.randrange(-4,29)
        w,h = rng.randint(6,17),rng.randint(6,12)
        plate(x,y,w,h,'#423e46')
        plate(x,y,w,h-2,rng.choice(['#675d5b','#5f5659','#72655f']))
        box(x+2,y,w-4,1,'#86766a')
    if mask & 1:
        box(0,0,32,2,'#b39a7c')
    if mask & 2:
        box(29,0,3,32,'#3f3740')
    if mask & 4:
        box(0,24,32,8,'#292632')
        for x in range(0,32,4):
            box(x,23,4,rng.randint(4,7),'#463c41')
            box(x,22,4,2,'#75645a')
    if mask & 8:
        box(0,0,2,32,'#9a826e')

ores = dict(HARDWARE_SCRAP=('#9b482e','#f78249','#ffd094'),
            RAW_TRAFFIC=('#325997','#499efc','#aee8ff'),
            EXECUTABLE_CODE=('#2e795d','#47d792','#c3ffad'),
            CRYPTO_HASH=('#a67929','#f5bc39','#fff6ad'),
            SEALED_IDENTITIES=('#854092','#d970fa','#ffd5ff'))
def draw_veins(ores):
    for name, (dark, mid, bright) in ores.items():
        for i in range(8):
            start(name+str(i))
            for _ in range(22):
                box(rng.randrange(31),rng.randrange(31),2,2,dark)
            for j in range(4+3*(i//4)):
                x,y = rng.randint(5,26),rng.randint(7,26)
                r = rng.randint(3,5)
                draw.polygon([(x-r,y),(x+1,y-r-2),(x+r,y-2),(x+r,y+3),(x,y+5),(x-r,y+3)],ink)
                draw.polygon([(x-r+1,y),(x+1,y-r-1),(x+r-1,y-2),(x+r-1,y+2),(x,y+3),(x-r+1,y+2)],dark)
                draw.polygon([(x-r+1,y),(x+1,y-r-1),(x+r-1,y-2),(x,y+1)],mid)
                line(bright,x-r+1,y,x+1,y-r-1)
                line(mid,x,y+1,x,y+3)


draw_veins(ores)


def chassis(name, trim=amber):
    start(name)
    plate(0,1,32,31,ink,4)
    plate(1,1,30,29,deep,4)
    plate(1,0,30,27,light,4)
    plate(2,2,28,25,steel,3)
    plate(4,3,24,23,ink,4)
    for x in (2,24):
        for y in (2,21):
            plate(x,y,6,7,deep,1)
            plate(x,y,6,5,trim,1)
            box(x+1,y,4,1,white)
            box(x+2,y+2,2,2,deep)
    for x in range(10,23,3):
        box(x,27,2,3,ink)


for frame in range(4):
    chassis('drill' if not frame else f'drill{frame}')
    for r,c in [(12,ink),(11,rust),(10,amber),(9,deep)]:
        disc(16,15,r,c)
    for j in range(6):
        a = (j+frame/4)*tau/6
        draw.polygon([radial(a,4),radial(a+.2,9),radial(a+.86,9),radial(a+.45,4)],light)
        line(white,*radial(a,4),*radial(a+.2,9),*radial(a+.65,9))
    for r,c in [(5,ink),(4,rust),(3,amber),(1,white)]:
        disc(16,16,r,c)

chassis('processor',cyan)
for j in range(9,24,3):
    for k in (4,22):
        box(j,k,1,4,amber)
        box(k,j,4,1,amber)
for x,c in [(8,light),(9,deep),(11,teal),(13,cyan)]:
    box(x,x,32-2*x,32-2*x,c)
box(13,13,3,2,white)

chassis('router')
for j in range(4):
    a = tau*j/4
    line(steel,*radial(a,3),*radial(a,14),width=6)
    line(cyan,*radial(a,3),*radial(a,12),width=2)
plate(9,9,14,14,ink,4)
plate(11,11,10,10,amber,3)
box(14,14,4,4,deep)

for name,c in [('regional-hub',amber),('database',cyan)]:
    chassis(name,c)
    for y in (5,12,19):
        box(8,y,16,6,steel)
        box(8,y,16,1,light)
        box(9,y+2,9,3,deep)
        box(20,y+2,3,2,c)

chassis('evil',gold)
for j in range(8):
    a = tau*j/8
    line(amber,*radial(a,9),*radial(a,14),width=3)
for r,c in [(12,ink),(11,amber),(10,rust),(9,deep),(8,teal),(6,cyan),(4,white)]:
    disc(16,15,r,c)
for j in range(4):
    a = tau*(j+.5)/4
    line(deep,*radial(a,6),*radial(a,11),width=3)

chassis('healer','#63e39f')
disc(16,15,10,'#20735d')
box(13,7,6,17,white)
box(7,13,18,5,white)

chassis('radar',cyan)
disc(16,15,11,light)
disc(16,15,10,deep)
disc(16,15,8,teal)
disc(16,15,7,deep)
draw.pieslice((7,6,25,24),270,325,teal)
line(cyan,16,15,23,10,width=2)
disc(12,18,1,cyan)
disc(16,15,2,white)

for name,c in [('jammer',amber),('transmitter',cyan),('portable-jammer',gold)]:
    if name == 'portable-jammer':
        start(name)
        for x in (2,22):
            plate(x,6,8,23,ink)
            for y in range(8,28,4):
                box(x+1,y,6,2,steel)
        plate(7,5,18,22,deep)
    else:
        chassis(name,c)
    box(10,21,12,4,steel)
    box(13,9,6,13,light)
    box(15,10,3,13,deep)
    for r in (6,10):
        for a in (145,325):
            draw.arc((16-r,12-r,16+r,12+r),a,a+70,c,2)
    disc(16,12,4,ink)
    disc(16,12,3,c)
    disc(15,11,1,white)
    if name == 'jammer':
        for x in (7,20):
            box(x,18,5,6,rust)
            box(x,18,5,2,gold)

for i,name in enumerate(['drone-1','drone-2','drone-3','food-bot','robot']):
    start(name)
    for x in (5,26):
        if i < 3:
            for y in ([15] if i == 0 else [8,23]):
                disc(x,y,5,ink)
                disc(x,y,4,red)
                disc(x,y,3,deep)
                box(x-1,y-1,3,3,light)
            line(steel,x,11,x,20,width=3)
        else:
            plate(x-4,4,9,24,ink)
            for y in range(6,28,4):
                box(x-3,y,7,2,steel)
    plate(6,4,20,25,ink,6)
    plate(8,5,16,20,'#922f42',4)
    plate(9,5,14,15,red,4)
    box(12,6,8,2,'#ffae80')
    plate(8,11,16,8,ink,2)
    box(11,13,10,3,gold if i != 3 else cyan)
    box(13,13,6,1,white)
    if i in (2,4):
        for x in (9,19):
            box(x,20,4,10,deep)
            box(x,27,4,2,red)

start('spawn')
for r,c in [(15,ink),(13,'#992745'),(11,red),(9,ink)]:
    disc(16,16,r,c)
for j in range(3):
    a = tau*j/3
    draw.polygon([radial(a,3),radial(a-.36,14),radial(a+.36,14)],red)
disc(16,16,2,gold)
start('pixel')
box(0,0,32,32,'white')

start('sword')
# The renderer pivots this right-facing blade around the grip at (4, 16).
draw.polygon([(8,12),(25,12),(31,14),(27,17),(23,19),(8,19)], ink)
draw.polygon([(9,13),(25,13),(29,14),(23,18),(9,18)], steel)
draw.polygon([(9,13),(25,13),(28,14),(23,15),(9,15)], white)
line(cyan,10,16,24,16)
box(0,14,9,5,ink)
box(1,15,6,3,rust)
box(2,15,1,3,gold)
box(5,15,1,3,amber)
plate(7,9,4,14,ink,1)
box(8,10,2,12,amber)
box(8,10,2,3,gold)

sheet = Image.new('RGBA',(512,256))
with (assets/'foundry.atlas').open('w') as atlas:
    atlas.write('foundry.png\nsize: 512, 256\nfilter: Nearest, Nearest\n')
    for i,(name,tile) in enumerate(tiles.items()):
        x,y = i%16*32,i//16*32
        assert y < sheet.height
        sheet.paste(tile,(x,y))
        atlas.write(f'{name}\n  bounds: {x}, {y}, 32, 32\n')
sheet.save(assets/'foundry.png')

# Title screen vignette. Keep the central aisle clear for the menu.
scene = Image.new('RGBA', (768,448))
for y in range(14):
    for x in range(24):
        scene.paste(tiles['floor'+str(rng.randrange(16))], (32*x,32*y))


def place(name, x, y):
    sprite = tiles[name]
    px, py = int(x*32), int(y*32)
    shadow = Image.new('RGBA',sprite.size,(4,7,15,130))
    scene.paste(shadow, (px+3,py+4),sprite)
    scene.alpha_composite(sprite,(px,py))


for x,y,w,h,name in [(1,2,6,4,'RAW_TRAFFIC'),(2,9,5,5,'HARDWARE_SCRAP'),
                      (17,0,5,4,'EXECUTABLE_CODE'), (18,11,6,3,'CRYPTO_HASH')]:
    for i in range(w):
        for j in range(h):
            if i in (0,w-1) and j in (0,h-1):
                continue
            scene.alpha_composite(tiles[name+str(rng.randrange(8))],((x+i)*32,(y+j)*32))
for x in range(24):
    for y in range(14):
        if x+y<4 or 23-x+y<3 or x+13-y<5 or 23-x+13-y<4:
            scene.paste(tiles['cliff'+str(4 if y<7 else 1)],(x*32,y*32))
draw = ImageDraw.Draw(scene)
for coords in [(3,4, 5,4, 5,7, 7,7), (4,10, 5,10, 5,7),
               (18,2, 18,6, 16,6), (20,12, 18,12, 18,6, 20,6)]:
    path = [v*32+16 for v in coords]
    for c,w in [(ink,10),(steel,6),(deep,4),(cyan,1)]:
        line(c,*path,width=w)
for name, positions in {
    'drill':[(3,4),(4,4),(3,10),(4,10),(18,2),(19,2),(20,12),(19,12)],
    'router':[(5,4),(5,10),(18,6),(18,12)],
    'processor':[(5,6),(5,8),(18,4),(18,8),(18,9)],
    'evil':[(5,7)], 'radar':[(7,7),(16,6)],'healer':[(6,7),(17,6)],
    'jammer':[(7,6),(7,8),(20,6),(20,7)],
    'regional-hub':[(4,7),(3,7),(18,10)],
    'drone-1':[(1.5,6.5),(15.3,10.5),(21.5,4)],
    'drone-3':[(1,8),(22,5.5)], 'robot':[(22.3,7.3)]
}.items():
    for x,y in positions:
        place(name,x,y)
scene.save(assets/'outpost.png')
with (assets/'foundry.atlas').open('a') as atlas:
    atlas.write('\noutpost.png\nsize: 768, 448\nfilter: Nearest, Nearest\noutpost\n  bounds: 0, 0, 768, 448\n')
    atlas.write('\ntextures/ninja.png\nsize: 256, 256\nfilter: Linear, Linear\nninja\n  bounds: 0, 0, 256, 256\n')
