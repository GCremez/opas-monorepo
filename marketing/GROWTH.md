# Opas growth and reach plan

How Opas gets found, gets tried, gets kept and gets talked about. It covers the website first, then social, outreach and partnerships, and the psychology that ties them to the product.
It builds on [`docs/launch-plan.md`](../docs/launch-plan.md) (positioning, pricing, beta metrics) and [`DESIGN.md`](../DESIGN.md) (the emotional journey and the design system).

Drafted 7 December 2026. Anything marked **verify** is a target or an assumption, not a checked fact.

---

## 1. The strategy in one line

**Be there at the moment of dread.** Someone gets a letter they can't read, and in the next ten minutes they google a Finnish word, post a photo in an expat group, or ask a friend. Every channel below aims at that moment, and every asset (site, film, posts) moves people the same way: **dread → safety → clarity → control → calm**.

What we sell is **relief**, not AI or translation. The proof is one sentence: *"Good news, and one thing to do."*

---

## 2. The psychology, from first touch to habit

| Stage | What they feel | What they need to believe | Lever (site / content) | Lever (app, later) |
|---|---|---|---|---|
| **Trigger** | Spike of dread: a letter, a Suomi.fi notification, a date | "This happens to everyone. It's not me." | Manifesto scene, "Words you'll stop fearing", relatable posts | Push: "New letter from Kela. Want it explained?" |
| **First look** | Sceptical, protective of their data | "It's safe, and it's made for Finland." | Redaction is the first thing shown, not a footnote. No affiliation claims | AI consent screen in plain words, before the first scan |
| **Aha** | Relief: "Oh. That's all it says." | "It understood *my* letter." | The lens, the decode scene, the teaser | Scan result: plain-English headline, then the one action |
| **Control** | Agency | "I won't forget, and I don't have to hold it in my head." | The countdown scene | Alerts, reminders 7/3/1 days before |
| **Habit** | Calm, a small pride in being organised | "My record lives here." | The year scene | Record, case timelines, files by authority |
| **Advocacy** | Wanting to help the next person | "My friend has the same problem." | Shareable word cards, the film | Share an explanation (with personal details still hidden) |

**The habit loop** (the core of retention):
1. **Trigger**: a letter arrives (external), later the Opas reminder (internal).
2. **Action**: share the PDF or scan it. It has to take under 15 seconds, so the Android share sheet (launch plan P1-1) is a growth feature, not a nice-to-have.
3. **Reward**: the exhale. Make it variable and honest: "Good news" / "One thing to do" / "Needs you this week". Never fake urgency.
4. **Investment**: every letter makes the record more valuable (cases, timelines, the next letter already has context). That's the switching cost against ChatGPT.

**Onboarding principles for the app** (to pick up when we turn to the app):
- Value before the account wall: let people see one explained example letter, ideally their own, before sign-up.
- Lead with safety, then wonder: consent → first scan → result. Three screens, not three slides of promises.
- End the first session on a closed loop ("Added to Alerts. Nothing else to do today.") rather than on a paywall.
- Ask for notifications *after* the first deadline is found ("Want a reminder before 30 Nov?"). That's when the request makes sense.

---

## 3. The website as a reach engine

The redesigned homepage is the destination. Reach comes from what surrounds it.

### 3.1 Search: own the words people panic-google

People search the Finnish word they don't understand, not "letter app". This is the biggest organic channel, and almost nobody serves it well in English.

- **Glossary pages** (`/words/viimeistaan/`, `/words/jaannosvero/`, …): one page per term with the meaning, what it usually asks of you, a short example line from a (fictional) letter, the official source link (InfoFinland, Kela, Vero, Migri), and a "Scan the letter it came in" CTA. Start with the 16 terms in the marquee, then grow to about 150. Schema: `DefinedTerm` plus `FAQPage`.
- **Letter-type pages** (`/letters/kela-asumistuki-paatos/`, `/letters/vero-jaannosvero/`, `/letters/migri-lisaselvityspyynto/`): "What this letter means, what to do, typical deadlines, how to reply". These match searches like "Kela letter in English" and "lisäselvityspyyntö Migri meaning".
- **Rules**: every factual claim links to the official source (launch plan P1-4). Never give legal advice. Review the pages yearly, because rules and dates change.
- **Languages**: English first, then Ukrainian and Russian (the second-largest and fastest-growing groups, per the launch plan), then Arabic and Spanish. One `hreflang` set per page.
- **Technical**: keep the homepage under 1.5 MB without the film (the video loads only when it's in view, `preload="none"`), keep LCP under 2.5s on 4G (the hero is text and HTML, no hero image), add every new page to `sitemap.xml`, and keep canonical URLs. The homepage now carries `VideoObject` schema and `og:video` so the teaser can show up in video results and link previews.

### 3.2 Conversion on the page

- The waitlist opens a Tally popup with hidden fields `utm_source`, `utm_campaign` and `placement` (nav, hero or join). Report conversion **by placement and by source**.
- **Events to track** (PostHog EU, already in the stack): `lens_moved`, `lens_show_all`, `scene_reached` (feel, read, count, year, why, film, join; fire once at 50% progress), `teaser_play`, `teaser_complete`, `faq_open` (with the question), `waitlist_click` (with placement). Scene drop-off shows which part of the story loses people.
- **First A/B tests** (one at a time, 2 weeks each, only once there's enough traffic): the hero headline ("Stop dreading the white envelope." vs "Every Finnish letter, explained in plain English."), and the CTA ("Join the waitlist" vs "Get your invite").
- **Waitlist → beta**: send an invite email within 24h of a spot opening, with a 20-second "your first letter" GIF. Target: more than 50% of invited people install (**verify** after the first cohort).

### 3.3 Link previews and shareability

- OG image: replace the static card with a still from the film's exhale moment (`/media/opas-teaser-square.jpg`), with a headline overlay.
- Every glossary page gets its own OG card (the word in Newsreader italic plus its meaning in mono), generated from one template, the same way the teaser is rendered.

---

## 4. Social: platforms, formats, cadence

**Rule zero:** help first. Most posts should be useful without Opas, and Opas is how you get that help faster.

| Platform | Why | Format | Cadence (first 90 days) |
|---|---|---|---|
| **TikTok, Instagram Reels, YouTube Shorts** | Expats and students discover there; the "word you'll stop fearing" format is native to short video | 9:16, 8–25s, captions burned in, our own sound (DESIGN.md §10); a platform sound only from the in-app commercial library | 4 a week, cross-posted |
| **Instagram carousels** | Saved and shared in DMs: "send this to your partner" | 5–7 slides: a letter, what it means, what to do, the deadline | 2 a week |
| **LinkedIn** | HR, relocation, universities: the B2B channel (launch plan V3), plus the founder story | Founder posts, the 1:1 film, "what new hires get in their first month" | 2 a week |
| **Reddit** (r/Finland, r/Helsinki and city subs) | Where people post "can someone translate this?" | Genuinely helpful answers. Mention Opas only where the rules allow and it fits; disclose that you make it | Daily check, no spam |
| **Facebook expat groups** (Helsinki, Tampere, Turku, Oulu, plus language communities) | The largest expat audience in Finland, older and family-heavy | Ask admins first. Offer a pinned "Finnish letter words" guide | 1–2 groups a week, admin-approved |
| **Threads / X** | Low priority. Founder build-in-public | Text and short clips | When there's news |

### Content pillars

1. **Word you'll stop fearing** (daily-ish): one Finnish word, its plain meaning, one example line. It feeds the glossary pages and works in every format. It's the reach engine.
2. **Letter of the week**: one fictional letter in a real format, decoded in 20 seconds using the site's lens and redaction motion. It ends with "Most letters are fine. Now you can tell which."
3. **The season**: what's landing in mailboxes this month (tax card around the turn of the year, the pre-filled tax return in spring, residual tax and refunds later in the year). **Verify the dates on vero.fi each year** before posting.
4. **The exhale**: short real stories from beta testers, only with written consent, never invented, no made-up quotes or numbers.
5. **Building Opas**: how personal details are hidden, why Finnish-specific matters, what we got wrong. Trust compounds.

### Production system

- **The teaser pipeline is the template.** `marketing/teaser/teaser.html` renders frame by frame with `render.js`. Add a `word.html` composition (word in, meaning out, 8 seconds) and a carousel exporter, and the weekly content becomes data (a CSV of words and letters) instead of manual editing.
- **Brand consistency**: Ink for the problem, Paper for the answer, ochre for dates, the thread as the transition. Follow DESIGN.md §7: no fake UI claims, no stock "stressed person" photos.
- **Captions** in English first. Test Ukrainian and Russian captions on the word series early, because those audiences are underserved.
- **Batching**: one 3-hour session a week gives 4 videos, 2 carousels and 2 LinkedIn posts.

---

## 5. Outreach and partnerships

Each item is a target to verify and contact, not a confirmed contact.

| Who | What they get | What we ask | Format |
|---|---|---|---|
| **University international offices and student unions** (Helsinki, Aalto, Tampere, Turku, Oulu, LUT, Jyväskylä, universities of applied sciences) | A free tool for the "I got a letter from Vero/Migri" questions they answer all year | A mention in orientation, newsletters and the arrival checklist; later a licence (launch plan) | Email plus a 1-page PDF; a free beta cohort for one student union |
| **Employers with international hires and relocation agencies** | Fewer "can you read my letter?" interruptions for HR; a better first month for new hires | A pilot: free seats for 3 months (launch plan P1-10) | LinkedIn plus a direct email to Head of People; the 1:1 film |
| **International House Helsinki and regional talent hubs, municipal immigrant advisory services** | A self-serve option for simple letters, freeing advisors for complex cases | Listing in resource lists; feedback on accuracy | Meeting; be clear it's not official and doesn't replace them |
| **Community organisations** (Ukrainian, Russian-speaking, Arabic-speaking, Filipino and other communities) | Help in their members' language (as it ships) | Feedback and a trusted introduction | In person or by video; free Premium for organisers |
| **Unions** with many international members | A member benefit | A newsletter feature, a member offer | Partnership email |
| **English-language media and creators in Finland** (English news services, expat newsletters, podcasts, "life in Finland" creators) | A story: "the app that explains Kela letters, made in Finland" | Coverage, an interview, a review | A press kit (film, stills, founder photo, fact sheet) |

### Outreach templates

**To a student union or international office**
> Subject: A free way for your international students to understand Kela, Vero and Migri letters
>
> Hi [name], I make Opas, a Finnish app that explains official letters in plain English. It hides personal details first, then shows what the letter means and what to do, by when. Your students can use it free during our beta. Could we add it to your arrival resources, or give one student cohort early access? A 20-second film: getopas.app/#film. [Your name], Crea8ivIQ

**To HR at an employer**
> Subject: Your international hires' first Kela and Migri letters
>
> Hi [name], new hires often bring HR their Finnish letters to read. Opas explains them in plain English and keeps every deadline. We're offering three-month pilots with free seats to a few employers. Would 15 minutes next week work?

**To a group admin**
> Hi [name], I'm building Opas, an app that explains Finnish official letters. Before posting anything, I wanted to ask: would a free, non-promotional "Finnish letter words" guide (PDF) be useful as a pinned post for your members? I'm happy to follow whatever rules you set.

---

## 6. Loops that grow on their own

1. **Share the explanation** (app): "Send this to someone" shares a card with the plain-English summary (personal details still hidden) and an "Explained by Opas" footer. Partners and housemates are the first referral audience.
2. **Waitlist priority**: everyone who joins gets a personal link, and three sign-ups through it move them up a cohort. It's simple to build with a referral code as a Tally hidden field.
3. **Glossary → app**: every word page ends with "Got a letter with this word? Scan it." Search traffic turns into installs.
4. **B2B seeding**: one employer or university pilot reaches hundreds of new arrivals a year, each of whom gets letters for years.
5. **Family**: one person in a household handles the letters. Make it easy to add a partner's letters (a later Premium feature to validate).

---

## 7. The first 90 days

| Weeks | Focus | Ship |
|---|---|---|
| **0–2 · Tease** | Build the waitlist | New homepage live. Teaser posted on Reels, TikTok, Shorts and LinkedIn. Start the "word" series (4 a week). Set up PostHog events. Make the 16 glossary pages. |
| **3–6 · Beta stories** | Prove the aha | Invite beta cohorts from the waitlist (launch plan §6: 20–50 people). Interview 5–10 testers. Post "letter of the week". Contact 5 student unions and 3 employers. |
| **7–10 · Public beta** | Open the doors, if the Sean Ellis score is ≥ 40% | Press kit and media outreach. Waitlist referral links. Letter-type pages (10). First Ukrainian or Russian captions. |
| **11–13 · Partnerships** | One pilot signed | A university or employer pilot. The "share explanation" card in the app. A review of channels by cost per activated user. |

Go/no-go stays as the launch plan sets it: **if testers aren't "very disappointed" without Opas, fix the product, not the marketing.**

---

## 8. Metrics

| Layer | Metric | Starting target (verify after 4 weeks) |
|---|---|---|
| Reach | Weekly site visitors, by source | Baseline in week 1 |
| Interest | Visitor → waitlist conversion | 4–8% overall, higher from glossary pages and partners |
| Story | Visitors reaching the join scene | > 35% |
| Activation | Invited → first letter explained within 24h | > 50% |
| Aha | First letter rated "clear" | > 85% |
| Retention | Second letter within 30 days (launch plan) | > 40% |
| Love | Sean Ellis "very disappointed" (launch plan) | ≥ 40% |
| Referral | Sign-ups from personal links / shares | > 15% of new sign-ups by week 13 |
| Content | Saves and shares per post (not views) | Rising week on week |

---

## 9. Guardrails

- Never imply affiliation with Kela, Vero, Migri, DVV or Suomi.fi. Logos and letterheads in content are clearly illustrative, with fictional people and test-range identity codes.
- No invented testimonials, user counts, ratings or press logos. Real quotes only with written consent.
- Privacy claims are exact: personal details are masked before the AI reads the text; the explanation service may process masked text outside the EU (as the privacy policy says).
- "Opas explains letters. It doesn't give legal advice." appears wherever a decision is discussed.
- Marketing email only with consent, as the Tally form already does. An unsubscribe link in every send.
- Be helpful in communities, disclose that you make Opas, and follow every group's rules.

---

## 10. Next actions

- [x] Review the new homepage, merge, and deploy (GitHub Pages serves `docs/`). Live since 7 December 2026.
- [x] Post the teaser on TikTok, Instagram Reels and X (7 December 2026).
- [x] Build the word-film template (`marketing/teaser/word.html`) and render the first four: viimeistään, toistaiseksi, jäännösvero, oikaisuvaatimus.
- [x] Build the "Letter of the week" template (`marketing/teaser/letter.html`) and render the first one (a Migri supplement request).
- [x] Schedule the first five films in Buffer, one a day per channel.
- [x] Give every film sound: the Opas sound kit (`marketing/sound/opas_sound.py`, DESIGN.md §10). All 12 renders now carry their own score at -14 LUFS; the five scheduled films go out with it. Only the teaser posted on 7 December is silent.
- [ ] Watch whether films with our own score hold viewers longer than the silent teaser did (TikTok and Reels retention at 3s and at the end).
- [ ] Add the PostHog events in §3.2 to the homepage.
- [ ] Render the next 12 word films. Add a word to `WORDS` in `word.html`, check its meaning against a dictionary or the authority's page, then run `node marketing/teaser/render.js word:<id> tall` and `square`.
- [ ] Publish the glossary pages, starting with the words that already have films.
- [ ] Draft and send the first 8 outreach emails (5 student unions, 3 employers).
- [ ] Prepare a press kit at `/press/` (film, stills, fact sheet, founder bio).

### Films so far

| Film | Vertical (TikTok, Reels) | Square (X, feeds) |
|---|---|---|
| Teaser, 23s | `docs/media/opas-teaser-vertical.mp4` | `docs/media/opas-teaser-square.mp4` |
| Word: viimeistään, 12s | `docs/media/opas-word-viimeistaan-vertical.mp4` | `…-square.mp4` |
| Word: toistaiseksi, 12s | `docs/media/opas-word-toistaiseksi-vertical.mp4` | `…-square.mp4` |
| Word: jäännösvero, 12s | `docs/media/opas-word-jaannosvero-vertical.mp4` | `…-square.mp4` |
| Word: oikaisuvaatimus, 12s | `docs/media/opas-word-oikaisuvaatimus-vertical.mp4` | `…-square.mp4` |
| Letter of the week: Migri supplement request, 19s | `docs/media/opas-letter-migri-vertical.mp4` | `…-square.mp4` |

Every film is also served at `https://getopas.app/media/<file>`, which is the link Buffer downloads from.
Every film has sound. A new film gets its score from the `window.SOUND` cue sheet in its composition when it is rendered; `node marketing/teaser/render.js <film> tall audio` re-scores one without re-rendering it.
