"""Genera los JSON de modelos/estados, idiomas y sonidos de TukiGames.

Uso: python3 tools/make_assets.py  (desde la raíz del proyecto; necesita numpy y ffmpeg)
"""
import json
import os
import subprocess
import tempfile
import wave

import numpy as np

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "tukigames")
NS = "tukigames"


def write(path, data):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


HANDHELD = ["knockback_stick", "bonk_hammer", "swap_wand", "murder_knife", "disguise_wand"]
GENERATED = ["fake_totem", "revolver", "tuki_coin", "vote_poop", "vote_meh", "vote_good", "vote_epic", "vote_legendary",
             "watcher_spawn_egg", "glitch_double_spawn_egg", "screaming_chicken_spawn_egg"]
BLOCKS = ["fragile_block", "checkpoint_block", "finish_block", "arena_block"]

for name in HANDHELD + GENERATED:
    parent = "minecraft:item/handheld" if name in HANDHELD else "minecraft:item/generated"
    write(f"models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{NS}:item/{name}"}})
    write(f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})

for name in BLOCKS:
    write(f"blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
    write(f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{name}"}})
    write(f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{name}"}})

# ----------------------------------------------------------------------------- idiomas
ES = {
    "itemGroup.tukigames.main": "TukiGames",
    "item.tukigames.knockback_stick": "Palo Empujador",
    "item.tukigames.knockback_stick.desc": "Cada golpe manda a volar a quien le pegues.",
    "item.tukigames.bonk_hammer": "Martillo Bonk",
    "item.tukigames.bonk_hammer.desc": "BONK. Lanza al objetivo al cielo (recarga 3 s).",
    "item.tukigames.swap_wand": "Varita de Intercambio",
    "item.tukigames.swap_wand.desc": "Clic derecho: cambias de lugar con lo que estés mirando.",
    "item.tukigames.fake_totem": "Tótem Trucho",
    "item.tukigames.fake_totem.desc": "Hace toda la animación de salvarte... y no hace nada.",
    "item.tukigames.murder_knife": "Cuchillo del Asesino",
    "item.tukigames.murder_knife.desc": "Murder Mystery: golpe mortal. Clic derecho para lanzarlo.",
    "item.tukigames.revolver": "Revólver del Detective",
    "item.tukigames.revolver.desc": "Clic derecho para disparar (recarga 2 s).",
    "item.tukigames.disguise_wand": "Varita de Disfraz",
    "item.tukigames.disguise_wand.desc": "Escondite: clic derecho en un bloque para convertirte en él.",
    "item.tukigames.tuki_coin": "Moneda Tuki",
    "item.tukigames.tuki_coin.desc": "Junta 10 en Murder Mystery para conseguir un revólver.",
    "item.tukigames.vote_poop": "Voto: Caca",
    "item.tukigames.vote_meh": "Voto: Meh",
    "item.tukigames.vote_good": "Voto: Bueno",
    "item.tukigames.vote_epic": "Voto: Épico",
    "item.tukigames.vote_legendary": "Voto: Legendario",
    "item.tukigames.vote.desc": "Build Battle: clic derecho para votar la construcción.",
    "item.tukigames.watcher_spawn_egg": "Huevo de El Vigía",
    "item.tukigames.glitch_double_spawn_egg": "Huevo de El Duplicado",
    "item.tukigames.screaming_chicken_spawn_egg": "Huevo de Pollo Dorado Gritón",
    "entity.tukigames.watcher": "El Vigía",
    "entity.tukigames.glitch_double": "El Duplicado",
    "entity.tukigames.screaming_chicken": "Pollo Dorado Gritón",
    "block.tukigames.fragile_block": "Bloque Frágil",
    "block.tukigames.checkpoint_block": "Bloque de Checkpoint",
    "block.tukigames.finish_block": "Bloque de Meta",
    "block.tukigames.arena_block": "Bloque de Arena de Juego",
    "subtitles.tukigames.chicken_scream": "Pollo gritando como loco",
    "subtitles.tukigames.watcher_ambient": "Susurros...",
    "subtitles.tukigames.watcher_vanish": "Algo desaparece",
    "subtitles.tukigames.glitch": "Sonido corrupto",
    "subtitles.tukigames.bonk": "¡BONK!",
    "subtitles.tukigames.revolver_shot": "Disparo",
    "subtitles.tukigames.correct": "¡Respuesta correcta!",
}
EN = dict(ES)
EN.update({
    "item.tukigames.knockback_stick": "Knockback Stick",
    "item.tukigames.knockback_stick.desc": "Every hit sends your target flying.",
    "item.tukigames.bonk_hammer": "Bonk Hammer",
    "item.tukigames.bonk_hammer.desc": "BONK. Launches the target into the sky (3 s cooldown).",
    "item.tukigames.swap_wand": "Swap Wand",
    "item.tukigames.swap_wand.desc": "Right click: swap places with whatever you look at.",
    "item.tukigames.fake_totem": "Fake Totem",
    "item.tukigames.fake_totem.desc": "Plays the whole life-saving animation... and does nothing.",
    "item.tukigames.murder_knife": "Murderer's Knife",
    "item.tukigames.murder_knife.desc": "Murder Mystery: one-hit kill. Right click to throw.",
    "item.tukigames.revolver": "Detective's Revolver",
    "item.tukigames.revolver.desc": "Right click to shoot (2 s cooldown).",
    "item.tukigames.disguise_wand": "Disguise Wand",
    "item.tukigames.disguise_wand.desc": "Prop Hunt: right click a block to become it.",
    "item.tukigames.tuki_coin": "Tuki Coin",
    "item.tukigames.tuki_coin.desc": "Collect 10 in Murder Mystery to get a revolver.",
    "item.tukigames.vote_poop": "Vote: Poop",
    "item.tukigames.vote_meh": "Vote: Meh",
    "item.tukigames.vote_good": "Vote: Good",
    "item.tukigames.vote_epic": "Vote: Epic",
    "item.tukigames.vote_legendary": "Vote: Legendary",
    "item.tukigames.vote.desc": "Build Battle: right click to vote.",
    "item.tukigames.watcher_spawn_egg": "Watcher Spawn Egg",
    "item.tukigames.glitch_double_spawn_egg": "Glitch Double Spawn Egg",
    "item.tukigames.screaming_chicken_spawn_egg": "Screaming Golden Chicken Spawn Egg",
    "entity.tukigames.watcher": "The Watcher",
    "entity.tukigames.glitch_double": "The Glitch Double",
    "entity.tukigames.screaming_chicken": "Screaming Golden Chicken",
    "block.tukigames.fragile_block": "Fragile Block",
    "block.tukigames.checkpoint_block": "Checkpoint Block",
    "block.tukigames.finish_block": "Finish Block",
    "block.tukigames.arena_block": "Arena Block",
    "subtitles.tukigames.chicken_scream": "Chicken screams wildly",
    "subtitles.tukigames.watcher_ambient": "Whispers...",
    "subtitles.tukigames.watcher_vanish": "Something vanishes",
    "subtitles.tukigames.glitch": "Corrupted noise",
    "subtitles.tukigames.revolver_shot": "Gunshot",
    "subtitles.tukigames.correct": "Correct answer!",
})
write("lang/en_us.json", EN)
for loc in ("es_es", "es_cl", "es_mx", "es_ar", "es_uy", "es_ve", "es_ec"):
    write(f"lang/{loc}.json", ES)

# ----------------------------------------------------------------------------- sonidos
SR = 44100
SOUNDS = {}


def env(n, attack=0.005, release=0.2):
    t = np.arange(n) / SR
    a = np.clip(t / attack, 0, 1)
    r = np.clip((n / SR - t) / release, 0, 1)
    return a * r


def save(name, sig, variants=None):
    sig = np.asarray(sig, dtype=np.float64)
    peak = np.max(np.abs(sig)) or 1
    sig = (sig / peak * 0.9 * 32767).astype(np.int16)
    out = os.path.join(ROOT, "sounds", name + ".ogg")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        path = tmp.name
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(sig.tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", path, "-c:a", "libvorbis", "-q:a", "5", out], check=True)
    os.remove(path)
    SOUNDS[name] = {"subtitle": f"subtitles.{NS}.{name}", "sounds": [f"{NS}:{name}"]}


rng = np.random.default_rng(1)


def saw(freq_curve):
    phase = np.cumsum(freq_curve) / SR
    return 2 * (phase % 1) - 1


def lowpass(x, alpha):
    y = np.zeros_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc += alpha * (v - acc)
        y[i] = acc
    return y


# Grito del pollo: "¡BA-GAAAAAAH!" con vibrato y ruido
n = int(SR * 0.95)
t = np.arange(n) / SR
f = np.where(t < 0.12, 520 + 900 * t, 1150 - 380 * np.clip(t - 0.12, 0, None)) * (1 + 0.06 * np.sin(2 * np.pi * 23 * t))
voice = saw(f) * 0.7 + np.sin(np.cumsum(f * 2) / SR * 2 * np.pi) * 0.3
voice = np.tanh(voice * 2.5)
voice *= np.where(t < 0.1, 1, np.where(t < 0.14, 0.25, 1))
voice += rng.normal(0, 0.12, n)
save("chicken_scream", lowpass(voice, 0.5) * env(n, 0.01, 0.35))

# Susurro del Vigía: zumbido grave + ruido filtrado que "respira"
n = int(SR * 2.6)
t = np.arange(n) / SR
drone = np.sin(2 * np.pi * 55 * t) * 0.5 + np.sin(2 * np.pi * 82.5 * t + 0.4 * np.sin(2 * np.pi * 0.7 * t)) * 0.3
whisper = lowpass(rng.normal(0, 1, n), 0.08) * (0.5 + 0.5 * np.sin(2 * np.pi * 3.1 * t) ** 2)
save("watcher_ambient", (drone + whisper * 1.2) * env(n, 0.4, 0.9))

# Desaparición: barrido de ruido hacia arriba
n = int(SR * 1.0)
t = np.arange(n) / SR
noise = rng.normal(0, 1, n)
sweep = np.sin(np.cumsum(200 + 2400 * t ** 2) / SR * 2 * np.pi)
save("watcher_vanish", (lowpass(noise, 0.05 + 0.5 * t.mean()) * 0.6 + sweep * 0.4) * env(n, 0.3, 0.25))

# Glitch: tonos digitales cortados
n = int(SR * 0.55)
sig = np.zeros(n)
pos = 0
while pos < n:
    seg = int(SR * rng.uniform(0.015, 0.05))
    freq = rng.choice([110, 220, 440, 880, 1760, 3520]) * rng.uniform(0.9, 1.1)
    tt = np.arange(min(seg, n - pos)) / SR
    tone = np.sign(np.sin(2 * np.pi * freq * tt)) if rng.random() < 0.6 else rng.normal(0, 1, len(tt))
    sig[pos:pos + len(tt)] = tone * rng.uniform(0.3, 1)
    pos += seg
sig = np.round(sig * 4) / 4
save("glitch", sig * env(n, 0.002, 0.05))

# Bonk: golpe de madera hueca
n = int(SR * 0.4)
t = np.arange(n) / SR
f = 260 * np.exp(-t * 6) + 140
knock = np.sin(np.cumsum(f) / SR * 2 * np.pi) * np.exp(-t * 14)
knock += 0.5 * np.sin(np.cumsum(f * 2.7) / SR * 2 * np.pi) * np.exp(-t * 30)
knock += rng.normal(0, 1, n) * np.exp(-t * 120) * 0.6
save("bonk", knock * env(n, 0.001, 0.1))

# Disparo
n = int(SR * 0.7)
t = np.arange(n) / SR
bang = rng.normal(0, 1, n) * np.exp(-t * 18)
thump = np.sin(2 * np.pi * (90 * np.exp(-t * 8) + 40) * t) * np.exp(-t * 10)
save("revolver_shot", np.tanh((lowpass(bang, 0.35) * 1.4 + thump) * 2) * env(n, 0.001, 0.3))

# Correcto: dos notas brillantes
n = int(SR * 0.5)
t = np.arange(n) / SR
n1 = np.sin(2 * np.pi * 1046.5 * t) * (t < 0.12)
n2 = np.sin(2 * np.pi * 1568 * t) * (t >= 0.12)
bell = (n1 + n2) * np.exp(-((t % 0.12) if False else t) * 4)
bell += 0.3 * np.sin(2 * np.pi * 3136 * t) * (t >= 0.12) * np.exp(-t * 8)
save("correct", bell * env(n, 0.002, 0.2))

with open(os.path.join(ROOT, "sounds.json"), "w", encoding="utf-8") as fp:
    json.dump(SOUNDS, fp, indent=2)
print("Assets generados:", len(HANDHELD + GENERATED), "ítems,", len(BLOCKS), "bloques,", len(SOUNDS), "sonidos")
