#!/usr/bin/env python3
"""Generate original, royalty-free celebration audio assets into app/src/main/res/raw/."""

import math
import os
import random
import struct
import wave

OUT_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "app", "src", "main", "res", "raw"
)
os.makedirs(OUT_DIR, exist_ok=True)

SR = 22050  # Clean compact sample rate for fast APK & crisp SoundPool playback


def clamp(v):
    return max(-1.0, min(1.0, v))


def write_wav(filename, samples, sr=SR, stereo=False):
    path = os.path.join(OUT_DIR, filename)
    with wave.open(path, "w") as wf:
        wf.setnchannels(2 if stereo else 1)
        wf.setsampwidth(2)
        wf.setframerate(sr)
        if stereo:
            raw = bytearray()
            for l, r in samples:
                raw += struct.pack("<hh", int(clamp(l) * 32767), int(clamp(r) * 32767))
            wf.writeframes(bytes(raw))
        else:
            raw = struct.pack(
                "<" + "h" * len(samples),
                *[int(clamp(s) * 32767) for s in samples]
            )
            wf.writeframes(raw)
    print(f"Generated {filename}: {os.path.getsize(path) / 1024:.1f} KB")


def normalize(samples, peak=0.92):
    m = max((abs(s) for s in samples), default=1.0)
    if m < 1e-6:
        return samples
    g = peak / m
    return [s * g for s in samples]


def generate_rocket_launch():
    random.seed(101)
    dur = 1.15
    n = int(SR * dur)
    samples = []
    phase = 0.0
    lp = 0.0
    hp_prev = 0.0
    prev_noise = 0.0
    for i in range(n):
        t = i / SR
        u = t / dur
        # Rising whoosh noise
        noise = random.uniform(-1.0, 1.0)
        hp = noise - prev_noise + 0.96 * hp_prev
        prev_noise = noise
        hp_prev = hp
        cutoff = 0.04 + 0.25 * (u ** 1.4)
        lp += cutoff * (noise - lp)
        # Whistle harmonic gliding upward then fading
        freq = 580.0 + 1350.0 * (u ** 1.2) + 40.0 * math.sin(2 * math.pi * 16 * t)
        phase += 2 * math.pi * freq / SR
        whistle = math.sin(phase) * 0.22 * (math.sin(math.pi * u) ** 0.7)
        # Sparkle hiss
        hiss = hp * 0.28 * (u ** 0.4) * (1.0 - max(0.0, (u - 0.78) / 0.22))
        env = min(1.0, u / 0.08) * math.exp(-max(0.0, u - 0.35) * 2.8)
        samples.append((lp * 0.9 + whistle + hiss) * env)
    write_wav("rocket_launch.wav", normalize(samples, 0.85))


def generate_explosion(filename, seed, dur, bass_start, bass_end, crackle_amt=0.15, decay_rate=3.4):
    random.seed(seed)
    n = int(SR * dur)
    samples = []
    phase = 0.0
    lp_body = 0.0
    lp_tail = 0.0
    for i in range(n):
        t = i / SR
        u = t / dur
        # Punchy sub-bass thump
        f = bass_end + (bass_start - bass_end) * math.exp(-t * 14.0)
        phase += 2 * math.pi * f / SR
        thump = math.sin(phase) * math.exp(-t * 6.5) * 1.15
        # Sharp transient pop
        noise = random.uniform(-1.0, 1.0)
        pop = noise * math.exp(-t * 48.0) * 1.3
        # Warm roar body with low-pass sweep
        c1 = 0.38 * math.exp(-t * 2.5) + 0.03
        lp_body += c1 * (noise - lp_body)
        body = lp_body * math.exp(-t * decay_rate) * 1.4
        # Distant canyon rumble tail
        lp_tail += 0.04 * (noise - lp_tail)
        tail = lp_tail * math.exp(-t * (decay_rate * 0.48)) * (1.0 - math.exp(-t * 10.0)) * 1.1
        # Optional sparkling fizz
        crackle = 0.0
        if crackle_amt > 0 and t > 0.12 and random.random() < 0.008 * (1.0 - u):
            crackle = random.uniform(-1.0, 1.0) * crackle_amt * 3.5 * math.exp(-t * 1.5)
        samples.append(thump + pop + body + tail + crackle)
    write_wav(filename, normalize(samples, 0.94))


def generate_crackle_cluster():
    random.seed(404)
    dur = 1.65
    n = int(SR * dur)
    samples = [0.0] * n
    # 34 crisp micro-pops spread across duration with decaying density
    for _ in range(38):
        pos = int((random.random() ** 1.35) * (n - 900))
        amp = random.uniform(0.35, 1.0)
        pop_len = random.randint(120, 480)
        freq = random.uniform(1800, 4800)
        ph = 0.0
        for j in range(pop_len):
            tj = j / SR
            ph += 2 * math.pi * freq / SR
            env = math.exp(-tj * 55.0)
            s = (random.uniform(-1.0, 1.0) * 0.75 + math.sin(ph) * 0.35) * env * amp
            samples[pos + j] += s
    write_wav("crackle_cluster.wav", normalize(samples, 0.90))


def bell_tone(t, freq, amp=1.0, decay=2.8):
    if t < 0:
        return 0.0
    env = min(1.0, t / 0.008) * math.exp(-t * decay)
    return amp * env * (
        0.58 * math.sin(2 * math.pi * freq * t)
        + 0.25 * math.sin(2 * math.pi * freq * 2.0 * t) * math.exp(-t * 1.4)
        + 0.12 * math.sin(2 * math.pi * freq * 3.01 * t) * math.exp(-t * 2.6)
        + 0.05 * math.sin(2 * math.pi * freq * 4.02 * t) * math.exp(-t * 4.0)
    )


def generate_countdown_chime():
    dur = 0.95
    n = int(SR * dur)
    samples = [bell_tone(i / SR, 880.0, 0.8) + bell_tone(i / SR, 1318.5, 0.45, 3.6) for i in range(n)]
    write_wav("countdown_chime.wav", normalize(samples, 0.88))


def generate_midnight_gong():
    dur = 3.8
    n = int(SR * dur)
    samples = []
    freqs = [130.81, 196.0, 261.63, 329.63, 392.0, 523.25, 659.25]
    amps = [0.65, 0.45, 0.55, 0.35, 0.42, 0.28, 0.18]
    decays = [0.75, 0.95, 1.0, 1.25, 1.35, 1.8, 2.2]
    for i in range(n):
        t = i / SR
        s = sum(bell_tone(t, f, a, d) for f, a, d in zip(freqs, amps, decays))
        # Shimmer chord swell
        swell = math.sin(math.pi * min(1.0, t / 0.25) / 2.0) * math.exp(-t * 0.65)
        s += 0.12 * math.sin(2 * math.pi * 1046.5 * t) * swell
        samples.append(s)
    write_wav("midnight_gong.wav", normalize(samples, 0.92))


def generate_celebration_music():
    """Original uplifting orchestral/celesta New Year loop (16 seconds, seamless stereo)."""
    bpm = 120.0
    beat = 60.0 / bpm  # 0.5s
    total_beats = 32   # 16 seconds seamless loop
    dur = total_beats * beat
    n = int(SR * dur)
    left = [0.0] * n
    right = [0.0] * n

    # Uplifting celebratory progression: C -> G -> Am -> F -> C -> G -> F -> G (4 beats each)
    chords = [
        [130.81, 196.00, 261.63, 329.63, 392.00],  # C
        [196.00, 246.94, 293.66, 392.00, 493.88],  # G
        [110.00, 164.81, 220.00, 261.63, 329.63],  # Am
        [174.61, 220.00, 261.63, 349.23, 440.00],  # F
        [130.81, 196.00, 261.63, 329.63, 523.25],  # Cmaj
        [196.00, 246.94, 293.66, 392.00, 587.33],  # G
        [174.61, 220.00, 261.63, 349.23, 523.25],  # Fmaj7
        [196.00, 246.94, 293.66, 392.00, 493.88],  # G
    ]

    # Joyful sparkling melody (beat_offset, freq, duration_beats)
    melody = [
        (0.0, 523.25, 1.0), (1.0, 659.25, 0.5), (1.5, 783.99, 1.0), (2.5, 659.25, 0.5), (3.0, 523.25, 1.0),
        (4.0, 587.33, 1.0), (5.0, 783.99, 1.0), (6.0, 987.77, 1.0), (7.0, 783.99, 1.0),
        (8.0, 880.00, 1.5), (9.5, 783.99, 0.5), (10.0, 659.25, 1.0), (11.0, 523.25, 1.0),
        (12.0, 698.46, 1.0), (13.0, 659.25, 0.5), (13.5, 587.33, 0.5), (14.0, 523.25, 1.0), (15.0, 440.00, 1.0),
        (16.0, 523.25, 1.0), (17.0, 659.25, 0.5), (17.5, 783.99, 0.5), (18.0, 1046.5, 1.5), (19.5, 987.77, 0.5),
        (20.0, 783.99, 1.0), (21.0, 880.00, 0.5), (21.5, 987.77, 0.5), (22.0, 1174.66, 1.0), (23.0, 987.77, 1.0),
        (24.0, 1046.5, 1.0), (25.0, 880.00, 1.0), (26.0, 698.46, 1.0), (27.0, 880.00, 1.0),
        (28.0, 783.99, 1.5), (29.5, 659.25, 0.5), (30.0, 587.33, 1.0), (31.0, 783.99, 1.0),
    ]

    # Warm stereo pad & bass
    for bar, chord in enumerate(chords):
        start_s = int(bar * 4 * beat * SR)
        bar_len = int(4 * beat * SR)
        bass_f = chord[0]
        for j in range(bar_len):
            idx = (start_s + j) % n
            t = j / SR
            u = j / bar_len
            pad_env = math.sin(math.pi * min(1.0, u / 0.12) / 2.0) * math.sin(math.pi * min(1.0, (1.0 - u) / 0.12) / 2.0)
            # Soft string pad
            pl = 0.0
            pr = 0.0
            for k, f in enumerate(chord[1:]):
                det = 1.0 + (0.003 if k % 2 == 0 else -0.003)
                val = math.sin(2 * math.pi * f * t) * 0.08 + math.sin(2 * math.pi * f * det * t) * 0.05
                val += 0.025 * math.sin(2 * math.pi * f * 2.0 * t)
                if k % 2 == 0:
                    pl += val * 0.85
                    pr += val * 0.45
                else:
                    pl += val * 0.45
                    pr += val * 0.85
            # Warm bass pulse per beat
            beat_t = (t % beat) / beat
            bass_env = math.exp(-beat_t * 3.8)
            bass = (math.sin(2 * math.pi * bass_f * t) * 0.22 + math.sin(2 * math.pi * bass_f * 2 * t) * 0.06) * bass_env
            left[idx] += pl * pad_env + bass
            right[idx] += pr * pad_env + bass

    # Sparkling arpeggiated celesta harp (every half beat)
    for step in range(total_beats * 2):
        bar = step // 8
        chord = chords[bar]
        note = chord[1 + (step % 4)] * (2.0 if (step % 8) >= 4 else 1.0)
        start_s = int(step * 0.5 * beat * SR)
        arp_len = int(0.85 * SR)
        pan = 0.25 + 0.5 * ((step % 4) / 3.0)
        for j in range(arp_len):
            idx = (start_s + j) % n
            t = j / SR
            val = bell_tone(t, note, 0.14, 4.4)
            left[idx] += val * (1.0 - pan * 0.5)
            right[idx] += val * (0.5 + pan * 0.5)

    # Lead golden chime melody
    for b_off, freq, b_dur in melody:
        start_s = int(b_off * beat * SR)
        note_len = int((b_dur * beat + 0.8) * SR)
        for j in range(note_len):
            idx = (start_s + j) % n
            t = j / SR
            val = bell_tone(t, freq, 0.25, 2.5)
            left[idx] += val * 0.88
            right[idx] += val * 0.92

    # Gentle celebratory kick pulse on beats 0, 2, 4... and shimmer shaker
    random.seed(2027)
    for b in range(total_beats):
        start_s = int(b * beat * SR)
        if b % 2 == 0:
            k_len = int(0.22 * SR)
            ph = 0.0
            for j in range(k_len):
                idx = (start_s + j) % n
                t = j / SR
                f = 48.0 + 95.0 * math.exp(-t * 28.0)
                ph += 2 * math.pi * f / SR
                k = math.sin(ph) * math.exp(-t * 14.0) * 0.18
                left[idx] += k
                right[idx] += k
        else:
            s_len = int(0.08 * SR)
            for j in range(s_len):
                idx = (start_s + j) % n
                t = j / SR
                sh = random.uniform(-1.0, 1.0) * math.exp(-t * 36.0) * 0.045
                left[idx] += sh * 0.7
                right[idx] += sh * 1.0

    # Normalize preserving stereo balance
    peak = max(max(abs(x) for x in left), max(abs(x) for x in right), 1e-6)
    gain = 0.88 / peak
    stereo = [(left[i] * gain, right[i] * gain) for i in range(n)]
    write_wav("celebration_music.wav", stereo, stereo=True)


if __name__ == "__main__":
    generate_rocket_launch()
    generate_explosion("boom_deep.wav", seed=201, dur=2.2, bass_start=115.0, bass_end=34.0, crackle_amt=0.10, decay_rate=2.5)
    generate_explosion("boom_medium.wav", seed=202, dur=1.6, bass_start=145.0, bass_end=46.0, crackle_amt=0.14, decay_rate=3.4)
    generate_explosion("boom_golden.wav", seed=203, dur=2.0, bass_start=130.0, bass_end=40.0, crackle_amt=0.28, decay_rate=2.9)
    generate_crackle_cluster()
    generate_countdown_chime()
    generate_midnight_gong()
    generate_celebration_music()
    print("All audio assets generated successfully.")
