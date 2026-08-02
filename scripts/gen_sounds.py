"""
Convierte los sonidos originales a lo que espera Minecraft:
OGG/Vorbis, mono y 44,1 kHz.

Los originales (wav/flac, estereo, a veces a 48 kHz) viven en scripts/sounds_src/
y no se distribuyen con el mod. Requiere `pip install soundfile numpy`.

Mono es obligatorio: un sonido estereo no se atenua con la distancia y se oye
igual de lejos que de cerca.
"""
import os

import numpy as np
import soundfile as sf

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "sounds_src")
DST = os.path.join(HERE, "..", "common", "src", "main", "resources",
                   "assets", "highcraft", "sounds")

TARGET_RATE = 44100

# Pico al que se normaliza todo, para que ninguno destaque sobre los demas.
TARGET_PEAK = 0.89

# Silencio que se recorta por los extremos, en fraccion del pico.
TRIM_THRESHOLD = 0.02

# Fundido en los extremos para que no chasquee al empezar o acabar.
FADE_MS = 12

SOUNDS = {
    "smoke_inhale": "smoke_inhale.wav",
    "smoke_exhale": "smoke_exhale.wav",
    "bong_bubble": "bong_bubble.wav",
    "rolling": "rolling.flac",
}


def to_mono(data):
    return data.mean(axis=1) if data.ndim > 1 else data


def resample(data, rate):
    """Remuestreo lineal. De sobra para efectos cortos."""
    if rate == TARGET_RATE:
        return data
    length = int(round(len(data) * TARGET_RATE / rate))
    source = np.linspace(0.0, len(data) - 1, num=length)
    return np.interp(source, np.arange(len(data)), data)


def trim_silence(data):
    peak = np.max(np.abs(data))
    if peak <= 0:
        return data
    loud = np.nonzero(np.abs(data) > peak * TRIM_THRESHOLD)[0]
    if not len(loud):
        return data
    return data[loud[0]:loud[-1] + 1]


def normalize(data):
    peak = np.max(np.abs(data))
    return data if peak <= 0 else data * (TARGET_PEAK / peak)


def fade(data):
    n = min(int(TARGET_RATE * FADE_MS / 1000), len(data) // 2)
    if n <= 0:
        return data
    ramp = np.linspace(0.0, 1.0, n)
    data[:n] *= ramp
    data[-n:] *= ramp[::-1]
    return data


def main():
    os.makedirs(DST, exist_ok=True)
    print("Convirtiendo a OGG/Vorbis mono 44,1 kHz:")

    for name, filename in SOUNDS.items():
        path = os.path.join(SRC, filename)
        if not os.path.exists(path):
            print(f"   {name}: falta {filename}, se omite")
            continue

        data, rate = sf.read(path, always_2d=True, dtype="float64")
        before = len(data) / rate

        audio = fade(normalize(trim_silence(resample(to_mono(data), rate))))

        out = os.path.join(DST, name + ".ogg")
        sf.write(out, audio, TARGET_RATE, format="OGG", subtype="VORBIS")

        after = len(audio) / TARGET_RATE
        size = os.path.getsize(out) / 1024
        print(f"   {name + '.ogg':<20} {before:.2f}s -> {after:.2f}s   {size:5.1f} KB")

    print("Hecho.")


if __name__ == "__main__":
    main()
