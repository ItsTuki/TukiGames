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

# ============================================================================= v1.1: menú, ASMR, brainrot, cursed y Chile

sprite("game_remote", [
    "................",
    "................",
    "....pppppppp....",
    "..ppPPPPPPPPpp..",
    ".pPPWPPPPPPyPPp.",
    ".pPWWWPPPPgPrPp.",
    ".pPPWPPPPPPbPPp.",
    ".pPPPPPkkPPPPPp.",
    ".pPPPPPPPPPPPPp.",
    ".pPPPpppppPPPPp.",
    "..pPp......pPp..",
    "...p........p...",
    "................",
    "................",
    "................",
    "................",
], {"p": "4A148C", "P": "7B1FA2", "W": "E1BEE7", "y": "FFD600", "g": "00E676", "r": "FF1744", "b": "2979FF", "k": "212121"})

sprite("fidget_spinner", [
    "................",
    "......bBBb......",
    ".....bBhBBb.....",
    ".....bBBBBb.....",
    "......bBBb......",
    ".......bb.......",
    "......gGGg......",
    ".....gGWWGg.....",
    "..bbbgGWWGgbbb..",
    ".bBBBBgGGgBBBBb.",
    "bBhBBb.gg.bBBhBb",
    "bBBBBb....bBBBBb",
    ".bBBb......bBBb.",
    "..bb........bb..",
    "................",
    "................",
], {"b": "0D47A1", "B": "2196F3", "h": "90CAF9", "g": "616161", "G": "BDBDBD", "W": "FFFFFF"})

sprite("fidget_spinner_spinning", [
    "................",
    ".....bbbbbb.....",
    "...bbBBhBBBbb...",
    "..bBBh....BBBb..",
    ".bBB........BBb.",
    ".bBh..gGGg...Bb.",
    "bBB..gGWWGg..BBb",
    "bB...gWWWWg...Bb",
    "bB...gWWWWg..hBb",
    "bBB..gGWWGg..BBb",
    ".bB...gGGg..BBb.",
    ".bBB.......hBBb.",
    "..bBBB....BBBb..",
    "...bbBBBhBBbb...",
    ".....bbbbbb.....",
    "................",
], {"b": "0D47A1", "B": "64B5F6", "h": "E3F2FD", "g": "616161", "G": "BDBDBD", "W": "FFFFFF"})

sprite("asmr_keyboard", [
    "................",
    "................",
    "................",
    "................",
    "kkkkkkkkkkkkkkkk",
    "kWkWkWkWkWkWkWkk",
    "kkkkkkkkkkkkkkkk",
    "kkWkWkWkWkWkWkWk",
    "kkkkkkkkkkkkkkkk",
    "kWkWkWWWWWWkWkWk",
    "kkkkkkkkkkkkkkkk",
    "rroooyyygggbbbpp",
    "................",
    "................",
    "................",
    "................",
], {"k": "212121", "W": "9E9E9E", "r": "FF1744", "o": "FF9100", "y": "FFEA00", "g": "00E676", "b": "2979FF", "p": "D500F9"})

sprite("slime_toy", [
    "................",
    "................",
    "................",
    "......gggg......",
    "....ggGGGGgg....",
    "...gGGhhGGGGg...",
    "..gGGhhGGGGGGg..",
    "..gGGGGGGGGGGg..",
    ".gGGGGGGGGGGGGg.",
    ".gGGGGGGGGGhGGg.",
    ".gGGGGGGGGGGGGg.",
    "..gGGGGGGGGGGg..",
    "...ggGGGGGGgg...",
    ".....gggggg.....",
    "................",
    "................",
], {"g": "1B5E20", "G": "76FF03", "h": "E6FFC8"})

sprite("pop_it", [
    "................",
    ".kkkkkkkkkkkkkk.",
    ".kRrRrRrRrRrRrk.",
    ".kOoOoOoOoOoOok.",
    ".kYyYyYyYyYyYyk.",
    ".kGgGgGgGgGgGgk.",
    ".kBbBbBbBbBbBbk.",
    ".kPpPpPpPpPpPpk.",
    ".kRrRrRrRrRrRrk.",
    ".kOoOoOoOoOoOok.",
    ".kYyYyYyYyYyYyk.",
    ".kGgGgGgGgGgGgk.",
    ".kBbBbBbBbBbBbk.",
    ".kPpPpPpPpPpPpk.",
    ".kkkkkkkkkkkkkk.",
    "................",
], {"k": "37474F", "R": "FF5252", "r": "D50000", "O": "FFAB40", "o": "E65100", "Y": "FFFF8D", "y": "FFD600",
    "G": "B9F6CA", "g": "00C853", "B": "82B1FF", "b": "2962FF", "P": "EA80FC", "p": "AA00FF"})

sprite("bubble_wrap", [
    "................",
    ".wwwwwwwwwwwwww.",
    ".wcCwcCwcCwcCww.",
    ".wCcwCcwCcwCcww.",
    ".wwwwwwwwwwwwww.",
    ".wwcCwcCwcCwcCw.",
    ".wwCcwCcwCcwCcw.",
    ".wwwwwwwwwwwwww.",
    ".wcCwcCwcCwcCww.",
    ".wCcwCcwCcwCcww.",
    ".wwwwwwwwwwwwww.",
    ".wwcCwcCwcCwcCw.",
    ".wwCcwCcwCcwCcw.",
    ".wwwwwwwwwwwwww.",
    "................",
    "................",
], {"w": "B3E5FC", "c": "FFFFFF", "C": "81D4FA"})

sprite("cursed_cookie", [
    "................",
    ".....dddddd.....",
    "...ddCCCCCCdd...",
    "..dCCkCCCCCCCd..",
    "..dCCCCCWWWCCd..",
    ".dCCCCCWRRRWCCd.",
    ".dCkCCCWRKRWCCd.",
    ".dCCCCCWRRRWCCd.",
    ".dCCCCCCWWWCkCd.",
    ".dCCkCCCCCCCCCd.",
    ".dCCmTmTmTmCCCd.",
    "..dCCmmmmmCCCd..",
    "..dCCCCCkCCCCd..",
    "...ddCCCCCCdd...",
    ".....dddddd.....",
    "................",
], {"d": "4E2A12", "C": "A0662E", "k": "2B1608", "W": "FFFFFF", "R": "D50000", "K": "000000", "m": "6A1B1B", "T": "FFF8E1"})

sprite("cursed_mirror", [
    "................",
    ".....gGGGGg.....",
    "....gGsssSGg....",
    "...gGsssSsssGg..",
    "...GssRsssRssG..",
    "...GsssSssssSG..",
    "...GssSssssssG..",
    "...gGsssssSsGg..",
    "....gGssSssGg...",
    ".....gGGGGGg....",
    ".......gG.......",
    ".......gG.......",
    ".......gG.......",
    "......gGGg......",
    ".......gg.......",
    "................",
], {"g": "4A148C", "G": "7B1FA2", "s": "1A2027", "S": "B0BEC5", "R": "FF1744"})

sprite("completo", [
    "................",
    "................",
    "................",
    "................",
    "..bbbbbbbbbbbb..",
    ".bBBBBBBBBBBBBb.",
    ".bWWWWWWWWWWWWb.",
    ".bGGgGGgGGgGGGb.",
    ".bRrRRrRRrRRrRb.",
    ".bSSSSSSSSSSSSb.",
    ".bBBBBBBBBBBBBb.",
    "..bbbbbbbbbbbb..",
    "................",
    "................",
    "................",
    "................",
], {"b": "8D5A2B", "B": "E0A66B", "W": "FFFDE7", "G": "7CB342", "g": "33691E", "R": "E53935", "r": "B71C1C", "S": "C1440E"})

sprite("empanada", [
    "................",
    "................",
    "................",
    "................",
    "......dddd......",
    "....ddGGGGdd....",
    "...dGGGhhGGGd...",
    "..dGGGhGGGGGGd..",
    ".dGGGGGGGGGGGGd.",
    ".dGGGGGGGGGGGGd.",
    ".rdrdrdrdrdrdrd.",
    "..rrrrrrrrrrrr..",
    "................",
    "................",
    "................",
    "................",
], {"d": "A0661F", "G": "F2B544", "h": "FFE0A0", "r": "C27A28"})

sprite("sopaipilla", [
    "................",
    "................",
    ".....dddddd.....",
    "...ddOOOOOOdd...",
    "..dOOhhOOOOOOd..",
    "..dOhOOkOOkOOd..",
    ".dOOOOOOOOOOOOd.",
    ".dOOOkOOOOOkOOd.",
    ".dOOOOOOOOOOOOd.",
    ".dOOOOOkOOOOOOd.",
    "..dOOOOOOOOOOd..",
    "..dOOkOOOOkOOd..",
    "...ddOOOOOOdd...",
    ".....dddddd.....",
    "................",
    "................",
], {"d": "A04A00", "O": "F57C00", "h": "FFB74D", "k": "BF5B00"})

sprite("mote_con_huesillo", [
    "................",
    "...gggggggggg...",
    "...gWWWWWWWWg...",
    "...gLLLLLLLLg...",
    "...gLLLLLLLLg...",
    "...gLLPPPLLLg...",
    "...gLPPpPPLLg...",
    "...gLLPPPLLLg...",
    "...gLLLLLLLLg...",
    "...gLmLmmLmLg...",
    "...gmmmmmmmmg...",
    "...gmMmmMmmmg...",
    "...gmmmmmmmmg...",
    "...gggggggggg...",
    "................",
    "................",
], {"g": "CFD8DC", "W": "FFFFFF", "L": "A1661E", "P": "FFA726", "p": "E65100", "m": "FFF3D6", "M": "E0C9A0"})

sprite("volantin", [
    "........R.......",
    ".......RRR......",
    "......RRRRR.....",
    ".....RRRRRRR....",
    "....RRRRRRRRR...",
    "...WWWWWWWWWWW..",
    "....WWWWWWWWW...",
    ".....BBBBBBB....",
    "......BBBBB.....",
    ".......BBB......",
    "........B.......",
    "........s.......",
    ".......s.r......",
    "......s..w......",
    ".....s...b......",
    "....s...........",
], {"R": "D52B1E", "W": "FFFFFF", "B": "0039A6", "s": "8D6E63", "r": "D52B1E", "w": "EEEEEE", "b": "0039A6"})

sprite("trompo", [
    "................",
    ".......ss.......",
    ".......ss.......",
    ".....wwwwww.....",
    "....wWWWWWWw....",
    "...wWRRRRRRWw...",
    "...wWWWWWWWWw...",
    "....wWBBBBWw....",
    ".....wWWWWw.....",
    "......wWWw......",
    ".......wW.......",
    ".......mm.......",
    ".......m........",
    "................",
    "................",
    "................",
], {"s": "6D4C41", "w": "8D5A2B", "W": "D7A46A", "R": "E53935", "B": "1E88E5", "m": "9E9E9E"})

sprite("trompo_spinning", [
    "................",
    ".......ss.......",
    "...w...ss...w...",
    ".....wwwwww.....",
    "..w.wWRWRWWw.w..",
    "...wRWRWRWRWw...",
    "...wWBWRWBWRw...",
    "....wRWBWRWw....",
    ".....wWWWWw.....",
    "......wWWw......",
    ".......wW.......",
    ".......mm.......",
    "......c.m.c.....",
    ".....c.....c....",
    "................",
    "................",
], {"s": "6D4C41", "w": "8D5A2B", "W": "D7A46A", "R": "E53935", "B": "1E88E5", "m": "9E9E9E", "c": "E0E0E0"})

egg("pinguinini_spawn_egg", "B0BEC5", "607D8B", "212121", "FF9800", 21)
egg("sapito_sandiatti_spawn_egg", "43A047", "1B5E20", "E53935", "212121", 22)
egg("stretched_chicken_spawn_egg", "E0E0E0", "9E9E9E", "B71C1C", "212121", 23)
egg("grin_cube_spawn_egg", "2E2A3A", "15121C", "FFFFFF", "C62828", 24)
egg("quiltro_spawn_egg", "8D6E63", "5D4037", "D7B98E", "3E2723", 25)
egg("pudu_spawn_egg", "A1673C", "6D4528", "4E342E", "D7B98E", 26)

# --- Pingüinini Tostadorini (64x64)
rng = random.Random(31)
pin = Image.new("RGBA", (64, 64), (0, 0, 0, 0))


def toaster(face, x, y, w, h):
    if face == "top":
        if y in (1, 2, 4, 5) and 1 <= x <= w - 2:
            return "263238"
        return "CFD8DC"
    if face == "front":
        if y == h - 2 and 2 <= x <= w - 3:
            return "455A64"
        if 2 <= y <= 4 and x in (7, 8):
            return "FF7043" if y == 3 else "D84315"
    base = "B0BEC5" if (x + y) % 5 else "ECEFF1"
    if y == 0:
        return "ECEFF1"
    return base


def phead(face, x, y, w, h):
    if face == "front":
        if 1 <= x <= 4 and y >= 2:
            if y == 2 and x in (1, 4):
                return "000000"
            return "FFFFFF"
        if y == 2 and x in (1, 4):
            return "000000"
    return "1E1E1E" if rng.random() < 0.85 else "2C2C2C"


box(pin, 0, 0, 10, 9, 7, toaster)
box(pin, 34, 0, 1, 3, 2, lambda f, x, y, w, h: "212121")
box(pin, 0, 16, 6, 6, 6, phead)
box(pin, 24, 16, 2, 2, 2, lambda f, x, y, w, h: "FF9800" if y == 0 else "EF6C00")
box(pin, 32, 16, 1, 6, 3, lambda f, x, y, w, h: "1E1E1E")
box(pin, 0, 28, 3, 2, 4, lambda f, x, y, w, h: "FF9800")
pin.save(os.path.join(ENTITY, "pinguinini.png"))

# --- Sapito Sandiatti (64x32)
rng = random.Random(32)
sap = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def melon_body(face, x, y, w, h):
    if face == "top":
        return "2E7D32" if (x // 2) % 2 == 0 else "66BB6A"
    if face == "bottom":
        return "C5E1A5"
    if y == 0:
        return "2E7D32"
    if y == 1:
        return "F1F8E9"
    return "111111" if rng.random() < 0.08 else "E53935" if rng.random() < 0.8 else "EF5350"


def melon_head(face, x, y, w, h):
    if face == "front" and y == h - 1 and 1 <= x <= w - 2:
        return "8E1B1B"
    return melon_body(face, x, y, w, h)


box(sap, 0, 0, 7, 5, 8, melon_body)
box(sap, 0, 13, 7, 3, 6, melon_head)
box(sap, 30, 0, 2, 2, 2, lambda f, x, y, w, h: "000000" if f == "front" and x == 0 and y == 1 else "FFFFFF")
box(sap, 38, 0, 3, 4, 3, lambda f, x, y, w, h: "D32F2F" if y == h - 1 and f != "top" else "141414")
box(sap, 38, 7, 5, 1, 5, lambda f, x, y, w, h: "141414")
box(sap, 26, 13, 3, 2, 5, lambda f, x, y, w, h: "388E3C")
box(sap, 42, 13, 2, 3, 2, lambda f, x, y, w, h: "43A047")
sap.save(os.path.join(ENTITY, "sapito_sandiatti.png"))

# --- Pollo Estirado (64x32, misma UV que el pollo + cuello)
rng = random.Random(33)
sc = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def pale(face, x, y, w, h):
    return "E0E0E0" if rng.random() < 0.7 else "BDBDBD" if rng.random() < 0.8 else "F5F5F5"


def shead(face, x, y, w, h):
    if face == "front" and y == 1 and x in (0, 3):
        return "D50000"
    if face in ("right", "left") and y == 1 and x == 1:
        return "D50000"
    return pale(face, x, y, w, h)


box(sc, 0, 0, 4, 6, 3, shead)
box(sc, 14, 0, 4, 2, 2, lambda f, x, y, w, h: "424242")
box(sc, 0, 9, 6, 8, 6, pale)
box(sc, 34, 0, 3, 5, 3, lambda f, x, y, w, h: "6D4C41")
box(sc, 46, 0, 2, 12, 2, lambda f, x, y, w, h: "D7CCC8" if (y + x) % 4 else "A1887F")
sc.save(os.path.join(ENTITY, "stretched_chicken.png"))

# --- Cubo Sonriente (64x32)
rng = random.Random(34)
gc = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
GRIN = [
    "..........",
    "..........",
    "..KK..KK..",
    "..Kw..Kw..",
    "..........",
    ".RRRRRRRR.",
    "RTTTTTTTTR",
    "RTkTkTkTkR",
    ".RRRRRRRR.",
    "..........",
]


def grin(face, x, y, w, h):
    base = "2E2A3A" if rng.random() < 0.8 else "37324A"
    if face == "front":
        ch = GRIN[y][x]
        return {"K": "000000", "w": "FFFFFF", "R": "8E1B2A", "T": "F5F0E1", "k": "BDB8A8"}.get(ch, base)
    return base


box(gc, 0, 0, 10, 10, 10, grin)
gc.save(os.path.join(ENTITY, "grin_cube.png"))

# --- Quiltro (64x32)
rng = random.Random(35)
qt = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def scruffy(face, x, y, w, h):
    n = rng.random()
    if face == "bottom":
        return "D7B98E"
    return "8D6E63" if n < 0.55 else "795548" if n < 0.8 else "D7B98E"


def qhead(face, x, y, w, h):
    if face == "front" and y == 2 and x in (1, 4):
        return "1A1A1A"
    return scruffy(face, x, y, w, h)


box(qt, 0, 0, 6, 6, 10, scruffy)
box(qt, 32, 0, 6, 6, 5, qhead)
box(qt, 32, 11, 3, 3, 3, lambda f, x, y, w, h: "1A1A1A" if f == "front" and y == 0 and x == 1 else "D7B98E")
box(qt, 44, 11, 2, 2, 1, lambda f, x, y, w, h: "4E342E")
box(qt, 50, 11, 2, 6, 2, lambda f, x, y, w, h: "795548" if y < 5 else "D7B98E")
box(qt, 0, 16, 2, 6, 2, lambda f, x, y, w, h: "8D6E63" if y < 4 else "D7B98E")
qt.save(os.path.join(ENTITY, "quiltro.png"))

# --- Pudú (64x32)
rng = random.Random(36)
pd = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def pudu_fur(face, x, y, w, h):
    if face == "bottom":
        return "C9A27E"
    return "A1673C" if rng.random() < 0.75 else "8D5530"


def pudu_head(face, x, y, w, h):
    if face == "front" and y == 1 and x in (0, 3):
        return "111111"
    return pudu_fur(face, x, y, w, h)


box(pd, 0, 0, 5, 5, 8, pudu_fur)
box(pd, 26, 0, 4, 4, 4, pudu_head)
box(pd, 42, 0, 2, 2, 2, lambda f, x, y, w, h: "3E2723")
box(pd, 42, 4, 2, 1, 1, lambda f, x, y, w, h: "6D4528")
box(pd, 50, 0, 1, 2, 1, lambda f, x, y, w, h: "D7B98E")
box(pd, 0, 13, 2, 5, 2, lambda f, x, y, w, h: "4E342E" if y > 2 else "8D5530")
pd.save(os.path.join(ENTITY, "pudu.png"))
print("Texturas v1.1 generadas.")

# ============================================================================= trajes típicos (huaso / huasa)
EQ = os.path.join(ROOT, "textures", "entity", "equipment")
os.makedirs(os.path.join(EQ, "humanoid"), exist_ok=True)
os.makedirs(os.path.join(EQ, "humanoid_leggings"), exist_ok=True)
STRIPES = ["C62828", "C62828", "FFFFFF", "1565C0", "1565C0", "FFFFFF", "2E7D32", "F9A825", "C62828", "FFFFFF", "1565C0", "6D4C41"]


def straw(x, y):
    return "E6C77A" if (x + y) % 3 else "D4AF5A"


# --- Huaso: chupalla + manta + botas con espuelas
hz = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def chupalla(face, x, y, w, h):
    if face == "top":
        return straw(x, y)
    if face == "bottom":
        return None
    if y < 3:
        return straw(x, y)
    if y == 3:
        return "212121"
    return None


def manta(face, x, y, w, h):
    if face in ("top", "bottom"):
        return STRIPES[0]
    return STRIPES[y % len(STRIPES)]


def manta_arm(face, x, y, w, h):
    if face == "top":
        return STRIPES[0]
    if y < 6:
        return STRIPES[y % len(STRIPES)]
    if face == "bottom":
        return "FFFFFF"
    return "F5F5F5"


def botas(face, x, y, w, h):
    if face == "top":
        return None
    if face == "bottom":
        return "1A1A1A"
    if y >= 7:
        if face == "back" and y == h - 2 and x in (1, 2):
            return "CFD8DC"  # espuela
        return "2B2B2B" if y < h - 1 else "111111"
    return None


box(hz, 0, 0, 8, 8, 8, chupalla)
box(hz, 16, 16, 8, 12, 4, manta)
box(hz, 40, 16, 4, 12, 4, manta_arm)
box(hz, 0, 16, 4, 12, 4, botas)
hz.save(os.path.join(EQ, "humanoid", "huaso.png"))

hl = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def pantalon(face, x, y, w, h):
    if face == "top":
        return None
    return "37474F" if x % 4 else "263238"


def faja(face, x, y, w, h):
    if face in ("front", "back", "left", "right") and y >= h - 3:
        return "C62828" if y != h - 2 else "B71C1C"
    return None


box(hl, 0, 16, 4, 12, 4, pantalon)
box(hl, 16, 16, 8, 12, 4, faja)
hl.save(os.path.join(EQ, "humanoid_leggings", "huaso.png"))

# --- Huasa (china): vestido floreado con delantal blanco + falda + zapatitos
rng = random.Random(41)
ha = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def floral(x, y):
    n = rng.random()
    if n < 0.12:
        return "FFFFFF"
    if n < 0.18:
        return "FFEB3B"
    if n < 0.22:
        return "4CAF50"
    return "D32F2F"


def vestido(face, x, y, w, h):
    if face in ("top", "bottom"):
        return "D32F2F"
    if face == "front" and y >= 6 and 1 <= x <= w - 2:
        return "FAFAFA" if (x + y) % 5 else "E0E0E0"  # delantal
    return floral(x, y)


def manga(face, x, y, w, h):
    if face == "top":
        return "D32F2F"
    if y < 4:
        return "FFFFFF" if y == 3 else floral(x, y)
    return None


def zapatos(face, x, y, w, h):
    if face == "top":
        return None
    if face == "bottom":
        return "111111"
    if y >= h - 2:
        return "1A1A1A"
    return None


box(ha, 16, 16, 8, 12, 4, vestido)
box(ha, 40, 16, 4, 12, 4, manga)
box(ha, 0, 16, 4, 12, 4, zapatos)
ha.save(os.path.join(EQ, "humanoid", "huasa.png"))

hfl = Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def falda(face, x, y, w, h):
    if face == "top":
        return None
    if y < 7:
        if face == "front" and 1 <= x <= w - 2:
            return "FAFAFA"
        return floral(x, y)
    if y == 7:
        return "FFFFFF"  # vuelo de encaje
    return None


def cintura(face, x, y, w, h):
    if face in ("front", "back", "left", "right") and y >= h - 4:
        return floral(x, y) if face != "front" else "FAFAFA"
    return None


box(hfl, 0, 16, 4, 12, 4, falda)
box(hfl, 16, 16, 8, 12, 4, cintura)
hfl.save(os.path.join(EQ, "humanoid_leggings", "huasa.png"))

# --- íconos
sprite("chupalla", [
    "................",
    "................",
    "................",
    "................",
    "......ssss......",
    ".....sSSSSs.....",
    ".....SSSSSS.....",
    ".....kkkkkk.....",
    "..ssSSSSSSSSss..",
    ".sSSSSSSSSSSSSs.",
    "ssssssssssssssss",
    "................",
    "................",
    "................",
    "................",
    "................",
], {"s": "B8923A", "S": "E6C77A", "k": "212121"})
sprite("huaso_manta", [
    "................",
    "...rrrrrrrrrr...",
    "..rrrrrrrrrrrr..",
    ".rrrrrr..rrrrrr.",
    ".WWWWWWWWWWWWWW.",
    ".bbbbbbbbbbbbbb.",
    ".bbbbbbbbbbbbbb.",
    ".WWWWWWWWWWWWWW.",
    ".gggggggggggggg.",
    ".yyyyyyyyyyyyyy.",
    ".rrrrrrrrrrrrrr.",
    ".WWWWWWWWWWWWWW.",
    ".bbbbbbbbbbbbbb.",
    "..f.f.f.f.f.f.f.",
    "................",
    "................",
], {"r": "C62828", "W": "FFFFFF", "b": "1565C0", "g": "2E7D32", "y": "F9A825", "f": "8D6E63"})
sprite("huaso_pantalon", [
    "................",
    "...rrrrrrrrrr...",
    "...RRRRRRRRRR...",
    "...pppppppppp...",
    "...pppppppppp...",
    "...ppppPPpppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...pppp..pppp...",
    "...PPPP..PPPP...",
    "................",
    "................",
], {"r": "C62828", "R": "B71C1C", "p": "37474F", "P": "263238"})
sprite("huaso_botas", [
    "................",
    "................",
    "................",
    "...kkk....kkk...",
    "...kKk....kKk...",
    "...kKk....kKk...",
    "...kKk....kKk...",
    "...kKk....kKk...",
    "...kKkk...kKkk..",
    "..kKKKKk.kKKKKk.",
    "..kkkkkk.kkkkkk.",
    ".s.......s......",
    "s.s.....s.s.....",
    ".s.......s......",
    "................",
    "................",
], {"k": "111111", "K": "3E3E3E", "s": "CFD8DC"})
sprite("huasa_vestido", [
    "................",
    "...rrr....rrr...",
    "..rRRRrrrrRRRr..",
    "..rRwRRyRRRwRr..",
    "...rRRRRRRRRr...",
    "...rRgRWWRRRr...",
    "...rRRWWWWRyr...",
    "..rRRWWWWWWRRr..",
    "..rRwWWWWWWRRr..",
    ".rRRRWWWWWWRwRr.",
    ".rRyRWWWWWWRRRr.",
    "rRRRRWWWWWWRRRRr",
    "rRwRRRWWWWRRyRRr",
    "wwwwwwwwwwwwwwww",
    "................",
    "................",
], {"r": "8E1B1B", "R": "D32F2F", "w": "FFFFFF", "y": "FFEB3B", "g": "4CAF50", "W": "FAFAFA"})
sprite("huasa_falda", [
    "................",
    "....rrrrrrrr....",
    "....RRRRRRRR....",
    "...rRwRRWWRRr...",
    "...RRRRWWWRyR...",
    "..rRRgRWWWRRRr..",
    "..RRRRWWWWRRwR..",
    ".rRwRRWWWWRRRRr.",
    ".RRRRRWWWWWRRgR.",
    "rRRyRWWWWWWRRRRr",
    "RRRRRWWWWWWRwRRR",
    "wwwwwwwwwwwwwwww",
    "................",
    "................",
    "................",
    "................",
], {"r": "8E1B1B", "R": "D32F2F", "w": "FFFFFF", "y": "FFEB3B", "g": "4CAF50", "W": "FAFAFA"})
sprite("huasa_zapatos", [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "....kk....kk....",
    "...kKKk..kKKk...",
    "..kKKKKk.kKKKKk.",
    "..kkkkkk.kkkkkk.",
    "...k....k...k...",
    "................",
    "................",
    "................",
    "................",
], {"k": "111111", "K": "3E3E3E"})
sprite("panuelo", [
    "................",
    "..........wwww..",
    ".........wWWWWw.",
    "........wWWWWWw.",
    ".......wWWWWWw..",
    "......wWWWWWw...",
    ".....wWWWWWw....",
    "....wWWWWWw.....",
    "....wWWWWw......",
    "...wWWWWw.......",
    "...wWWWw........",
    "..wWWWw.........",
    "..hhw...........",
    ".hhh............",
    ".hh.............",
    "................",
], {"w": "BDBDBD", "W": "FFFFFF", "h": "E0AC69"})
print("Trajes típicos generados.")
