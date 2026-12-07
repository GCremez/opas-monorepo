# DESIGN.md — Opas

The design system for getopas.app and the Opas app, written for people and for AI agents that build UI.
The format follows the [awesome-design-md](https://github.com/VoltAgent/awesome-design-md) convention (nine sections, plain markdown).
Source of truth for values: `opas-mobile/src/lib/tokens.ts` (app) and the `:root` block of `docs/index.html` (web).
The living catalogue of every token, component, motion and screen is the **Atlas**, at `docs/atlas/index.html` (getopas.app/atlas/).

---

## 1. Visual Theme & Atmosphere

**A well-kept paper file, read at the kitchen table.** Warm paper, black ink, a pine-green accent for "you're fine" and ochre for "this has a date". Borders, not shadows. Editorial serif for the human voice, a quiet grotesk for the interface, monospace for facts.

The experience follows the user's feelings. Every screen and every scroll section belongs to one of five emotional states, and the visuals change with them:

| State | What the user feels | What the design does |
|---|---|---|
| **Dread** | "I can't read this, and it has a date in it." | **Ink** tone (night). Dense Finnish. The thread is an anxious tangle. |
| **Safety** | "Nobody sees my henkilötunnus." | Ink bars sweep over personal details before anything else happens. |
| **Clarity** | "Oh. That's all it says." | The text decodes into plain English. **The light comes on**: the page cross-fades from Ink to Paper. |
| **Control** | "I know what to do, and by when." | Dates lift off the page as chips. The countdown dial winds down to a check mark. |
| **Calm** | "I've got this. Next letter too." | Paper tone. The thread straightens into a path that ends at a destination pin. |

**The signature motif is the thread.** One ochre line runs through the whole website, drawn as you scroll. It starts as a scribble (anxiety) around the hero letter, runs down the margin, and ends at the destination pin above the waitlist ("Opas" means *guide*). The logo uses the same idea: a ring with a start node, an accent waypoint and an ochre destination.

Mood words: calm, honest, tactile, editorial, warm. Never: flashy, corporate, bureaucratic, "AI".

## 2. Color Palette & Roles

Two tones. **Paper** (light, default in the app) and **Ink** (dark). On the website the tone is narrative: Ink while the letter is unreadable, Paper once it makes sense. Colours are registered with `@property` so the whole page can cross-fade (1.1s, `cubic-bezier(.65,0,.35,1)`).

| Token | Paper | Ink | Role |
|---|---|---|---|
| `bg` | `#f2ede2` | `#16150e` | Page background |
| `surface` | `#eae3d3` | `#201e16` | Raised panel, card, chip |
| `surface-2` | `#e3dbc8` | `#2a2820` | Inset, input |
| `fg` | `#211e16` | `#ece6d8` | Primary text, primary button fill on web |
| `fg-soft` | `#4c473c` | `#b6ae9e` | Body copy, secondary text |
| `muted` | `#666054` | `#948e81` | Metadata, labels (AA on every surface) |
| `hairline` | `rgba(33,30,22,.12)` | `rgba(236,230,216,.13)` | Row dividers |
| `rule` | `rgba(33,30,22,.22)` | `rgba(236,230,216,.24)` | Section rules, outlines |
| `accent` (pine/sage) | `#35503f` | `#8fbb9f` | Positive: approved, done, primary app action |
| `warning` (ochre) | `#835817` | `#d8a552` | Deadlines, "action needed", the thread |
| `danger` (brick) | `#9c3a2c` | `#d5745f` | Urgent, destructive |
| `info` (slate) | `#42606f` | `#7fa0b3` | Neutral emphasis |
| `node` | `#cdbfa6` | `#6f6a5c` | Logo start point, disabled dots |
| `paper` (letter) | `#fbf8f1` | `#fbf8f1` | Physical letters. Always light, in both tones |

Rules: colour is never the only signal (pair it with an icon or a word). Ochre means *time*, pine means *fine*, brick means *now*. Do not introduce blue, purple or gradients.

## 3. Typography Rules

Three families, each with one job.

| Family | Job | Where |
|---|---|---|
| **Newsreader** (serif, opsz 6–72) | The human voice | Headlines, explanations, prose, the Finnish words in italic |
| **Instrument Sans** | The interface | Buttons, nav, labels, rows |
| **JetBrains Mono** | Facts | Dates, amounts, reference numbers, timestamps, small captions |

**Web scale** (fluid):

| Role | Size | Leading | Tracking |
|---|---|---|---|
| Hero H1 | `clamp(50px, 7.4vw, 118px)` Newsreader 500 | .94 | -0.045em |
| Section H2 | `clamp(38px, 5vw, 76px)` Newsreader 500 | .98 | -0.03em |
| Scene H2 | `clamp(34px, 4.2vw, 62px)` | 1.0 | -0.03em |
| Lead | `clamp(17px, 1.5vw, 21px)` Newsreader 400 | 1.5 | 0 |
| Body / UI | 15–16px Instrument Sans 400–600 | 1.5 | 0 |
| Data | 12.5–16px JetBrains Mono 400–500 | 1.4 | 0.02em |

**App scale**: display 32, title 24, prose 16/26, heading 17, body 15, body-sm 13, label 10.5 uppercase 0.18em, data 13 mono, meta 11 mono.

Rules: one italic accent phrase per headline at most, coloured `warning` on Ink and `accent` on Paper ("the *white envelope.*", "*carrying it.*"). Mono is used for small captions instead of tiny uppercase tracked eyebrows. UI text never under 12px.

## 4. Component Stylings

**Buttons.** Pill, min-height 52px on web (44px floor everywhere).
- `btn-main`: `fg` fill, `bg` text, an ochre 8px dot before the label that scales ×1.8 on hover. Magnetic on fine pointers (follows the cursor 22% / 34%, label 8% / 10%, springs back over 600ms).
- `btn-ghost`: transparent, 1px `rule` inset ring that turns `fg` on hover.
- App: `primary` (accent fill), `ghost`, `danger`.

**The letter (`.sheet`).** Always `paper` with ink text. Sized in container units (`cqw`) so wrapping is identical at every width. Letterhead with a 0.3cqw rule, address block, uppercase title, paragraphs, mono meta. Personal details are wrapped in `.pii`; their ink bar is a `::after` scaled by `--b` (0→1).

**Translation lens.** A circle `clip-path` over an English copy of the letter (pine-tinted paper `#e7ede3`). The ring echoes the logo: solid outer ring, dashed inner ring, a waypoint that orbits every 9s. It follows the pointer with a 0.11 lerp, drifts on a Lissajous path when idle, and moves to the tap point on touch. A "Show it all in English" button gives the same content without a pointer.

**Chips (extracted facts).** `surface`, radius 14, mono value + body label. Ochre value for deadlines, pine for amounts and dates that are fine. They fly from the highlighted word in the letter to their slot and settle with a small rotation (sticky-note feel).

**Notification card.** 40px icon tile + title + body + mono time. Stacks with depth: each older card moves down 74px, scales −4% and fades. The finished state has a 1.5px `accent` ring.

**Countdown dial.** Ring with 30 tick marks, an ochre progress arc and an odometer numeral (JetBrains Mono, digits roll continuously). Ends by cross-fading to a drawn check mark and "Sent. Filed under Kela."

**Timeline card (year).** Paper card, alternating ±0.9° rotation, straightens and lifts 6px on hover. Done = pine dot with ✓; due = ochre dot with "!" and a 2px ochre ring.

**Term pill (marquee).** Italic Newsreader Finnish word + mono meaning, 1px `rule` ring. Hover fills `surface` and turns the meaning ochre.

**Comparison row.** Three columns; the chatbot column is muted and gets a line drawn through it as the row enters; the Opas column has a pine dot.

**FAQ.** `details` with animated height (`::details-content`, `interpolate-size`), "+" rotates 45° and turns ochre when open.

**App components** (see the Atlas for live versions): Badge, Pill, BottomSheet, ConfirmSheet, Toast (centred pill), EmptyState/ErrorState, floating pill BottomTabBar with the scan circle, onboarding progress segments, LetterIllo / DeadlineIllo / LedgerIllo.

## 5. Layout Principles

- Max content width 1240px (web), gutter `max(20px, safe-area)`.
- Sections breathe: `clamp(110px, 13vw, 180px)` vertical padding for statements, `clamp(80px, 10vw, 140px)` for working sections.
- Two-column scenes: copy left (≤ 38ch), object right. Headlines ≤ 13ch so they break into strong lines.
- **Pinned scenes** (`.pin` + sticky `.stage`, height 230–460vh) carry the story; the scroll position *is* the timeline. Never more than one idea per scene.
- Alignment is left by default. Centre only the manifesto-scale moments (join, end card).
- App: one thumb, one tap. Scan is always in the bottom bar. Touch targets ≥ 44×44.

## 6. Depth & Elevation

Mostly flat: hierarchy comes from tone (bg → surface → surface-2) and hairlines, not shadows.
The exceptions are **physical objects**: paper letters, the phone and notifications. They get soft, long shadows (`0 40px 50px rgba(0,0,0,.35)` on Ink, `0 40px 50px rgba(33,30,22,.16)` on Paper) because they are things you could pick up.
A fixed paper-grain layer (SVG fractal noise, 7–9% opacity, overlay on Ink, multiply on Paper) sits over everything to keep surfaces tactile.
No glassmorphism, except the navigation bar's 14px blur once you scroll.

## 7. Do's and Don'ts

**Do**
- Start with the feeling, then show the product doing something about it.
- Use real-looking Finnish letters (Kela, Vero, Migri, DVV) with clearly fictional people and test-range identity codes (individual number 900–999, invalid check character).
- Animate meaning, not decoration: redaction = privacy, decoding = understanding, chips = extraction, countdown = relief, thread = guidance.
- Tie motion to scroll where it tells a story (scrub), and to time only for small reveals.
- Give every motion a reduced-motion fallback that shows the finished state.
- Keep the honest line visible: "Opas explains letters. It doesn't give legal advice."

**Don't**
- Gradient text, purple or blue accents, neon, glassmorphism cards, "AI sparkle" icons.
- The hero-metric template, testimonial walls with invented quotes, fake logos or user counts.
- Numbered section markers (01/02/03) or a tracked-caps eyebrow above every heading.
- Bureaucratic visual language (dense tables, tiny grey text).
- Motion that loops forever in the reader's eyeline (only the lens orbit and the marquee move unprompted, and both stop off-screen).
- Imply affiliation with Kela, Vero, Migri or DVV.

## 8. Responsive Behavior

| Breakpoint | Change |
|---|---|
| > 1180px | Read scene: chips land to the right of the letter. |
| ≤ 1180px | Chips land on the lower right of the letter. |
| ≤ 980px | Hero stacks: headline, then letter. Lens hint reads "Tap the letter for plain English." |
| ≤ 900px | Pinned scenes stack caption over object; chips land in a 2×2 grid under the letter; the dial sits above the copy; the film is full width. |
| ≤ 900px and ≤ 740px tall | Scene body copy hides, letter shrinks so everything stays in one screen. |
| ≤ 860px | Nav links hide; the waitlist pill stays. |
| ≤ 700px | Thread hugs a 9px margin, 1.4px stroke. |

Touch: the lens moves to the tap point and pauses its drift for 4s; the year scene stays scroll-driven; the marquee responds to scroll velocity on every device.
`prefers-reduced-motion`: no intro, no pinning (scenes render in their finished state), no marquee, the thread is fully drawn, the video doesn't autoplay and shows controls.

## 9. Agent Prompt Guide

When generating UI for Opas:

1. Read §2 and §3 first. Use only these colours and these three families.
2. Decide which emotional state (§1) the screen or section serves. Pick the tone from it: Ink for dread, Paper for everything after clarity.
3. Lead with what the user should *feel* and *do*, in plain English, short sentences. Then show the evidence (a letter, a date, a chip).
4. Facts go in JetBrains Mono. Finnish words go in Newsreader italic with a plain-English gloss next to them.
5. Motion tokens: fast 150ms, normal 250ms, slow 400ms, reveal 600–1000ms, arrival 1200ms. Easings: settle `cubic-bezier(.22,1,.36,1)` for things arriving, in-out `cubic-bezier(.65,0,.35,1)` for tone changes and camera moves.
6. Reuse the Atlas components before inventing new ones. If something new is needed, give it a paper-object metaphor (a sheet, a stamp, a sticky note, a filing tab) rather than a "UI card".
7. Check: AA contrast in both tones, 44px targets, reduced-motion fallback, no claims we can't back (no user numbers, no reviews, no affiliation). For a film, also check its sound (§10).

Example prompt: *"Build a pricing section for getopas.app in the Paper tone. Two plans (Free · now, Premium · later) as `surface` and outlined cards, Newsreader 58px prices, mono plan keys, hairline-separated feature rows, then an inverted `fg` invite bar with the magnetic `btn-main`. Headline 'Open your post *the day it arrives.*' with the italic phrase in pine. Reveal with the split-word rise."*

## 10. Sound

Every film has sound. Captions are burned in, so a film still works muted, but in the feed most people watch with sound on, and sound is where dread and relief are *felt*.
The kit is code, not samples: `marketing/sound/opas_sound.py` synthesises every sound, so there is nothing to licence and the same cue sheet always gives the same result. Hear every sound in the Atlas (Sound).

**Harmony: one key, two moods.** Everything is in D. Dread sits on **D minor** (F natural); relief sits on **D major** (F sharp). The root never moves, only the third: *the same letter, understood.*
The two beds follow the tone of the picture and switch at the exact frame Ink turns to Paper, with no crossfade:

| Bed | Tone | What it is |
|---|---|---|
| `dread` | Ink | A drone on D that beats against itself, a bowed minor third (D–F) that breathes, a thin high semitone, room tone, a clock ticking once a second. |
| `relief` | Paper | Dmaj9, Gmaj7, Bm7, A at 92 bpm (a bar each), a soft bass, and a sparse mallet line while the product is working. |

**Sonic logo.** The three dots of the mark, in the order they appear: **D5, A5, F♯5**, 130 ms apart, soft mallets with a slow tremolo over a D major bloom (`logo`). It closes every film. The F♯ is the "understood" note, so it comes last.

**Sound follows meaning**, like motion (§7):

| Moment | Sound | Moment | Sound |
|---|---|---|---|
| A letter arrives | `paper.land`, `paper.slide` | The light comes on | `light.on` (rolled D major) |
| A Finnish word lands | `dread.hit` (D against E♭) | A line turns into English | `decode`, `shimmer` |
| Dread in the body | `heartbeat`, `riser`, the clock | A highlight or underline | `pen` |
| The tangle is drawn | `scribble` | A chip lands in the list | `chip` (tuned: D, F♯, A plays a chord) |
| A detail is hidden | `marker` | Done, safe | `confirm`, `resolve` |
| Something moves | `whoosh.up/down/soft`, `swipe` | The end card | `logo` |

**Mix rules**
- Phone speaker first. Meaning lives between 300 Hz and 9 kHz; the sub is a bonus for headphones. Every low sound carries a mid-range layer a phone can play (the heartbeat's knock, the dread hit's slam).
- Every sound is calibrated to the same loudness through a phone speaker at 0 dB (`REF`, -18 dB), so a cue's gain states intent: musical moments +2 to +4, body sounds 0 to +2, paper and pen -2 to -8, moves -3 to -11.
- Nothing is louder than the logo. Dread is tension, never a jump scare.
- Master: -14 LUFS integrated, true peak -1.5 dB (two-pass loudnorm), AAC 192 kbps, 48 kHz. That is what TikTok, Reels and X play at.

**Cue sheets.** A film keeps its sound next to its animation timeline, as `window.SOUND` in the composition (`marketing/teaser/*.html`):
`{beds: [{name, from, to, ...}], cues: [[time, sound, gainDb, pan, {params}], ...]}`.
`node marketing/teaser/render.js word:viimeistaan tall` renders the film with its sound; add `audio` to re-score an existing MP4 without re-rendering frames. `python3 marketing/sound/opas_sound.py list` prints the library.

**Don't**
- Put trending or copyrighted music in our own files. If a post needs a platform sound, add it inside the app from the commercial library (business accounts can't use the general one).
- Autoplay sound on the website. Films start muted; sound starts only when the reader taps the sound button.
- Make the sound the only carrier of meaning. Everything heard is also seen.
