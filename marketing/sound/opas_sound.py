#!/usr/bin/env python3
"""
The Opas sound kit. Every sound is made here, in code: no samples, no licences,
and the same result every time (each sound is seeded by its name and its time).

  python3 marketing/sound/opas_sound.py mix cues.json 12.4 out.wav   mix a film's cue sheet
  python3 marketing/sound/opas_sound.py kit docs/sound                export the library as MP3s (the Atlas plays these)
  python3 marketing/sound/opas_sound.py list                          print every sound and what it is for

The system (see DESIGN.md, "Sound"):
  - One key, D. Dread sits on D minor (F natural). Relief sits on D major (F sharp).
    Same letter, same root note: only the third changes once you understand it.
  - The sonic logo is the three dots of the mark, played in the order they appear: D5, A5, F#5.
  - Mixed for a phone speaker: everything that matters lives between 150 Hz and 6 kHz,
    and the master is normalised to -14 LUFS, true peak -1.5 dB (what TikTok, Reels and X play at).

A cue sheet is JSON: {"beds": [{"name": "dread", "from": 0, "to": 4}, ...],
                      "cues": [[time, "sound.name", gain_db, pan, {params}], ...]}
Films keep theirs in window.SOUND, next to the animation timeline (marketing/teaser/*.html).
"""
import hashlib
import json
import os
import subprocess
import sys
import tempfile

import numpy as np
from scipy import signal
from scipy.io import wavfile

SR = 48000
TAU = 2 * np.pi


# ── helpers ──────────────────────────────────────────────────────────────────

def n_of(sec):
    return max(1, int(round(sec * SR)))


def time(n):
    return np.arange(n) / SR


def rng(key):
    return np.random.default_rng(int(hashlib.md5(str(key).encode()).hexdigest()[:8], 16))


def gain(db):
    return 10 ** (db / 20)


NOTES = {'C': 0, 'C#': 1, 'Db': 1, 'D': 2, 'D#': 3, 'Eb': 3, 'E': 4, 'F': 5, 'F#': 6, 'Gb': 6,
         'G': 7, 'G#': 8, 'Ab': 8, 'A': 9, 'A#': 10, 'Bb': 10, 'B': 11}


def hz(note):
    if isinstance(note, (int, float)):
        return float(note)
    name, octave = note[:-1], int(note[-1])
    return 440 * 2 ** ((12 * (octave + 1) + NOTES[name] - 69) / 12)


def fade(x, a=0.0, r=0.0):
    e = np.ones(len(x))
    if a > 0:
        k = min(len(x), n_of(a))
        e[:k] = np.sin(np.linspace(0, np.pi / 2, k)) ** 2
    if r > 0:
        k = min(len(x), n_of(r))
        e[-k:] *= np.cos(np.linspace(0, np.pi / 2, k)) ** 2
    return x * (e if x.ndim == 1 else e[:, None])


def decay(n, tau, attack=0.002):
    t = time(n)
    a = np.clip(t / attack, 0, 1) if attack > 0 else 1.0
    return a * np.exp(-t / tau)


def _sos(kind, f, order):
    return signal.butter(order, f, kind, fs=SR, output='sos')


def lowpass(x, f, order=2):
    return signal.sosfilt(_sos('lowpass', f, order), x, axis=0)


def highpass(x, f, order=2):
    return signal.sosfilt(_sos('highpass', f, order), x, axis=0)


def bandpass(x, lo, hi, order=2):
    return signal.sosfilt(_sos('bandpass', [lo, hi], order), x, axis=0)


def pink(n, r):
    w = np.fft.rfft(r.standard_normal(n))
    f = np.fft.rfftfreq(n, 1 / SR)
    f[0] = f[1]
    x = np.fft.irfft(w / np.sqrt(f), n)
    return x / (np.abs(x).max() + 1e-9)


def sweep_bp(x, f0, f1, q=1.0):
    """Band-pass with a cutoff that glides from f0 to f1 (a zero-delay state-variable filter)."""
    n = len(x)
    fc = f0 * (f1 / f0) ** (np.arange(n) / max(1, n - 1))
    g = np.tan(np.pi * np.clip(fc, 20, SR * .45) / SR)
    k = 1.0 / q
    a1 = 1 / (1 + g * (g + k))
    a2 = g * a1
    a3 = g * a2
    a1, a2, a3, xs = a1.tolist(), a2.tolist(), a3.tolist(), x.tolist()
    ic1 = ic2 = 0.0
    y = [0.0] * n
    for i in range(n):
        v3 = xs[i] - ic2
        v1 = a1[i] * ic1 + a2[i] * v3
        v2 = ic2 + a2[i] * ic1 + a3[i] * v3
        ic1, ic2 = 2 * v1 - ic1, 2 * v2 - ic2
        y[i] = v1
    return np.array(y)


def pan(x, p=0.0):
    """Equal-power pan for mono; balance for stereo. p from -1 (left) to 1 (right)."""
    a = (p + 1) * np.pi / 4
    if x.ndim == 2:
        return x * np.array([np.cos(a), np.sin(a)]) * np.sqrt(2)
    return np.stack([x * np.cos(a), x * np.sin(a)], 1)


def moving_pan(x, p0, p1):
    a = (np.linspace(p0, p1, len(x)) + 1) * np.pi / 4
    return np.stack([x * np.cos(a), x * np.sin(a)], 1)


def add(buf, x, at):
    x = x if x.ndim == 2 else pan(x)
    s = max(0, n_of(at) if at > 0 else 0)
    e = min(len(buf), s + len(x))
    if e > s:
        buf[s:e] += x[:e - s]


def place(*parts):
    """parts: (time, signal). Returns one mono or stereo signal holding them all."""
    stereo = any(p[1].ndim == 2 for p in parts)
    n = max(n_of(t) + len(x) for t, x in parts)
    out = np.zeros((n, 2)) if stereo else np.zeros(n)
    for t, x in parts:
        if stereo:
            add(out, x, t)
        else:
            s = n_of(t) if t > 0 else 0
            out[s:s + len(x)] += x
    return out


# ── instruments ──────────────────────────────────────────────────────────────

def mallet(note, dur=1.8, bright=1.0, trem=0.0):
    """A soft celesta / vibraphone strike: the voice of every 'understood' moment."""
    f = hz(note)
    n = n_of(dur)
    t = time(n)
    x = np.sin(TAU * f * t) * decay(n, 0.42 * dur, 0.002)
    x += 0.30 * bright * np.sin(TAU * f * 4.0 * t) * decay(n, 0.11, 0.001)
    x += 0.10 * bright * np.sin(TAU * f * 2.0 * t + .4) * decay(n, 0.22, 0.002)
    x += 0.04 * bright * np.sin(TAU * f * 6.8 * t) * decay(n, 0.035, 0.0005)
    if trem:
        x *= 1 - trem * (.5 - .5 * np.cos(TAU * 5.3 * t))
    return fade(x * 0.45, 0, 0.08)


def marimba(note, dur=0.9, key='m'):
    """A wooden 'tok', tuned: chips land on notes of the D major chord."""
    f = hz(note)
    n = n_of(dur)
    t = time(n)
    r = rng(key)
    x = (np.sin(TAU * f * t) * decay(n, 0.22, 0.001)
         + 0.35 * np.sin(TAU * f * 3.93 * t) * decay(n, 0.045, 0.0005)
         + 0.10 * np.sin(TAU * f * 9.2 * t) * decay(n, 0.012, 0.0003))
    click = highpass(r.standard_normal(n_of(0.004)), 2500) * 0.15
    x[:len(click)] += click * np.linspace(1, 0, len(click))
    return fade(x * 0.5, 0, 0.05)


def saw_voice(f, n, r):
    t = time(n)
    ph = r.uniform(0, TAU)
    v = np.zeros(n)
    for h in range(1, max(1, min(28, int(6500 / f))) + 1):
        v += np.sin(TAU * f * h * t + ph * h) / h
    return v


def pad(notes, dur, attack=0.8, release=1.2, cutoff=1500, detune=7, key='pad'):
    """Three detuned voices per note through a warm low-pass. Stereo."""
    n = n_of(dur)
    r = rng(key)
    out = np.zeros((n, 2))
    for note in notes:
        f = hz(note)
        for cents, p in ((-detune, -.7), (0, 0), (detune, .7)):
            out += pan(saw_voice(f * 2 ** (cents / 1200), n, r), p) * (0.6 if cents == 0 else 0.45)
    out = lowpass(out, cutoff, 2)
    return fade(out, attack, release) * 0.06 / max(1, len(notes) ** 0.5)


def thump(f0, f1, dur):
    n = n_of(dur)
    t = time(n)
    f = f1 + (f0 - f1) * np.exp(-t / 0.035)
    return np.sin(TAU * np.cumsum(f) / SR) * decay(n, dur / 3.2, 0.003)


def tick_sound(key, f=3200):
    """A clock tick: a bright click with a small wooden body under it."""
    r = rng(key)
    n = n_of(0.06)
    x = bandpass(r.standard_normal(n), f * .8, f * 1.25) * decay(n, 0.006, 0.0005)
    x += 0.5 * np.sin(TAU * f / 2 * time(n)) * decay(n, 0.010, 0.0005)
    x += 0.35 * np.sin(TAU * f / 4.1 * time(n)) * decay(n, 0.016, 0.001)
    return x * 0.6


# ── sounds (cues) ────────────────────────────────────────────────────────────

def s_paper_slide(key, dur=0.55):
    n = n_of(dur)
    r = rng(key)
    band = bandpass(pink(n, r), 1400, 7000)
    imp = np.zeros(n)
    k = r.poisson(140 * dur)
    imp[r.integers(0, n, k)] = r.uniform(.3, 1, k) * r.choice([-1, 1], k)
    crinkle = bandpass(np.convolve(imp, np.hanning(n_of(0.0015)), 'same'), 2000, 9000)
    shape = np.sin(np.pi * np.clip(time(n) / dur, 0, 1)) ** 1.4
    return (band * 0.5 + crinkle * 1.2) * shape * 0.6


def s_paper_land(key):
    r = rng(key)
    n = n_of(0.14)
    body = lowpass(r.standard_normal(n), 320) * decay(n, 0.03, 0.002) * 2.6
    body += 0.5 * thump(160, 90, 0.14)
    return place((0, body), (0.0, s_paper_slide(key + 'p', 0.16) * 0.5))


def s_paper_soft(key):
    return s_paper_slide(key, 0.3) * 0.5


def s_envelope_open(key):
    r = rng(key)
    n = n_of(0.4)
    x = sweep_bp(pink(n, r), 700, 3200, 1.4) * np.sin(np.pi * time(n) / 0.4) ** 1.2
    tuk = np.sin(TAU * 420 * time(n_of(0.05))) * decay(n_of(0.05), 0.01, 0.001) * 0.4
    return place((0, x * 1.4 + s_paper_slide(key + 'c', 0.4) * 0.4), (0.36, tuk))


def s_marker(key, dur=0.3):
    """A felt marker swipe: personal details being blacked out."""
    r = rng(key)
    n = n_of(dur)
    x = sweep_bp(pink(n, r), 1000, 2000, 0.9)
    rough = lowpass(r.standard_normal(n), 90)
    x *= 1 + 0.6 * rough / (rough.std() + 1e-9)
    return fade(x, 0.012, 0.07) * 0.9


def s_pen(key, dur=0.5):
    r = rng(key)
    n = n_of(dur)
    x = sweep_bp(pink(n, r), 2600, 3600, 2.0)
    rough = lowpass(r.standard_normal(n), 40)
    x *= np.clip(1 + 0.9 * rough / (rough.std() + 1e-9), 0, None)
    return fade(x, 0.02, 0.06) * 0.8


def s_scribble(key, dur=3.0):
    """Pen scratching: the tangle being drawn."""
    r = rng(key)
    parts, t = [], 0.0
    while t < dur - 0.1:
        d = r.uniform(.12, .35)
        parts.append((t, s_pen(f'{key}{t:.3f}', min(d, dur - t)) * r.uniform(.5, 1)))
        t += d + r.uniform(.03, .1)
    return place(*parts)


def s_whoosh(key, dur=0.6, up=True, width=0.5):
    r = rng(key)
    n = n_of(dur)
    f0, f1 = (300, 2800) if up else (2800, 300)
    x = sweep_bp(pink(n, r), f0, f1, 1.1) * np.sin(np.pi * time(n) / dur) ** 1.6
    return moving_pan(x * 1.2, -width, width)


def s_whoosh_down(key):
    return s_whoosh(key, 0.55, False)


def s_whoosh_soft(key):
    return s_whoosh(key, 0.7, True, 0.3) * 0.6


def s_swipe(key):
    return s_whoosh(key, 0.3, True, 0.4) * 0.8


def s_heartbeat(key):
    """Lub-dub. Saturated so a phone speaker can play it (pure low thumps vanish on phones)."""
    lub = np.tanh(thump(96, 54, 0.26) * 3.4)
    dub = np.tanh(thump(104, 60, 0.22) * 2.8) * 0.7
    body = lowpass(place((0, lub), (0.27, dub)), 1100)
    r = rng(key)
    k = n_of(0.05)
    knock = bandpass(r.standard_normal(k), 200, 700) * decay(k, 0.014, 0.001)  # the part a phone plays
    knock += 0.5 * np.tanh(3 * np.sin(TAU * 190 * time(k))) * decay(k, 0.018, 0.001)
    return place((0, body * 0.45), (0, knock * 2.6), (0.27, knock * 1.8))


def s_riser(key, dur=1.0):
    """Tension before the light. Ends abruptly: a breath of silence, then the light."""
    r = rng(key)
    n = n_of(dur)
    t = time(n)
    curve = (t / dur) ** 2.2
    x = sweep_bp(pink(n, r), 250, 5000, 1.6) * curve
    x += 0.05 * np.sin(TAU * np.cumsum(220 * 2 ** (t / dur * 0.58)) / SR) * curve
    return fade(x, 0, 0.025)


def s_dread_hit(key):
    """A Finnish word lands: a low hit and two notes a semitone apart."""
    r = rng(key)
    boom = lowpass(np.tanh(thump(88, 48, 0.9) * 3.0), 1000) * 0.35
    k = n_of(0.3)
    slam = bandpass(r.standard_normal(k), 160, 1100) * decay(k, 0.05, 0.001) * 0.9  # what a phone hears as the hit
    low = mallet('D3', 2.0, 1.0) * .5 + mallet('Eb3', 2.0, 1.0) * .4
    clash = mallet('D5', 2.2, .4) * .2 + mallet('Eb5', 2.2, .4) * .17
    return place((0, boom), (0, slam), (0, low), (0.01, clash))


def s_light_on(key):
    """The light comes on: a rolled D major chord. The F sharp is the 'understood' note."""
    r = rng(key)
    n = n_of(1.6)
    air = highpass(r.standard_normal(n), 3000) * decay(n, 0.45, 0.01) * 0.05
    return place((0, mallet('D5', 2.4, .5) * .7), (0.07, mallet('F#5', 2.4, .5) * .7),
                 (0.14, mallet('A5', 2.4, .5) * .55), (0, air), (0, mallet('D4', 2.4, .3) * .5))


def s_logo(key):
    """The sonic logo: the three dots of the mark, D5, A5, F#5, over a D major bloom."""
    bloom = pad(['D3', 'A3', 'D4', 'F#4'], 2.9, attack=0.03, release=2.2, cutoff=1800, key=key + 'b') * 0.7
    return place((0, mallet('D5', 2.6, .8, .12)), (0.13, mallet('A5', 2.6, .8, .12) * .85),
                 (0.26, mallet('F#5', 2.8, .8, .12) * .9), (0, bloom))


def s_confirm(key):
    return place((0, mallet('A5', 0.8, .6)), (0.09, mallet('D6', 1.0, .6) * .8))


def s_resolve(key):
    return place((0, pad(['D4', 'F#4', 'A4', 'D5'], 2.6, attack=.4, release=1.6, cutoff=2200, key=key) * .8),
                 (0.05, mallet('F#5', 2.0, .5) * .5))


def s_shimmer(key, dur=0.7, grains=6):
    r = rng(key)
    notes = ['D6', 'E6', 'F#6', 'A6', 'B6']
    return place(*[(r.uniform(0, dur * .8), pan(mallet(notes[r.integers(0, 5)], 0.6, .3) * r.uniform(.13, .2),
                                                  r.uniform(-.5, .5))) for _ in range(grains)])


def s_decode(key):
    return place((0, s_shimmer(key, 0.5, 4)), (0, pan(s_paper_slide(key + 'p', 0.22) * 0.25)))


def s_chip(key, note='F#5'):
    """A chip lands. Tuned, so a list of chips plays a chord."""
    return place((0, marimba(note, 0.9, key)), (0, mallet(note, 1.2, .3) * .25))


def s_tick(key):
    return tick_sound(key)


KIT_PARAMS = {'chip': {'note': 'F#5'}}

# name: (function, reverb send, what it is for)
SOUNDS = {
    'paper.slide': (s_paper_slide, .12, 'A letter slides in or out'),
    'paper.land': (s_paper_land, .1, 'An envelope or letter lands'),
    'paper.soft': (s_paper_soft, .15, 'A card appears'),
    'envelope.open': (s_envelope_open, .12, 'The flap opens'),
    'marker': (s_marker, .1, 'A personal detail is blacked out'),
    'pen': (s_pen, .12, 'An underline or highlight is drawn'),
    'scribble': (s_scribble, .15, 'The tangle of dread is drawn'),
    'whoosh.up': (s_whoosh, .2, 'Something rises into view'),
    'whoosh.down': (s_whoosh_down, .2, 'Something leaves'),
    'whoosh.soft': (s_whoosh_soft, .25, 'A gentle move'),
    'swipe': (s_swipe, .2, 'A screen changes'),
    'heartbeat': (s_heartbeat, .05, 'Dread, felt in the body'),
    'riser': (s_riser, .15, 'Tension right before the light'),
    'dread.hit': (s_dread_hit, .5, 'A frightening Finnish word lands'),
    'light.on': (s_light_on, .4, 'Ink turns to Paper: the moment it makes sense'),
    'logo': (s_logo, .35, 'The sonic logo: D5, A5, F#5'),
    'confirm': (s_confirm, .3, 'Done, safe, hidden'),
    'resolve': (s_resolve, .35, 'The exhale under a closing line'),
    'shimmer': (s_shimmer, .5, 'A meaning appears'),
    'decode': (s_decode, .45, 'A line turns into plain English'),
    'chip': (s_chip, .25, 'A date or task lands in the list (param: note)'),
    'tick': (s_tick, .1, 'A clock tick'),
}


# Calibration: at 0 dB cue gain every sound peaks at REF through a phone speaker (300 Hz to 9 kHz,
# 50 ms RMS), so a cue's gain in a cue sheet says only how loud it is meant to be, not how loud
# its recipe happens to come out. Phones are where these films are heard.
REF = -18.0
PHONE = signal.butter(4, [300, 9000], 'bandpass', fs=SR, output='sos')
_cal = {}


def phone_peak(x):
    m = x.mean(1) if x.ndim == 2 else x
    m = signal.sosfilt(PHONE, m)
    w = n_of(0.05)
    return 10 * np.log10(np.convolve(m ** 2, np.ones(w) / w, 'valid').max() + 1e-12)


def calibration(name):
    if name not in _cal:
        _cal[name] = REF - phone_peak(SOUNDS[name][0]('cal', **KIT_PARAMS.get(name, {})))
    return _cal[name]


# ── beds (music under a whole section) ───────────────────────────────────────

def bed_dread(dur, key='dread', clock=True, clock_from=0.5):
    """D minor, unresolved. A low drone that beats against itself, the minor third coming and going,
    a thin high semitone, room tone, and a clock."""
    n = n_of(dur)
    t = time(n)
    r = rng(key)
    # the sub only reaches headphones; what a phone plays is the saturated D3 and the bowed minor third
    x = 0.20 * np.sin(TAU * hz('D2') * t) + 0.12 * np.sin(TAU * hz('D2') * 1.006 * t + 1.0)
    x += 0.30 * np.tanh(2.6 * np.sin(TAU * hz('D3') * t)) * (0.7 + 0.3 * np.sin(TAU * 0.17 * t))
    x += 0.10 * np.sin(TAU * hz('A2') * t + .3)
    st = pan(lowpass(x, 1000) * 0.45)
    bow = pad(['D3', 'F3'], dur, attack=1.4, release=0.3, cutoff=1500, detune=9, key=key + 'bow')
    st += bow * (2.3 + 0.8 * np.sin(TAU * 0.29 * t + 1.2))[:, None]  # breathing
    edge = (np.sin(TAU * hz('D6') * t) + np.sin(TAU * hz('Eb6') * t)) * 0.022 * (.5 + .5 * np.sin(TAU * .21 * t + 2))
    st += pan(edge, 0.3)
    room = lowpass(pink(n, r), 700) * 0.05
    st += np.stack([room, np.roll(room, 911)], 1)
    st *= (0.55 + 0.45 * np.clip(t / dur, 0, 1) ** 1.5)[:, None]
    if clock:
        ct, i = clock_from, 0
        while ct < dur - 0.3:
            add(st, pan(tick_sound(f'{key}t{i}', 3200 if i % 2 == 0 else 2500) * 0.9, -.25 if i % 2 == 0 else .25), ct)
            ct += 1.0
            i += 1
    return fade(st, 1.2, 0.18)


PROG = [('D2', ['D3', 'A3', 'E4', 'F#4']), ('G2', ['G3', 'B3', 'D4', 'F#4']),
        ('B1', ['B2', 'F#3', 'A3', 'D4']), ('A1', ['A2', 'E3', 'A3', 'C#4'])]
ARP = [['D5', 'F#5', 'A5', 'E5'], ['B4', 'D5', 'F#5', 'G5'], ['F#5', 'D5', 'A5', 'B4'], ['E5', 'A5', 'C#5', 'E5']]


def bed_relief(dur, key='relief', bar=2.6, arp=None, fade_out=1.2):
    """D major, open. Dmaj9, Gmaj7, Bm7, A, a bar each at 92 bpm, a soft bass, and a sparse mallet line
    in the window arp=[from, to] (seconds into the bed)."""
    n = n_of(dur)
    out = np.zeros((n, 2))
    r = rng(key)
    t0, i = 0.0, 0
    while t0 < dur - 0.05:
        root, chord = PROG[i % 4]
        seg = min(bar + 0.9, dur - t0)
        add(out, pad(chord, seg, attack=0.06 if i == 0 else 0.7, release=0.9, cutoff=2400 if i == 0 else 2000,
                     key=f'{key}{i}'), t0)
        bt = time(n_of(seg))
        # a soft bass a phone can still follow: the root an octave up, lightly saturated, over a quiet sub
        bass = 0.45 * np.sin(TAU * hz(root) * bt) + 0.6 * np.tanh(1.8 * np.sin(TAU * hz(root) * 2 * bt))
        add(out, pan(lowpass(fade(bass, 0.3, 0.6), 700) * 0.055), t0)
        if arp:
            for j, pos in enumerate((0, 3, 4, 6)):
                at = t0 + pos * bar / 8
                if arp[0] <= at < arp[1]:
                    add(out, pan(mallet(ARP[i % 4][j], 1.4, .5) * gain(-15 + r.uniform(-2, 0)), r.uniform(-.4, .4)), at)
        t0 += bar
        i += 1
    return fade(out, 0, fade_out)


BEDS = {
    'dread': (bed_dread, .15, 'Ink: D minor drone, room tone and a clock'),
    'relief': (bed_relief, .25, 'Paper: D major chords and a soft mallet line'),
}


# ── mixing ───────────────────────────────────────────────────────────────────

def impulse(seconds=2.4, rt60=2.0, key='room'):
    """A warm room: decorrelated left and right tails that darken as they fade, with early reflections."""
    n = n_of(seconds)
    t = time(n)
    r = rng(key)
    ir = np.stack([r.standard_normal(n), r.standard_normal(n)], 1) * np.exp(-t / (rt60 / 6.91))[:, None]
    ir = lowpass(ir, 5200, 1)
    w = np.clip(t / seconds * 1.6, 0, 1)[:, None]
    ir = ir * (1 - w) + lowpass(ir, 1800, 2) * w
    ir = np.vstack([np.zeros((n_of(0.018), 2)), ir])
    for d, g in ((0.007, .5), (0.013, .35), (0.023, .3), (0.031, .22)):
        ir[n_of(d), 0] += g
        ir[n_of(d * 1.13), 1] += g
    return ir / np.sqrt((ir ** 2).sum(0)).max()


def mix(spec, duration):
    n = n_of(duration)
    dry = np.zeros((n, 2))
    send = np.zeros((n, 2))
    for b in spec.get('beds', []):
        fn, amount, _ = BEDS[b['name']]
        params = {k: v for k, v in b.items() if k not in ('name', 'from', 'to', 'gain')}
        x = fn(b['to'] - b['from'], key=f"{b['name']}{b['from']}", **params) * gain(b.get('gain', 0))
        add(dry, x, b['from'])
        add(send, x * amount, b['from'])
    for c in spec.get('cues', []):
        at, name = c[0], c[1]
        g = c[2] if len(c) > 2 else 0
        p = c[3] if len(c) > 3 else 0
        params = c[4] if len(c) > 4 else {}
        fn, amount, _ = SOUNDS[name]
        x = pan(fn(f'{name}@{at}', **params), p) * gain(g + calibration(name))
        add(dry, x, at)
        add(send, x * amount, at)
    wet = signal.fftconvolve(send, impulse(), axes=0)[:n]
    out = highpass(dry + wet * gain(-4), 50, 2)
    peak = np.abs(out).max()
    if peak > 0:
        out = out / peak * gain(-1)
    out = np.tanh(out * 1.4) / np.tanh(1.4)  # gentle glue
    return fade(out, 0.005, 0.04)


def write_wav(path, x):
    wavfile.write(path, SR, x.astype(np.float32))


def loudnorm(src, dst, target=-14.0, tp=-1.5):
    """Two-pass EBU R128 normalisation with ffmpeg, so every film plays at the same loudness."""
    measure = subprocess.run(['ffmpeg', '-hide_banner', '-i', src, '-af',
                              f'loudnorm=I={target}:TP={tp}:LRA=11:print_format=json', '-f', 'null', '-'],
                             capture_output=True, text=True, check=True).stderr
    m = json.loads(measure[measure.rindex('{'):measure.rindex('}') + 1])
    af = (f"loudnorm=I={target}:TP={tp}:LRA=11:measured_I={m['input_i']}:measured_TP={m['input_tp']}"
          f":measured_LRA={m['input_lra']}:measured_thresh={m['input_thresh']}:offset={m['target_offset']}:linear=true")
    subprocess.run(['ffmpeg', '-y', '-hide_banner', '-loglevel', 'error', '-i', src, '-af', af, '-ar', str(SR), dst],
                   check=True)


def render_mix(spec, duration, out_path, target=-14.0):
    with tempfile.TemporaryDirectory() as d:
        raw = os.path.join(d, 'raw.wav')
        write_wav(raw, mix(spec, duration))
        loudnorm(raw, out_path, target)


# ── the library, exported for the Atlas ──────────────────────────────────────

def export_kit(out_dir):
    os.makedirs(out_dir, exist_ok=True)
    items = [(name, {'cues': [[0.05, name, 0, 0, KIT_PARAMS.get(name, {})]]}, None) for name in SOUNDS]
    items += [('bed.dread', {'beds': [{'name': 'dread', 'from': 0, 'to': 8}]}, 8.0),
              ('bed.relief', {'beds': [{'name': 'relief', 'from': 0, 'to': 10.4, 'arp': [2.6, 9]}]}, 10.4),
              ('story', {'beds': [{'name': 'dread', 'from': 0, 'to': 5}, {'name': 'relief', 'from': 5, 'to': 13}],
                         'cues': [[1.2, 'heartbeat', -4], [2.6, 'heartbeat', -3], [4.0, 'riser', -10, 0, {'dur': 1.0}],
                                  [5.0, 'light.on', -2], [10.2, 'logo', -3]]}, 13.0)]
    for name, spec, dur in items:
        if dur is None:
            fn, _, _ = SOUNDS[name]
            dur = len(fn('kit', **KIT_PARAMS.get(name, {}))) / SR + 1.4
        with tempfile.TemporaryDirectory() as d:
            wav = os.path.join(d, 'x.wav')
            render_mix(spec, dur, wav, target=-18.0)
            mp3 = os.path.join(out_dir, name + '.mp3')
            subprocess.run(['ffmpeg', '-y', '-hide_banner', '-loglevel', 'error', '-i', wav, '-c:a', 'libmp3lame',
                            '-b:a', '128k', mp3], check=True)
        print('wrote', mp3)


def main(argv):
    if len(argv) >= 4 and argv[0] == 'mix':
        with open(argv[1]) as f:
            spec = json.load(f)
        render_mix(spec, float(argv[2]), argv[3])
        print('wrote', argv[3])
    elif len(argv) >= 2 and argv[0] == 'kit':
        export_kit(argv[1])
    elif argv[:1] == ['list']:
        for name, (_, _, what) in {**SOUNDS, **{'bed.' + k: v for k, v in BEDS.items()}}.items():
            print(f'{name:16} {what}')
    else:
        print(__doc__)
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
