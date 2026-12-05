"""Genera todas las texturas de TukiGames (pixel art original).

Uso: python3 tools/make_textures.py  (desde la raíz del proyecto)
"""
import os
import random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "tukigames")
ITEM = os.path.join(ROOT, "textures", "item")
BLOCK = os.path.join(ROOT, "textures", "block")
ENTITY = os.path.join(ROOT, "textures", "entity")
for d in (ITEM, BLOCK, ENTITY):
    os.makedirs(d, exist_ok=True)


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def sprite(name, rows, palette, folder=ITEM):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    assert len(rows) == 16, name
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y, row, len(row))
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), hexc(palette[ch]))
    img.save(os.path.join(folder, name + ".png"))
    return img


# ----------------------------------------------------------------------------- ítems

sprite("knockback_stick", [
    "................",
    "..........rrrr..",
    ".........rRRRRr.",
    "........rRhhRRRr",
    ".......rRhhRRRRr",
    "......rRRRRRRRRr",
    "......rRRRRRRRr.",
    ".....WWWRRRRrr..",
    "....bWWWrrrr....",
    "...bBWW.........",
    "..bB............",
    ".bB.............",
    "bB..............",
    "B...............",
    "................",
    "................",
], {"r": "7B1010", "R": "D42A2A", "h": "FF8A80", "W": "F5F5F5", "b": "C8A165", "B": "7A5530"})

sprite("bonk_hammer", [
    "................",
    "................",
    ".yYYrRRRRRRrYYy.",
    ".YhYRRhRRhRRYhY.",
    ".YYYRrRRrRRrYYY.",
    ".YYYRRRRRRRRYYY.",
    ".YYYRrRRrRRrYYY.",
    ".yYYrrrrrrrrYYy.",
    ".......BB.......",
    ".......Bb.......",
    ".......Bb.......",
    ".......Bb.......",
    ".......Bb.......",
    "......yYYy......",
    "......yYYy......",
    "................",
], {"y": "B8860B", "Y": "FFD23F", "h": "FFF3B0", "r": "8E1B1B", "R": "E53935", "B": "6D4C41", "b": "A1887F"})

sprite("swap_wand", [
    "............w...",
    "..........mMMm..",
    ".........mMWWMm.",
    "....w....MWWWMM.",
    ".........mMWMMm.",
    "..........mMMm..",
    ".........dD...w.",
    "........dD......",
    ".......dD.......",
    "......dD........",
    ".....dD.........",
    "....dD.....w....",
    "...gG...........",
    "..gG............",
    ".gG.............",
    "................",
], {"m": "6A1B9A", "M": "D500F9", "W": "FCE4FF", "w": "E1BEE7", "d": "4A148C", "D": "7E57C2", "g": "B8860B", "G": "FFD23F"})

sprite("fake_totem", [
    "................",
    ".....tTTTTt.....",
    "....tTccccTt....",
    "....TcWcWccT....",
    "....TcKcKccT....",
    "....TccccccT....",
    "....TcmmmmcT....",
    "....tTccccTt....",
    "..tttTTxxTTttt..",
    "..TcccTxxTcccT..",
    "......TccT......",
    "......TccT......",
    ".....tTccTt.....",
    ".....TcccccT....",
    ".....tTTTTTt....",
    "................",
], {"t": "8D6E63", "T": "BCAAA4", "c": "D7B98E", "W": "FFFFFF", "K": "212121", "m": "8E1B1B", "x": "C8C8C8"})

sprite("murder_knife", [
    "................",
    "..............Ss",
    ".............SLs",
    "............SLs.",
    "...........SLs..",
    "..........SLs...",
    ".........SLs....",
    "........SLs.....",
    ".......SLs......",
    "....g.SLs.......",
    ".....gRs........",
    "....RRg.........",
    "...RrR.g........",
    "..RrR...........",
    ".Rr.............",
    "................",
], {"S": "455A64", "s": "263238", "L": "CFD8DC", "g": "9E9E9E", "R": "B71C1C", "r": "7F0000"})

sprite("revolver", [
    "................",
    "................",
    "................",
    "..gGGGGGGGGGGGg.",
    "..GLLLLLLLLLLLG.",
    "..gGGGGcCcGGGGg.",
    ".....GgCcCcg....",
    ".....GGcCcGG....",
    "....bBGGGGg.....",
    "...bBBb..t......",
    "...bBBb.t.......",
    "..bBBb..........",
    "..bBBb..........",
    "..bbb...........",
    "................",
    "................",
], {"g": "37474F", "G": "78909C", "L": "B0BEC5", "c": "263238", "C": "546E7A", "b": "5D4037", "B": "8D6E63", "t": "455A64"})

sprite("disguise_wand", [
    "................",
    "..........gGGg..",
    ".........gGGGGg.",
    ".........dDGGDd.",
    ".........dDDDDd.",
    "..........dDDd..",
    ".........wW.....",
    "........wW......",
    ".......wW.......",
    "......wW........",
    ".....wW.........",
    "....wW..........",
    "...wW...........",
    "..wW............",
    "................",
    "................",
], {"g": "2E7D32", "G": "66BB6A", "d": "5D4037", "D": "8D6E63", "w": "3E2723", "W": "A1887F"})

sprite("tuki_coin", [
    "................",
    ".....oOOOOo.....",
    "...oOYYYYYYOo...",
    "..oOYhhYYYYYOo..",
    "..OYhYYYYYYYYO..",
    ".oYYTTTTTTTYYYo.",
    ".OYYTTTTTTTYYYO.",
    ".OYYYYYTTYYYYYO.",
    ".OYYYYYTTYYYYYO.",
    ".OYYYYYTTYYYYYO.",
    ".oYYYYYTTYYYYYo.",
    "..OYYYYTTYYYYO..",
    "..oOYYYYYYYYOo..",
    "...oOYYYYYYOo...",
    ".....oOOOOo.....",
    "................",
], {"o": "8D5A00", "O": "C88A00", "Y": "FFC107", "h": "FFF59D", "T": "A86A00"})

sprite("vote_poop", [
    "................",
    "........b.......",
    ".......bB.......",
    "......bBBb......",
    ".....bBBBBb.....",
    "....bBBhBBBb....",
    "...bBBBBBBBBb...",
    "..bBWKBBBWKBBb..",
    "..bBWWBBBWWBBb..",
    ".bBBBBBBBBBBBBb.",
    ".bBBBmmmmmmBBBb.",
    "bBBBBBmmmmBBBBBb",
    "bBBhBBBBBBBBBBBb",
    ".bBBBBBBBBBBBBb.",
    "..bbbbbbbbbbbb..",
    "................",
], {"b": "3E2215", "B": "7B4A2A", "h": "A67950", "W": "FFFFFF", "K": "000000", "m": "C2185B"})


def face(name, base, dark, mouth_rows, eye="K"):
    rows = [
        "................",
        ".....dddddd.....",
        "...ddBBBBBBdd...",
        "..dBBhhBBBBBBd..",
        "..dBhBBBBBBBBd..",
        ".dBBBKKBBKKBBBd.",
        ".dBBBKKBBKKBBBd.",
        ".dBBBBBBBBBBBBd.",
        ".dBBBBBBBBBBBBd.",
    ] + mouth_rows + [
        "..dBBBBBBBBBBd..",
        "...ddBBBBBBdd...",
        ".....dddddd.....",
        "................",
    ]
    rows = [r.replace("K", eye) for r in rows]
    return sprite(name, rows, {"d": dark, "B": base, "h": "FFFFFF", "K": "212121", "m": "4E342E", "g": "FFFFFF"})


face("vote_meh", "B0BEC5", "546E7A", [
    ".dBBBBBBBBBBBBd.",
    ".dBBBmmmmmmBBBd.",
    ".dBBBBBBBBBBBBd.",
])
sprite("vote_good", [
    "................",
    ".....dddddd.....",
    "...ddGGGGGGdd...",
    "..dGGhhGGGGGGd..",
    "..dGhGGGGGGGWd..",
    ".dGGGGGGGGGWWGd.",
    ".dGGGGGGGGWWGGd.",
    ".dGGWGGGGWWGGGd.",
    ".dGGWWGGWWGGGGd.",
    ".dGGGWWWWGGGGGd.",
    ".dGGGGWWGGGGGGd.",
    ".dGGGGGGGGGGGGd.",
    "..dGGGGGGGGGGd..",
    "...ddGGGGGGdd...",
    ".....dddddd.....",
    "................",
], {"d": "1B5E20", "G": "43A047", "h": "A5D6A7", "W": "FFFFFF"})
sprite("vote_epic", [
    "........r.......",
    ".......rO.......",
    "......rOOr......",
    ".....rOOOr..r...",
    "....rOOYOOr.rO..",
    "...rOOYYOOrrOO..",
    "...rOYYYYOOOOOr.",
    "..rOOYYWYYOOOOr.",
    "..rOYYWWYYYOOOr.",
    ".rOOYYWWWYYYOOr.",
    ".rOYYWWWWWYYOOr.",
    ".rOYYWWWWWYYYOr.",
    "..rOYYWWWYYYOr..",
    "...rOOYYYYOOr...",
    ".....rrrrrr.....",
    "................",
], {"r": "BF360C", "O": "FF6D00", "Y": "FFD600", "W": "FFF9C4"})
sprite("vote_legendary", [
    "................",
    "................",
    ".r....r..r....r.",
    ".Yr..rYrrYr..rY.",
    ".YYr.YYYYYY.rYY.",
    ".YYYrYYbbYYrYYY.",
    ".YYYYYbBBbYYYYY.",
    ".YhYYYYbbYYYYhY.",
    ".YYYYYYYYYYYYYY.",
    ".yGyRyyGGyyRyGy.",
    ".yGyRyyGGyyRyGy.",
    ".YYYYYYYYYYYYYY.",
    ".yyyyyyyyyyyyyy.",
    "................",
    "................",
    "................",
], {"r": "FFE082", "Y": "FFC107", "y": "C88A00", "h": "FFF8E1", "b": "1565C0", "B": "42A5F5", "R": "D50000", "G": "00C853"})


def egg(name, base, dark, spot, spot_dark, pattern_seed):
    rng = random.Random(pattern_seed)
    shape = [
        "................",
        "......xxxx......",
        ".....xxxxxx.....",
        "....xxxxxxxx....",
        "....xxxxxxxx....",
        "...xxxxxxxxxx...",
        "...xxxxxxxxxx...",
        "..xxxxxxxxxxxx..",
        "..xxxxxxxxxxxx..",
        "..xxxxxxxxxxxx..",
        "..xxxxxxxxxxxx..",
        "..xxxxxxxxxxxx..",
        "...xxxxxxxxxx...",
        "...xxxxxxxxxx...",
        ".....xxxxxx.....",
        "................",
    ]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    inside = [(x, y) for y in range(16) for x in range(16) if shape[y][x] == "x"]
    s = set(inside)
    for (x, y) in inside:
        edge = any((x + dx, y + dy) not in s for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        shade = x > 9 and y > 6
        c = dark if edge or shade else base
        img.putpixel((x, y), hexc(c))
    for _ in range(7):
        x, y = rng.choice(inside)
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            if (x + dx, y + dy) in s and (x + dx, y + dy) not in [(p, q) for p, q in inside if False]:
                edge = any((x + dx + a, y + dy + b) not in s for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if not edge:
                    img.putpixel((x + dx, y + dy), hexc(spot if dx == 0 and dy == 0 else spot_dark))
    img.putpixel((6, 3), hexc("FFFFFF", 200))
    img.putpixel((5, 4), hexc("FFFFFF", 160))
    img.save(os.path.join(ITEM, name + ".png"))


egg("watcher_spawn_egg", "1A1A24", "0A0A10", "4DF0FF", "1C8FA0", 3)
egg("glitch_double_spawn_egg", "2B0033", "120016", "FF2BD6", "00E5FF", 7)
egg("screaming_chicken_spawn_egg", "FFC107", "B8860B", "FF7043", "D84315", 11)

# ----------------------------------------------------------------------------- bloques


def block(name, fn, seed=1):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), hexc(fn(x, y, rng)))
    img.save(os.path.join(BLOCK, name + ".png"))
    return img


def fragile(x, y, rng):
    if x % 8 == 0 or y % 8 == 0:
        return "8A3B12"
    if x % 8 == 1 or y % 8 == 1:
        return "FFB074"
    v = rng.random()
    return "F57C00" if v < 0.75 else "EF6C00" if v < 0.93 else "FF9800"


img = block("fragile_block", fragile, 5)
# grietas
for (x, y) in [(3, 3), (4, 4), (4, 5), (5, 6), (11, 10), (12, 11), (12, 12), (13, 13), (10, 3), (11, 4), (3, 12), (4, 11)]:
    img.putpixel((x, y), hexc("5D2A0C"))
img.save(os.path.join(BLOCK, "fragile_block.png"))


def checkpoint(x, y, rng):
    if x in (0, 15) or y in (0, 15):
        return "0277BD"
    if x in (1, 14) or y in (1, 14):
        return "81D4FA"
    return "29B6F6" if (x + y) % 4 else "4FC3F7"


img = block("checkpoint_block", checkpoint)
flag = [
    "......",
    ".WWWW.",
    ".WWWWW",
    ".WWWW.",
    ".P....",
    ".P....",
    ".P....",
    ".P....",
]
for j, row in enumerate(flag):
    for i, ch in enumerate(row):
        if ch == "W":
            img.putpixel((5 + i, 3 + j), hexc("FFFFFF"))
        elif ch == "P":
            img.putpixel((5 + i, 3 + j), hexc("01579B"))
img.save(os.path.join(BLOCK, "checkpoint_block.png"))


def finish(x, y, rng):
    if x in (0, 15) or y in (0, 15):
        return "C88A00"
    if x in (1, 14) or y in (1, 14):
        return "FFD54F"
    return "F5F5F5" if ((x - 2) // 3 + (y - 2) // 3) % 2 == 0 else "212121"


block("finish_block", finish)


def arena(x, y, rng):
    if x in (0, 15) or y in (0, 15):
        return "4A148C"
    d = abs(x - 7.5) + abs(y - 7.5)
    if 4.5 < d < 6:
        return "CE93D8"
    v = rng.random()
    return "8E24AA" if v < 0.8 else "7B1FA2"


block("arena_block", arena, 9)

# ----------------------------------------------------------------------------- entidades


def box(img, u, v, w, h, d, painter):
    """Pinta un cubo con el mapeo UV estándar de Minecraft."""
    faces = {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }
    for face, (fx, fy, fw, fh) in faces.items():
        for y in range(fh):
            for x in range(fw):
                c = painter(face, x, y, fw, fh)
                if c is not None:
                    img.putpixel((fx + x, fy + y), hexc(c) if isinstance(c, str) else c)


# --- El Vigía: túnica negra, capucha y ojos celestes
rng = random.Random(42)
watcher = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
eyes = Image.new("RGBA", (64, 64), (0, 0, 0, 0))


def robe(face, x, y, w, h):
    n = rng.random()
    base = "15151C" if n < 0.7 else "1C1C26" if n < 0.92 else "0D0D12"
    if face == "front" and w == 8 and h == 12 and x in (3, 4):
        return "0A0A0E"  # pliegue central
    return base


def head(face, x, y, w, h):
    if face == "front":
        if y in (3, 4) and x in (1, 2, 5, 6):
            return "4DF0FF" if y == 3 else "1C8FA0"
        return "050507" if 1 <= x <= 6 and 1 <= y <= 7 else "111118"
    return "111118"


def hood(face, x, y, w, h):
    if face == "front":
        if x == 0 or x == w - 1 or y == 0:
            return "202030"
        return None
    if face == "bottom":
        return None
    return "1A1A26" if rng.random() < 0.8 else "232333"


box(watcher, 0, 0, 8, 8, 8, head)
box(watcher, 32, 0, 8, 8, 8, hood)
box(watcher, 16, 16, 8, 12, 4, robe)
box(watcher, 40, 16, 4, 12, 4, lambda f, x, y, w, h: "0A0A0E" if y >= 10 and f != "top" else robe(f, x, y, w, h))
box(watcher, 0, 16, 4, 12, 4, robe)
watcher.save(os.path.join(ENTITY, "watcher.png"))


def eye_only(face, x, y, w, h):
    if face == "front" and y in (3, 4) and x in (1, 2, 5, 6):
        return "7FF7FF" if y == 3 else "2AC4D6"
    return None


box(eyes, 0, 0, 8, 8, 8, eye_only)
eyes.save(os.path.join(ENTITY, "watcher_eyes.png"))

# --- El Duplicado: humanoide "corrupto" magenta/negro con estática


def glitch_tex(seed, invert):
    r = random.Random(seed)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    a, b = ("FF2BD6", "0B0010") if not invert else ("0B0010", "00E5FF")

    def chk(face, x, y, w, h):
        if r.random() < 0.08:
            return r.choice(["FFFFFF", "00E5FF", "FF2BD6", "7A7A7A"])
        return a if ((x // 2) + (y // 2)) % 2 == 0 else b

    def headp(face, x, y, w, h):
        if face == "front":
            if y == 3 and x in (1, 2) or y == 4 and x in (5, 6):
                return "FFFFFF"
            if y == 6 and 2 <= x <= 5:
                return "FFFFFF" if not invert else "FF2BD6"
        return chk(face, x, y, w, h)

    def scan(face, x, y, w, h):
        if face == "front" and y % 3 == 0 and r.random() < 0.5:
            return (255, 255, 255, 70)
        return None

    box(img, 0, 0, 8, 8, 8, headp)
    box(img, 32, 0, 8, 8, 8, scan)
    box(img, 16, 16, 8, 12, 4, chk)
    box(img, 40, 16, 4, 12, 4, chk)
    box(img, 0, 16, 4, 12, 4, chk)
    return img


glitch_tex(1, False).save(os.path.join(ENTITY, "glitch_double.png"))
glitch_tex(2, True).save(os.path.join(ENTITY, "glitch_double_alt.png"))

# --- Pollo Dorado Gritón (64x32, UV del modelo propio)
rng = random.Random(7)
chicken = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def feathers(face, x, y, w, h):
    n = rng.random()
    if face == "bottom":
        return "C88A00"
    return "FFC107" if n < 0.6 else "FFD54F" if n < 0.85 else "FFA000"


def chead(face, x, y, w, h):
    if face == "front":
        if y == 1 and x in (0, 3):
            return "000000"
        if y == 0 and x in (0, 3):
            return "FFFFFF"
    if face in ("right", "left") and y == 1 and x == 1:
        return "000000"
    return feathers(face, x, y, w, h)


box(chicken, 0, 0, 4, 6, 3, chead)
box(chicken, 14, 0, 4, 2, 2, lambda f, x, y, w, h: "FF6F00" if y == 0 or f == "top" else "E65100")
box(chicken, 14, 4, 2, 1, 2, lambda f, x, y, w, h: "E65100")
box(chicken, 26, 0, 1, 3, 3, lambda f, x, y, w, h: "E53935" if (x + y) % 2 == 0 else "FF5252")
box(chicken, 0, 9, 6, 8, 6, feathers)
box(chicken, 34, 0, 3, 5, 3, lambda f, x, y, w, h: "FF8F00" if y < h - 1 else "E65100")
box(chicken, 24, 13, 1, 4, 6, lambda f, x, y, w, h: "FFB300" if (y + x) % 3 else "FF8F00")
chicken.save(os.path.join(ENTITY, "screaming_chicken.png"))

# ----------------------------------------------------------------------------- ícono del mod
icon = Image.new("RGBA", (32, 32), hexc("2A0F3D"))
for y in range(32):
    for x in range(32):
        if x in (0, 31) or y in (0, 31):
            icon.putpixel((x, y), hexc("FFC107"))
        elif (x + y) % 7 == 0:
            icon.putpixel((x, y), hexc("3A1652"))
hammer = Image.open(os.path.join(ITEM, "bonk_hammer.png")).resize((24, 24), Image.NEAREST)
icon.alpha_composite(hammer, (4, 2))
coin = Image.open(os.path.join(ITEM, "tuki_coin.png")).resize((12, 12), Image.NEAREST)
icon.alpha_composite(coin, (18, 18))
icon.resize((128, 128), Image.NEAREST).save(os.path.join(ROOT, "icon.png"))
print("Texturas generadas.")
