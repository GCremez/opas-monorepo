# AI capabilities and consumer-app patterns that could make Opas feel "wow" (feasibility for a small team)

Research date: 2026-12-15. Network note: direct fetches of elevenlabs.io, revenuecat.com, developers.openai.com and learn.microsoft.com were blocked in this research session, so those figures come from search-result snippets of the official pages or from third-party trackers. They are marked as such. Anthropic pricing was fetched directly from the official page.

Cost-model assumptions used in the per-use estimates below (these are my assumptions, not sourced facts): a typical official letter is about 1–2 pages, roughly 3–5k tokens; a chat turn sends about 8k input tokens (letter, retrieved case snippets and system prompt) and returns about 500 output tokens; a spoken plain-language explanation is about 2,000 characters.

---

## 1. "Ask your letter" chat grounded in the letter and case history (RAG with pgvector), citing the exact sentence

### Takeaway
This is the most feasible high-value feature. Anthropic's native Citations API returns the exact source sentence (`cited_text` plus character or page location) from documents you pass in. With prompt caching and Sonnet 5.5 or Haiku 5.5 pricing, one chat turn costs fractions of a cent to about 2 cents. The main risk is hallucination: grounding with retrieval reduces it but does not remove it.

### Cited Findings
- Current Claude API prices per million tokens (MTok), input/output: Sonnet 5.5 $2/$10, with cache hits at $0.10 (0.05x); Haiku 5.5 $0.10/$0.50 for prompts up to 100k tokens, rising to $0.50/$2.50 above 100k; Haiku 4.5 $1/$5; Opus 5.5 $4/$20. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)
- Prompt caching: a 5-minute cache write costs 1.25x base input and pays off after one cache read. A 1-hour write costs 2x and pays off after two reads. The Batch API is 50% off and stacks with caching. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)
- Claude 4.7 and later models use a newer tokenizer that produces about 30% more tokens for the same text. Budget for this. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)
- Pinning inference to the US with `inference_geo: "us"` adds a 1.1x multiplier. The page lists no EU-only first-party option, which matters for GDPR messaging. Bedrock and Google Cloud offer regional endpoints at a +10% premium. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)
- Citations API facts:
  - It returns `cited_text`, the exact quoted text, with a document index and a character or page location.
  - `cited_text` does not count toward output tokens.
  - Plain text and PDFs are split into sentences that can be cited.
  - Scanned PDFs with no extractable text cannot be cited, because image citations are not supported.
  - Citations must be enabled on all documents in a request or on none.
  - Anthropic says native citations pick relevant passages more often than prompt-based citation, but that comes from Anthropic's own evaluation, not an independent one.
  - Sources: [Claude Citations docs](https://platform.claude.com/docs/en/build-with-claude/citations); [Introducing Citations](https://anthropic.com/news/introducing-citations-api)
- Retrieval (RAG) still hallucinates in legal settings. In Stanford RegLab/HAI's preregistered benchmark of more than 200 queries, Lexis+ AI and Ask Practical Law AI gave misleading or false information on more than 1 in 6 queries, and Westlaw on about a third. Lexis+ AI was accurate on 65% of queries, Westlaw 41% and Practical Law 19%. RAG beat GPT-4 alone, but hallucinations remained "substantial". — [Stanford HAI](https://hai.stanford.edu/news/ai-trial-legal-models-hallucinate-1-out-6-queries); [arXiv 2405.20362](https://arxiv.org/pdf/2405.20362)
- Competitors that already offer ask, explain and reply features (all from app-store self-descriptions, none independently reviewed):
  - BriefAI (US letters): meaning, deadline and a reply draft.
  - xPlainly (German letters): "powered by Claude AI", German servers, 22 languages.
  - Postera (German letters): 16 languages, EU-hosted.
  - Mail Assistant: "Scan・Ask・Reply", 80+ languages.
  - Totoy: ChatGPT-based.
  - Sources: [BriefAI](https://apps.apple.com/us/app/-/id6757674090), [xPlainly Play](https://play.google.com/store/apps/details?id=app.xplainly), [Mail Assistant](https://apps.apple.com/us/app/-/id6741898310), [Totoy](https://apps.apple.com/py/app/totoy-ai-document-explainer/id6451316814?l=en-GB)

### Inferences
- What the user experiences: tapping "Ask" on a letter, then asking in Arabic, Russian or another language, for example "Do I have to pay this if I already appealed?" The answer comes in the user's language, and each claim has a highlighted quote from the Finnish original that the user can tap to scroll the scanned letter to that line.
- How to build it:
  - Pass the OCR text of the current letter as a Citations document.
  - Pass the top-k earlier letters in the same case, retrieved from pgvector, as more documents.
  - Cache the system prompt and the letter, so follow-up turns hit the cache.
  - Because Textract output is text, citations work. Scanned images passed straight in would not be citable, so always cite against the OCR text layer.
- Rough cost per chat turn, my arithmetic from official prices:
  - Sonnet 5.5, uncached (8k in, 500 out): about $0.016 + $0.005, roughly $0.02.
  - Sonnet 5.5, follow-up with the letter cached: about $0.006–0.008.
  - Haiku 5.5: about $0.001.
  - Even 100 Sonnet turns a month is about $1–2 per user, which fits under €5.99.
- Main differentiator: neither the explainer competitors nor generic ChatGPT see the whole case history. "Grounded in all your Kela letters from the past year" is the differentiator, and "tap to see the sentence" is the trust feature.
- Privacy: Presidio redaction before the LLM call conflicts with exact citations if names and IDs are replaced. Map citations back to the un-redacted original offsets on the server.

### Gaps
- No independent benchmark of Claude Citations accuracy on Finnish administrative text was found.
- No published conversion data for "chat with document" features in letter-explainer apps was found.
- Embedding model pricing was not researched. Anthropic does not sell embeddings, so the cost depends on the vendor chosen; it is likely negligible but unverified.

---

## 2. Voice: read-aloud in the user's native language (Finnish, Arabic, Somali, Ukrainian, Russian) and voice questions

### Takeaway
Read-aloud is cheap: about $0.03–0.20 per explanation at the list prices found. It suits users with low literacy. Somali is the weak link. ElevenLabs and some smaller vendors claim Somali support, Meta's open MMS has a Somali checkpoint, and Azure, Google and Polly Somali support was not confirmed. Test listening quality with native speakers before promising Somali voice.

### Cited Findings
- ElevenLabs API, from official-page snippets: Flash/Turbo about $0.05 per 1k characters (the English page snippet shows $0.04) and Multilingual v2/v3 about $0.10 per 1k characters. On self-serve plans, Flash uses 0.5 credits per character. Third-party trackers disagree, giving $0.024/$0.048 or $0.06/$0.12 by tier. — [ElevenLabs API pricing](https://elevenlabs.io/pricing/api) (fetch blocked; figures from search snippets); [puter.com tracker, Jun 2026](https://developer.puter.com/tutorials/elevenlabs-api-pricing/)
- ElevenLabs lists Somali among its 90+ languages. This is a vendor marketing claim. — [ElevenLabs Somali TTS](https://elevenlabs.io/text-to-speech/somali)
- OpenAI gpt-4o-mini-tts costs $0.60/MTok text input and $12/MTok audio output. The commonly quoted estimate is about $0.015 per minute; that figure is from March 2025 and is unofficial. — [OpenAI model page](https://developers.openai.com/api/docs/models/gpt-4o-mini-tts); [Neowin, Mar 2025](https://www.neowin.net/news/openai-announces-next-generation-audio-models-to-power-voice-agents/)
- OpenAI pricing page, from search snippet: gpt-live-1 voice sessions at $0.05 per minute and gpt-realtime-translate (live translation) at $0.034 per minute. I could not verify these by direct fetch. — [OpenAI pricing](https://developers.openai.com/api/docs/pricing)
- Google Cloud Chirp 3 HD: most pricing pages show $30 per 1M characters. One localized page shows $4 per 1M, a conflict. Google cites 380+ voices across 75+ languages and variants; Finnish and Somali coverage was not confirmed. — [Google TTS pricing](https://cloud.google.com/text-to-speech/pricing)
- Amazon Polly Neural (the most natural option if Opas stays AWS-native): $16 per 1M characters on the English page, with some localized pages showing $19.20. The free tier is 1M neural characters a month for 12 months. Neural voices cover 36 languages and variants, including Arabic (Gulf, ar-AE); Finnish, Russian and Ukrainian neural voices were not confirmed. — [Polly pricing](https://aws.amazon.com/polly/pricing/); [Polly neural voices](https://docs.aws.amazon.com/polly/latest/dg/NTTS-main.html)
- Azure Speech: the free tier includes 0.5M neural characters a month, and HD voices are priced separately. Dollar figures did not render in the results, and Somali voice availability was not confirmed. — [Azure Speech pricing](https://azure.microsoft.com/en-us/pricing/details/speech/)
- Meta MMS has an open-weights Somali VITS TTS checkpoint on Hugging Face; no quality metrics are published. — [MMS Somali TTS](https://huggingface.co/maanka2/mms-tts-som)

### Inferences
- What the user experiences: a play button on every explanation that reads it in the user's language, plus "hold to ask" for voice questions. Speech-to-text, then the Section 1 chat, then optional text-to-speech.
- Cost per 2,000-character explanation at list prices:
  - Polly Neural: about $0.03.
  - Google Chirp 3 HD: about $0.06.
  - ElevenLabs Flash: about $0.08–0.10.
  - ElevenLabs Multilingual: about $0.20.
- Cache the generated audio per letter and language, so replays cost nothing.
- A €5.99 tier can absorb dozens of listens a month on any vendor. ElevenLabs Multilingual is the costliest; a fair-use cap such as 30 listens a month would be prudent.
- Recommendation: a hybrid. Use a cheap AWS or Google voice for major languages, and ElevenLabs for Somali, Dari and other languages the cloud vendors do not cover. Run a native-speaker listening test for each language before launch, especially Somali and Finnish. Finnish matters for the phone-prep phrases in Section 3.
- Speech-to-text prices for voice questions (Whisper or gpt-4o-transcribe, ElevenLabs Scribe, AWS Transcribe) were not captured. Somali speech-to-text quality is a known weak spot for most vendors (my inference, unverified).
- Evidence on how voice affects conversion is indirect (see Section 7). Duolingo's AI Video Call is the best public example of a voice feature used as a paywall hook, and its unit cost fell sharply.

### Gaps
- Exact Azure prices and Somali/Ukrainian voice lists (learn.microsoft.com was blocked).
- OpenAI per-minute speech-to-text prices (blocked).
- No independent Somali or Finnish TTS quality comparison was found; only vendor marketing.

---

## 3. Phone-call preparation (Finnish script and key phrases) versus a live interpreter mode

### Takeaway
A pre-call script is cheap, safe and feasible: a few cents per script, plus optional text-to-speech so users can rehearse pronunciation. A live interpreter mode is now technically possible through realtime speech APIs, but it is risky. It needs a VoIP or phone stack and recording consent, translation errors could reach a caseworker in real time, and Kela already provides free interpretation. A "live interpreter" is not a good first Premium hook.

### Cited Findings
- Kela's customer service runs in Finnish, Swedish and English. Kela provides interpretation, either instant interpretation or public service interpreting, when staff agree it is needed, and pays for it in the cases it covers. Customers cannot book an interpreter themselves. — [Kela: Do you need an interpreter?](https://www.kela.fi/interpretation); [Kela news](https://www.kela.fi/news/customers-who-speak-foreign-languages-can-contact-kela-through-instant-interpretation-or-public-service-interpreting); [Kela other languages](https://www.kela.fi/otherlanguages)
- Migri's telephone service lets callers choose Finnish, Swedish or English. This is from a 2020 press release and is old, so verify it. — [Migri telephone service (2020)](https://migri.fi/en/-/our-telephone-service-has-new-features)
- Apple's iOS 26 Live Translation for phone calls supports one-to-one calls in English (UK and US), French, German, Brazilian Portuguese and Spanish. Apple announced an expansion to Italian, Japanese, Korean and Chinese; Finnish and Arabic were not listed. It needs Apple Intelligence on an iPhone 15 Pro or later. — [MacRumors](https://www.macrumors.com/how-to/ios-26-translate-phone-calls-real-time/); [Apple Newsroom, Sep 2025](https://www.apple.com/ae/newsroom/2025/09/new-apple-intelligence-features-are-available-today/)
- OpenAI lists gpt-realtime-translate at $0.034 per minute (search snippet; not verified by direct fetch). — [OpenAI pricing](https://developers.openai.com/api/docs/pricing)

### Inferences
- What the user experiences with call preparation:
  - "Prepare my call to Kela": a one-page script with their reference number, the question in simple Finnish, the expected answers, and phrases such as "Voisitteko puhua hitaammin?" (could you speak more slowly?) and "Tarvitsen tulkin" (I need an interpreter).
  - Audio for each phrase, so they can rehearse.
  - A note-taking screen after the call that feeds the case timeline.
- Telling users "you have the right to ask Kela for an interpreter" is high-value, free and accurate. That makes call preparation complementary to the agencies' own help rather than competing with it.
- Cost of call preparation: about $0.01–0.03 of model cost, plus text-to-speech for a few short phrases. That is negligible.
- Live interpreter: Apple does not yet cover Finnish, so a third-party realtime API is the only route. It would need a bridged calling setup (two-party VoIP, or speakerphone with the app listening), consent handling and latency tuning. That is significant engineering for a small team, with high reputational risk if a mistranslation causes a missed obligation.
- A middle ground is "live caption and translate" on speakerphone: listen only, show a Finnish transcript plus a translation on screen. It is lower risk, but still a later feature.

### Gaps
- Whether Kela or Migri currently offer phone service in Russian, Arabic or Somali was not found.
- The legality and consent requirements for recording or transcribing calls with Finnish authorities were not researched.

---

## 4. Auto-filling official forms and PDFs; appeal letters (oikaisuvaatimus); "check my reply before I send it"

### Takeaway
A Finnish-language reply checker (grammar, tone, missing facts and reference number, highlighted against the original letter) and appeal letters built from a template are cheap and feasible with Claude. They are strong Premium candidates because they produce a deliverable users would otherwise pay a helper for. Auto-filling official PDFs is harder: forms vary, many Kela and Migri processes are online-only, and errors carry legal risk. Start by pre-filling fields the user can copy, not by submitting.

### Cited Findings
- Competitors already offer reply drafts: BriefAI ("AI reply drafts to review before sending") and Mail Assistant ("Scan・Ask・Reply"). — [BriefAI](https://apps.apple.com/us/app/-/id6757674090); [Mail Assistant](https://apps.apple.com/us/app/-/id6741898310)
- ImmiGuide, a USCIS form helper, shows that form-help apps exist as a category in the US immigration market. — [ImmiGuide](https://apps.apple.com/us/app/-/id6761538383)
- Retrieval-grounded legal AI still produced wrong or misleading output in a meaningful share of queries (more than 1 in 6, up to about a third), which supports keeping a human in the loop for appeals. — [Stanford HAI](https://hai.stanford.edu/news/ai-trial-legal-models-hallucinate-1-out-6-queries)

### Inferences
- How to build it:
  - Store the appeal template structure for each authority: decision date, decision number, what the user wants changed, grounds, attachments, and the appeal deadline (often 30 days for Kela decisions; verify for each authority).
  - Claude fills the template from the decision letter and the user's answers.
  - Citations tie every factual claim in the draft to the decision text.
  - The reply checker uses Sonnet 5.5 with a rubric: register (polite and formal), required identifiers present, consistency with the letter's facts, and a plain-language back-translation shown in the user's language.
- Cost: one draft or check is about 5–10k input tokens and 1–2k output, roughly $0.02–0.04 on Sonnet 5.5.
- Legal risk: present the output as "a draft you send yourself", not as legal representation. Always show the deadline and the right to free help from the authority or legal aid (oikeusapu). The regulatory status of AI-assisted appeal drafting in Finland was not researched (see Gaps).
- Value: "check my Finnish reply" is a low-risk, high-frequency feature and good for retention. Appeal generation is high-stakes but very valuable; it fits Premium with careful guardrails.

### Gaps
- Finnish legal or regulatory constraints on AI-generated appeal letters, and EU AI Act classification, were not researched.
- Machine-readability and fillability of Kela, Migri and Vero PDF forms was not researched.

---

## 5. Proactive intelligence: matching new letters to cases, contradiction detection, "what's likely next", smart reminders

### Takeaway
Matching a new letter to an existing case is the easiest "magic" feature: embedding similarity plus extracted identifiers and an LLM check. It should be free, because it makes the core product work. Contradiction detection and "what's next" predictions are compelling Premium features, but they carry the highest hallucination risk. Frame them as "possible issue — check" with citations on both sides. Processing-time reminders need a curated data source of agency processing times; no automated feed was found.

### Cited Findings
- Claude can cite across multiple documents in one request (document index plus location), which allows side-by-side quotes such as "Kela letter says X" and "Vero letter says Y". — [Claude Citations docs](https://platform.claude.com/docs/en/build-with-claude/citations)
- The Batch API is 50% off for non-urgent jobs, suitable for overnight case re-analysis. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)
- Haiku 5.5 costs $0.10/$0.50 per MTok for prompts up to 100k tokens, making per-letter classification and matching almost free. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)

### Inferences
- How case matching works:
  1. Extract identifiers on ingest (sender, reference or decision numbers, benefit type, dates).
  2. Run a pgvector similarity search over existing cases.
  3. Have Haiku 5.5 confirm the match.
  4. Show the result with an undo option: "Added to *Housing allowance 2026* — move?"
- Contradiction detection: run a nightly Batch job per case on Sonnet 5.5, prompted to output only conflicts supported by two citations, plus a "why this might matter" explanation. Suppress any conflict without dual citations.
- "What's likely next": a curated decision tree for each letter type works better than free-form prediction. For example: decision, then a 30-day appeal window, then payment. The LLM fills the tree in; it does not invent the steps. This lowers hallucination risk.
- Smart reminders: deadline minus a buffer, plus "Migri typical processing time is N months — nudge to check status". Processing times would have to be maintained by hand from agency sites (not researched).
- Cost: case matching is about $0.001 per letter. A nightly contradiction scan is about $0.01–0.03 per active case per run with Batch and Sonnet 5.5 (my estimate).

### Gaps
- No source on current Migri, Kela or Vero processing-time data feeds or APIs.
- No consumer-app examples of cross-agency contradiction detection were found. This may be a genuine whitespace, or the search was not deep enough.

---

## 6. Household and family mode; on-device OCR and redaction; trust features (citations, confidence, "check with the authority" flags)

### Takeaway
Family or helper mode (an adult child reviewing a parent's letters) is a strong Premium and retention lever, and it is mostly ordinary engineering: roles, sharing and audit, not AI. On-device OCR via Apple Vision or ML Kit is feasible in Expo with a native module. It supports a "the photo never leaves your phone" message, but the text still goes to the LLM. Trust features based on citations are the most important guardrail and should be free.

### Cited Findings
- `@react-native-ml-kit/text-recognition` runs on-device and supports Latin, Chinese, Devanagari, Japanese and Korean scripts. It is a bare React Native package, so it needs a dev build or prebuild under Expo. — [npm @react-native-ml-kit/text-recognition](https://www.npmjs.com/package/@react-native-ml-kit/text-recognition)
- `expo-text-extractor` (fork) uses ML Kit on Android and Apple Vision on iOS, and requires Expo SDK 52+. — [expo-text-extractor](https://cdn.jsdelivr.net/npm/@zhanziyang/expo-text-extractor@1.0.2/README.md)
- ML Kit's Latin-script model covers Latin-script languages; Finnish was not explicitly confirmed in the excerpts. — [ML Kit languages](https://developers.google.com/ml-kit/vision/text-recognition/v2/languages)
- Competitors already market privacy and hosting: xPlainly ("data stays on German servers") and Postera (EU-hosted). — [xPlainly](https://play.google.com/store/apps/details?id=app.xplainly)
- Native Claude citations cannot cite scanned images, only text. — [Claude Citations docs](https://platform.claude.com/docs/en/build-with-claude/citations)

### Inferences
- An on-device pipeline: Apple Vision or ML Kit OCR, then on-device regex and named-entity redaction of henkilötunnus (personal identity code), IBAN, addresses and names, then upload of only the redacted text.
- Opas would then not upload the image at all, and S3 and Textract would become a fallback for poor scans.
- Trade-offs:
  - On-device OCR quality on crumpled or low-light letters is likely worse than Textract (my inference; not benchmarked).
  - Presidio's server-side models are richer than what fits on-device.
  - A hybrid ("on-device by default, server OCR if quality is low, with consent") is realistic.
- Trust features:
  - Every extracted deadline and amount shows its source quote.
  - A low-confidence flag appears when OCR confidence is low or the model's claim has no citation.
  - A standard "Check with Kela: phone/link" button on high-stakes items such as deadlines, appeals and payments.
- These features are cheap and should be free; they are the brand.
- Family mode:
  - Shared case folders, a "helper" role (view, comment, draft replies; cannot delete), notifications to the helper when a deadline nears, and per-letter sharing consent.
  - GDPR consent between adults is needed (the parent consents).
  - Comparable patterns in mainstream apps (Apple Family Sharing, Duolingo Family plan) were not researched in detail.

### Gaps
- No benchmark of Apple Vision or ML Kit OCR accuracy on Finnish letters versus Textract.
- No data on conversion uplift from family plans in comparable utility apps (not found in this pass).

---

## 7. Which features should be Premium hooks and which should stay free; evidence on conversion lift from AI and voice

### Takeaway
RevenueCat's 2026 data shows that AI apps convert trial users to paid about 52% better than non-AI apps (median 8.5% vs 5.6%), but retain much worse (annual retention 21.1% vs 30.7%). So AI "wow" features help sell Premium, while recurring utility (case tracking, deadlines, family) is needed to keep subscribers. Duolingo shows that expensive AI features move down-tier as costs fall: its AI Video Call went from about 30¢ to about 1¢ per call and is moving into the mid-tier, and the high-end Max tier may be sunset.

### Cited Findings
- RevenueCat State of Subscription Apps 2026 covers more than 115,000 apps and more than $16B in revenue. Findings:
  - AI apps convert trial to paid 52% better (8.5% vs 5.6% median) and monetize downloads about 20% better (2.4% vs 2.0%).
  - Annual retention is 21.1% vs 30.7%, and monthly retention 6.1% vs 9.5%.
  - Secondary coverage reports 41% more revenue per payer, 30% faster churn and 20% higher refund rates.
  - Sources: [RevenueCat SOSA 2026](https://www.revenuecat.com/state-of-subscription-apps-2026/); [TechCrunch, Mar 2026](https://techcrunch.com/2026/03/10/ai-powered-apps-struggle-with-long-term-retention-new-report-shows/); [ppc.land](https://ppc.land/ai-apps-earn-41-more-per-user-but-churn-30-faster-revenuecat-finds/)
- RevenueCat's AI app retention study (3,519 AI apps):
  - High-retention apps keep 13.9% of paid subscriptions after a year, mid-tier 5.3% and low-tier 1.4%.
  - 7-day trials are more common among high-retention AI apps.
  - From search snippets; direct fetch was blocked.
  - Source: [RevenueCat blog](https://www.revenuecat.com/blog/growth/ai-app-retention-study)
- Duolingo:
  - AI video calls reportedly now cost about a penny per call, down from about 30 cents.
  - Video Call is moving to the Super tier through experiments.
  - The company may sunset Max if generative AI features can go into Super without losing revenue.
  - Moving the trial from 7 days to one month increased payer conversion (Q2 2026 call).
  - No conversion rate specific to Video Call is published.
  - Sources: [Motley Fool Q2 2026 transcript](https://www.fool.com/earnings/call-transcripts/2026/08/12/duolingo-duol-q2-2026-earnings-call-transcript/); [Yahoo Finance](https://finance.yahoo.com/news/duolingos-freemium-model-faces-biggest-184300137.html); [The Next Web](https://thenextweb.com/news/duolingo-engagement-over-monetization-ai-language)
- Model inference costs keep falling. Haiku 5.5 is $0.10/$0.50 per MTok, versus Haiku 4.5 at $1/$5. — [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing)

### Inferences — ranked feature list (value × feasibility ÷ risk, for a small team)

| Rank | Feature | What the user experiences | Build | Rough cost per use | Main risks | Free vs Premium |
|---|---|---|---|---|---|---|
| 1 | Ask-your-letter chat with sentence citations and case memory | Ask in their own language; tap a quote to see the Finnish line | Claude Citations, pgvector retrieval over the case, prompt caching | About $0.001 (Haiku 5.5) to $0.02 (Sonnet 5.5) per turn | Hallucination (mitigated by citations and "check with authority"); redaction vs citation offsets | Free: 3–5 questions per letter. Premium: unlimited, plus whole-case history |
| 2 | Reply checker and formal reply or appeal drafting (oikaisuvaatimus) | Paste or write a reply and get corrected formal Finnish plus a back-translation; appeal from a template | Sonnet 5.5, per-authority templates, citations to the decision | About $0.02–0.04 per draft | Legal framing; deadline errors | Premium (one free draft as a taster) |
| 3 | Read-aloud in the native language | Play button on each explanation | Polly, Google or Azure for major languages; ElevenLabs for Somali and similar; audio cached | About $0.03–0.20 per explanation | Somali and Finnish voice quality; cost if uncapped | Premium hook (one free listen), or free for accessibility. A product decision |
| 4 | Case auto-matching and smart deadline reminders | "Added to your Housing allowance case"; reminders with buffer days | Haiku 5.5, pgvector, identifier extraction | About $0.001 per letter | Wrong grouping (offer undo) | Free (core) |
| 5 | Family and helper mode | Adult child sees the parent's deadlines and drafts replies | Roles, sharing, push notifications | About $0 AI | Consent, GDPR, abuse | Premium (family plan) |
| 6 | Phone-call prep script with audio phrases | Finnish script, key phrases, rehearsal audio, post-call notes | Claude plus text-to-speech | About $0.01–0.05 | Low | Premium |
| 7 | Contradiction detection and "what's next" | "Kela and Vero disagree on your income — check"; next-step timeline | Nightly Batch Sonnet job with dual citations; curated step trees | About $0.01–0.03 per case-scan | Highest hallucination risk; false alarms cause anxiety | Premium, conservative thresholds |
| 8 | On-device OCR and redaction | "Your photo never leaves your phone" | ML Kit or Apple Vision via an Expo native module, on-device PII regex | $0 (saves Textract costs) | Weaker OCR on bad scans | Free (trust and brand) |
| 9 | Official PDF form auto-fill | Pre-filled form fields to copy | Per-form mapping | Low AI cost, high engineering cost | Form churn; legal liability | Later |
| 10 | Live call interpreter | Realtime translation on a call | Realtime speech API plus VoIP | About $0.03–0.05 per minute (OpenAI snippet prices) | Mistranslation in real time; consent; Kela already offers interpreters | Not now |

- Principle: trust features (citations, deadlines, check-with-authority prompts, case matching) should stay free, because they are what makes the app safe and credible. Premium should sell depth (unlimited chat over the whole case), deliverables (formal replies and appeals, call scripts), convenience (voice, family) and peace of mind (proactive scans).
- Given RevenueCat's finding that AI apps convert well but churn fast, Premium should bundle recurring utility (family mode, proactive monitoring, reminders) rather than rely only on one-off "explain this" magic.
- Duolingo suggests that features costing cents today (voice, unlimited chat) will become cheap enough to move into the free tier within 1–2 years. Price Premium on outcomes, not on AI access.
- Unit economics: a heavy Premium user making 100 Sonnet chat turns, 30 listens, 5 drafts and nightly scans costs roughly $2–5 a month at list prices (my arithmetic). That is feasible under €5.99 after app-store fees, but only with caching, Haiku for routing and classification, and fair-use caps on voice.

### Gaps
- No public A/B data on conversion lift from AI chat or voice features in document or letter apps.
- No 2026 a16z consumer AI report was found in this pass.
- Product Hunt was not searched in depth.
- Exact ElevenLabs, OpenAI and Azure prices should be checked on the live pages (blocked here).
