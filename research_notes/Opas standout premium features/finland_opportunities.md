# Finland-specific opportunities for Opas (features no generic app can match)

Research date: 2026-12-15. Method: web search plus page fetches. **Blocked hosts:** `www.finlex.fi` and `kehittajille.suomi.fi` could not be fetched from this session (DNS blocked). Findings for those sites come from search-result snippets, which are labelled as such. Statute section numbers given without a Finlex link are from secondary sources and should be checked against Finlex.

---

## 1. Integrations: can a third-party app reach Suomi.fi Messages, OmaPosti, OmaKela, OmaVero, Enter Finland? Payments (virtual barcode / RF)? Import paths?

### Takeaway
No official citizen-side read API exists for Suomi.fi Messages, OmaKela, OmaVero or Enter Finland. The Suomi.fi Messages REST API is for *sending organisations*. The one real opening is DVV's "Phase 2": from 2026–2027, Suomi.fi Messages can be shown in **private digital mail services** that the user chooses. That is a regulated channel aimed at mail operators such as Posti, not a generic app API. For an MVP, share-sheet/PDF import and camera scanning remain the practical intake. Payments are very buildable: the Finnish bank barcode (virtuaaliviivakoodi) and RF creditor reference are open, documented standards with open-source libraries. Opas can generate a copy-able barcode string, check the reference number and make a "pay in your bank app" handoff.

### Cited Findings
- Suomi.fi Messages is used by organisations through a REST API. DVV gives organisations no UI, and integration is done with their own software or third-party standard software (CaseM/Fujitsu, Virta/CGI, Tiera listed). Activation goes through a Palveluhallinta permission application — [Suomi.fi for Service Developers: connecting an organisation](https://kehittajille.suomi.fi/services/messages/deployment/connecting-an-organisation-to-suomi-fi-messages); [system providers list](https://kehittajille.suomi.fi/services/messages/deployment/standard-software-and-messages-deployment/system-providers-with-integration) (search snippets; host blocked)
- WS, SFTP and SMTP interfaces are being retired for REST, and "a similar solution [to email integration] will not be provided" — [Suomi.fi Messages migrates to REST API](https://kehittajille.suomi.fi/topical/suomi-fi-messages-migrates-to-rest-api-what-does-that-mean-for-organisations-using-the-service) (snippet)
- End-user notification emails contain **no links** and only point to the message. They go to the verified email of the recipient and of anyone acting on their behalf. Unread regular messages trigger a reminder after 7 days. The Suomi.fi app sends push notifications — [Suomi.fi: notifications](https://www.suomi.fi/instructions-and-support/messages/use-of-messages/notifications); [Controlling notifications](https://kehittajille.suomi.fi/services/messages/functionalities/sending-electronic-messages/controlling-notifications) (snippets)
- Phase 1 (from 14 April 2026): adults who strongly authenticate in an authority e-service get Suomi.fi Messages automatically, unless they already use an electronic mailbox. They can switch back to paper only after activation. About two million people are affected — [DVV press release](https://dvv.fi/en/-/from-the-beginning-of-2026-mail-from-the-authorities-will-primarily-arrive-electronically-the-change-will-affect-about-two-million-people); [Suomi.fi news](https://www.suomi.fi/news/from-the-beginning-of-2026-mail-from-the-authorities-will-primarily-arrive-electronically-the-change-will-affect-about-two-million-people)
- Phase 2 (private providers, 2026–2027): authorities keep sending to the Suomi.fi Messages backend, which can display the messages in another digital mail service the user picks. DVV says it will be "production-ready as of 30 September 2026", and changes become visible "only when the first digital mail service provider joins" — [Phase 2 page](https://kehittajille.suomi.fi/services/messages/priority-of-digital-mail/phase-2-inclusion-of-private-digital-mail-service-providers-20262027); [DVV makes reading official mail in private digital mail services possible](https://kehittajille.suomi.fi/topical/the-digital-and-population-data-services-agency-makes-reading-official-mail-in-private-digital-mail-services-possible-what-does-this-mean-for-organisations); [Planning work begun](https://kehittajille.suomi.fi/topical/planning-work-to-utilise-private-digital-mail-services-in-official-communications-has-begun) (snippets; no source confirmed which providers have joined)
- Suomi.fi e-Authorizations (valtuudet) checks whether a person or organisation may act for another. Mandates can be person→person, person→organisation and others. A service provider builds an "authorization checking query" into its own e-service. The service is "available freely for public and private sector organizations" — [Interoperable Europe: Suomi.fi e-Authorizations](https://interoperable-europe.ec.europa.eu/solution/suomifi-e-authorizations/about); [Suomi.fi: What is e-Authorizations](https://suomi.fi/instructions-and-support/e-authorizations/what-is-suomifi-e-authorizations)
- Bank barcode: Finance Finland's Bank Bar Code Guide v5.3 covers version 4 (national reference) and version 5 (IBAN + RF creditor reference, ISO 11649) — [Finance Finland technical documents](https://www.finanssiala.fi/en/topics/payment-services-in-finland/payment-technical-documents/); [Bank bar code guide PDF](https://www.finanssiala.fi/wp-content/uploads/2021/03/Bank_bar_code_guide.pdf)
- RF reference structure doc (Oct 2023): from 18 Nov 2024 an RF reference no longer has to be generated from a Finnish national reference — [Structure of the RF creditor reference](https://www.finanssiala.fi/wp-content/uploads/2024/04/structure-of-the-rf-creditor-reference-iso-11649.pdf)
- Finance Finland also has a QR-code-on-credit-transfer-form spec — [QR code in credit transfer forms](https://www.finanssiala.fi/wp-content/uploads/2021/03/QR_code_in_credit_transfer_forms.pdf)
- Open-source parsers/generators exist: npm `virtuaaliviivakoodi` (v4 and v5), PyPI `virtuaaliviivakoodi`, Rust `bank-barcode` — [npm](https://npmjs.com/package/virtuaaliviivakoodi); [PyPI](https://www.pypi.org/project/virtuaaliviivakoodi); [docs.rs](https://docs.rs/crate/bank-barcode/0.2.0)
- Kela accepts reports and appeals by OmaKela, by form, or by letter to PO Box 10, 00056 KELA — [Kela: report changes in income](https://kela.fi/report-changes-income)

### Inferences
- **Feature, one-tap pay handoff (high feasibility):** OCR the IBAN, amount, due date and reference from the letter. Validate the Finnish reference check digit and the RF mod-97. Build the 54-digit virtual barcode string, then offer "Copy barcode" (Finnish bank apps accept a pasted virtuaaliviivakoodi) plus a QR. Flag mismatches: wrong reference = misallocated payment, which is a real Vero pain point.
- **Feature, Suomi.fi notification bridge:** notification emails carry no content or links, so Opas cannot auto-import. The UX is: user gets a push → opens Suomi.fi → "Download PDF" → share-sheet to Opas. Build excellent iOS/Android share-extension intake and a "Forward-to-Opas" email address for PDFs users download themselves.
- **Strategic, Phase 2:** becoming an official private digital mail provider would be the moat, but it looks like a regulated, heavyweight role intended for mail operators (OmaPosti is the likely first). Partnering with OmaPosti (which absorbed Kivra Finland per the brief) is more realistic than applying directly. Treat this as a 2027+ business-development item, not an MVP.
- Suomi.fi e-Authorizations works the other way round. It lets a person mandate someone (e.g. a helper) in authority services. Opas could include a guide such as "How to give your spouse or a friend a mandate to handle your Vero/Kela matters", but it cannot use valtuudet to read mail on the user's behalf.
- PSD2 is about payment accounts, not government mailboxes, so it gives no access route to official mail.

### Gaps
- Exact legal and technical criteria for Phase 2 private digital mail providers, and whether a non-postal app could qualify. The pages were blocked; check kehittajille.suomi.fi directly or email viestit-kayttoonotot@dvv.fi.
- Whether OmaPosti has a partner API, and the status of Kivra Finland's transfer to OmaPosti. Not researched (no sources retrieved).
- No public citizen API found for OmaKela, OmaVero (MyTax) or Enter Finland. Vero has APIs for businesses and software (e.g. income register / data file specs), but I found none for reading a person's decisions.

---

## 2. Rules that create deadlines Opas can compute automatically

### Takeaway
A rules engine is very feasible. The core Finnish formula is: **service date** (ordinary post = 7th day after dispatch; electronic = 3rd day after sending) + **appeal period** (30 days for oikaisuvaatimus under the Administrative Procedure Act; Kela states it as "37 days from mailing date") with **weekend/holiday roll-forward**. Vero back-tax due dates, payment-arrangement limits, Kela change-reporting rules, Migri processing estimates and citizenship residence rules are all published and can be modelled. Where available, the letter's own stated deadline should override the computed one, because the computed date is a fallback.

### Cited Findings
**Appeals / service of documents (Hallintolaki 434/2003)**
- Oikaisuvaatimus must be filed within 30 days of service. Late requests are not examined — [Minilex: mitä oikaisuvaatimusmenettely tarkoittaa](https://www.minilex.fi/a/mitä-oikaisuvaatimusmenettely-tarkoittaa) (search snippet)
- Ordinary postal service: the recipient is deemed to have received it on the 7th day after sending, unless shown otherwise — [Minilex: tavallinen tiedoksianto](https://www.minilex.fi/a/hallintop%C3%A4%C3%A4t%C3%B6ksen-tavallinen-tiedoksianto) (snippet)
- Electronic service: deemed received on the 3rd day after the electronic message was sent — [Minilex node 17546](https://www.minilex.fi/node/17546) (snippet). Secondary source; section 19 of Hallintolaki should be checked on Finlex, which was blocked.
- The day of service is not counted. If the last day falls on a Saturday or holiday, filing is allowed on the next working day — [Kuntaliitto appeal-instruction templates 2026](https://www.kuntaliitto.fi/sites/default/files/media/file/Muutoksenhakuohjemallien-liitteet-1-17-14042026.pdf) (snippet)
- **Conflict:** municipal decisions (kunnallisvalitus / municipal oikaisuvaatimus) use **14 days**, not 30 — [Minilex node 16627](https://www.minilex.fi/node/16627) (snippet). Sector law can override the general rule.
- Kela: a written rectification request must be filed **within 37 days of the mailing date printed on the decision**. Channels are OmaKela, form TO 5e, or a free-form letter. Asking for re-examination at a Kela service point is faster — [Kela: rectification request](https://kela.fi/rectification-request-concerning-a-decision-made-by-kela); [Kela: appeal procedure](https://kela.fi/appeal-procedure); [Kela: social assistance appeal](https://www.kela.fi/appeal-procedure-social-assistance)
- Kela says correct appeal instructions must include the date by which the request must be submitted — [Kela news on insufficient instructions](https://www.kela.fi/news/6175486-decision-notices-on-basic-social-assistance-have-been-sent-out-with-insufficient-instructions-for-making-a-rectification-request)
- Pension provider example: 30 days, with a decision deemed received 7 days after dispatch — [Veritas appeal instructions](https://veritas.fi/en/pension-rehabilitation/apply-for-the-pension/instructions-for-appealing-a-disability-pension-or-rehabilitation-allowance/)

**Vero**
- Back tax over €170 is split into two instalments. Under €10 is not collected. In 2026 the due-date pairs fall Aug–Nov, e.g. 1 Aug & 1 Oct 2026, or 2 Sep & 2 Nov 2026. Late-payment interest runs from 1 Feb 2026 to the due date. Instalments can be paid early but each must be paid separately — [Vero: back taxes payment instructions](https://vero.fi/en/individuals/payments/back-taxes/payment-instructions/)
- A corrected return can produce a new decision (usually by end of October) that moves due dates. The latest decision counts — [Vero: tax decision](https://www.vero.fi/en/individuals/tax-cards-and-tax-returns/your_tax_return_and_tax_assessment_deci/tax-decision/)
- Additional prepayment for the 2025 tax year was due 7 Feb 2026 (paying by then avoids part of the interest) — [Vero FAQ](https://www.vero.fi/en/individuals/tax-cards-and-tax-returns/prepayments-individual/ukk/my-additional-prepayments-due-due-date-is-7-february-2024.-can-i-send-the-payment-already-in-january-without-having-to-pay-interest)
- Late-payment consequences — [Vero: if a payment is late](https://vero.fi/en/individuals/payments/back-taxes/if-a-payment-is-late); [interest on late payments](https://vero.fi/en/individuals/payments/paying-taxes/interest-on-late-payments/)

**Kela notification duty**
- Changes in income, assets, household or housing costs must be reported. Unreported changes can lead to overpayment and recovery — [Kela: pensioners' housing allowance news](https://www.kela.fi/news/do-you-get-housing-allowance-for-pensioners-remember-to-notify-kela-of-changes-in-time); [Kela: general housing allowance report changes](https://kela.fi/general-housing-allowance-report-changes)
- Example: a household income change on 1 Feb → housing allowance reviewed from 1 Mar — [Kela: report changes income](https://kela.fi/report-changes-income)
- Kela lists when housing allowance must be reviewed — [Kela: when to review housing benefit](https://kela.fi/when-is-it-necessary-to-review-your-housing-benefit)

**Migri**
- Applying for an extended permit before the current one expires keeps the stay legal. If you apply after expiry, you may not continue working — [Migri: student processing queue](https://migri.fi/en/-/student-check-the-processing-queue-for-students-residence-permit-applications) (snippet); [Migri: processing of applications](https://migri.fi/en/processing-of-applications)
- Migri publishes estimated processing times, updated roughly every 2 months. Example: work-based extension ~1 month for most cases, 2 months for a minority. Family-tie backlog means estimates were not shown; legal maximum 9 months — [Migri: processing times](https://migri.fi/en/processing-times); [Migri: what affects processing time](https://migri.fi/en/expected-processing-time-what-affects)

**Citizenship (Citizenship Act as amended 1 Oct 2024)**
- General residence requirement 8 years. Nordic citizens apply by declaration with 5 years. Applicants need an A or P permit. Crimes or a restraining order can prevent citizenship — [Migri news: longer period of residence](https://migri.fi/en/-/period-of-residence-becomes-longer-when-amendments-to-citizenship-act-enter-into-force-on-1-october-2024); [Migri: citizenship for adults](https://migri.fi/en/citizenship-for-adults); [Migri: period of residence](https://migri.fi/en/period-of-residence)
- Language: satisfactory spoken and written Finnish or Swedish. For YKI, level 3 or higher (≈ CEFR B1) is needed. Self- or employer-attestation is not accepted — [Migri: YKI](https://migri.fi/en/national-certificate-of-language-proficiency-yki-); [Migri: language skills](https://migri.fi/language-skills)
- Migri warns that applying before you meet the requirements can lead to a negative decision — [Migri news](https://migri.fi/en/-/only-apply-for-citizenship-when-you-meet-the-requirements)
- Secondary claim (unverified): Enter Finland is mandatory for citizenship applications from 17 Dec 2025 — [Expat Focus](https://www.expatfocus.com/finland/guide/finland-citizenship). Not confirmed by Migri in results.

**HSL**
- Penalty fare is €100 plus the price of a single ticket. An appeal form is on HSL's site. Requesting cancellation costs €8. The notice has its own due date and reference — [HSL: penalty fare](https://www.hsl.fi/en/tickets-and-fares/penaltyfare); [HSL: fees](https://www.hsl.fi/en/tickets-and-fares/fees-for-tickets-and-services)

### Inferences
- **Feature, "Appeal-by" calculator:** read the decision date or dispatch date and the delivery channel (Suomi.fi/OmaKela = electronic; paper). Apply +7 (post) or +3 (electronic), then +30, with weekend and Finnish public-holiday roll-forward. Show both the letter's stated deadline and Opas's computed one, and **always prefer the stated date**. Use per-issuer presets: Kela 37 days from mailing date, municipal 14 days, Vero per the decision's appeal instructions.
- **Feature, Vero back-tax planner:** extract both instalment dates and amounts, add calendar reminders, and offer the "can't pay?" branch to a payment arrangement (see section 3).
- **Feature, permit-expiry watchdog:** user enters the permit end date (or OCR of the residence permit card or decision). Remind at e.g. 3 months / 6 weeks / 2 weeks before expiry. Show Migri's current processing estimate for that permit type, scraped every 2 months. Warn about the right-to-work consequence of applying late.
- **Feature, citizenship countdown:** count residence days from permit decisions stored in the case timeline toward 8 years (or 5 with language proof), plus a YKI B1 checklist. The counting rules (which permits count, absence limits) are detailed on Migri's period-of-residence page and need encoding. Treat it as a "readiness estimate", not legal certainty.
- **Feature, Kela change nudges:** when a new payslip, employment contract or TE letter appears in the timeline, prompt "This may change your housing allowance, so report it to Kela" with a link to OmaKela. This helps prevent overpayment recovery letters.

### Gaps
- Exact Hallintolaki section text (49 c, 59, 19) could not be read; Finlex was blocked. The figures come from secondary sources.
- Vero's appeal periods for tax decisions (they are not the 30-day rule; Vero uses longer, year-based periods for income tax) were not retrieved. Verify on [Vero appeals page](https://www.vero.fi/en/individuals/tax-cards-and-tax-returns/your_tax_return_and_tax_assessment_deci/forgotten-to-report-important-details/appeals/) before encoding.
- HSL penalty-fare appeal window not found.
- Kotikunta (municipality of residence) rules and DVV registration deadlines were not researched in this pass.
- Migri does not appear to offer a machine-readable processing-times feed. Scraping is needed and its legality/ToS was not checked.

---

## 3. Opportunities: next-step checklists, templates, pre-filled forms, payment plans, English replies, interpreter rights

### Takeaway
The highest-value Finland-native features are (a) issuer-specific "what to do next" playbooks tied to the real e-service and form names (OmaKela, TO 5e, MyTax "Request for payment arrangement", Enter Finland); (b) a Vero payment-arrangement pre-check encoding Vero's published limits; and (c) a "you have a right to an interpreter" card. English is an official contact language at Kela and Migri, so English replies are acceptable for guidance channels. For formal appeals, a Finnish draft plus an English mirror is safest.

### Cited Findings
- Vero payment arrangement for individuals: request in MyTax (Making payments → "Request for payment arrangement", 3 stages). Max 2 years, min instalment €20, one plan at a time. The first due date must be ≤30 days after the request. The plan cannot be changed once accepted and lapses if a payment is missed or a new tax debt arises. Vero advises requesting it only after the first due date has passed — [Vero: payment arrangement](https://vero.fi/en/individuals/payments/financial-difficulties/payment-arrangement/); [Vero: how to request in MyTax](https://vero.fi/en/About-us/contact-us/efil/information-on-mytax/how-to-request-a-payment-arrangement-in-mytax); [Vero: back taxes arrangement FAQ](https://vero.fi/en/individuals/payments/back-taxes/request-a-payment-arrangement); [cancellation and restart](https://vero.fi/en/individuals/payments/financial-difficulties/payment-arrangement/cancellation-and-restart/)
- Kela rectification: OmaKela, form TO 5e, or a free-form written request — [Kela: rectification request](https://kela.fi/rectification-request-concerning-a-decision-made-by-kela)
- Kela interpreting: free when the matter can't be handled in the customer's mother tongue and no common language exists. Most offices offer instant (phone/tablet) interpretation without an appointment, and appointments with an interpreter can be booked for complex matters. One page says staff must agree an interpreter is needed. Kela service languages: Finnish, Swedish, English (one page adds Sámi) — [Kela: Do you need an interpreter?](https://kela.fi/interpretation); [Kela news: instant interpretation](https://www.kela.fi/news/customers-who-speak-foreign-languages-can-contact-kela-through-instant-interpretation-or-public-service-interpreting); [Kela: service in other languages](https://kela.fi/other-languages)
- Migri: phone menu in Finnish/Swedish/English, email guidance in Finnish/Swedish/English, Kamu chatbot in English or Finnish — [Migri: telephone service](https://migri.fi/en/telephone-service); [Migri: ask for guidance by email](https://migri.fi/ask-for-guidance-by-email)
- Kela: report changes via OmaKela, or by form/letter to PO Box 10, 00056 KELA — [Kela](https://kela.fi/report-changes-income)
- HSL penalty fare appeal via online form; cancellation fee €8 — [HSL](https://www.hsl.fi/en/tickets-and-fares/penaltyfare)

### Inferences (buildable features)
- **Case playbooks** (each with steps, the official channel, a deadline rule, and a template):
  1. *Kela decision I disagree with* → re-examination at service point (fast) OR rectification within 37 days via OmaKela/TO 5e. Opas drafts the free-form Finnish request (who, decision date and number, what is wrong, what you want changed, attachments).
  2. *Vero back tax I can't pay* → check eligibility (one plan at a time, ≤24 months, ≥€20/month, first payment ≤30 days). Generate a proposed schedule and walk the user through the MyTax 3-stage form. Opas cannot submit, but it can pre-compute the numbers.
  3. *Residence permit extension* → expiry countdown, Enter Finland checklist, Migri processing estimate, right-to-work warning.
  4. *Housing allowance change* → which events must be reported, effective-month logic, OmaKela link.
  5. *HSL penalty fare* → pay (barcode handoff) vs appeal (form) vs cancellation fee €8.
  6. *Citizenship readiness* → residence counter + YKI B1.
- **Interpreter-rights card:** a one-tap screen in Finnish such as "Tarvitsen tulkin" ("I need an interpreter") plus the user's language, to show at a Kela office. It references Kela's free interpreting policy.
- **Reply-language advisor:** for Kela and Migri guidance, English is fine. For formal written requests, provide a Finnish version (the authority's working language) with the English mirror kept in the case file.
- **Mandate helper:** a guide to Suomi.fi e-Authorizations so a trusted person can act on the user's behalf.

### Gaps
- Kela payment plans for recovered overpayments (takaisinperintä maksusuunnitelma) were not researched.
- Whether Vero accepts written correspondence in English. Not found; the Language Act (kielilaki) question went unanswered.
- TE/employment services (moved to municipalities in 2025), Traficom and DVV-specific procedures were not researched in this pass.
- Hallintolaki 26 § (authority's duty to arrange interpretation in matters it initiates) could not be verified; Finlex was blocked.

---

## 4. Native-language demand and accessibility

### Takeaway
Demand is concrete and growing. Finland had about 610,000 foreign-language native speakers at end-2024, with Russian over 100k. Arabic, Ukrainian, Somali and Persian are each 22k–44k. Ukrainians became the largest foreign-citizen group in 2025. Russian, Arabic, Ukrainian, Somali and Persian plus English is a well-justified launch set.

### Cited Findings
- 610,148 foreign-language native speakers at end-2024; Russian over 100,000 — [Statistics Finland: Population structure 2024](https://stat.fi/en/publication/cm1jg8tr20lco07vwvoif9s6i)
- Arabic 43,534; Ukrainian 38,850; Somali 26,891; Farsi/Persian 22,154 (Statistics Finland "Finland in Figures 2025" table, year column likely end-2024; the year is not confirmed in the snippet) — [Statistics Finland / otos.stat.fi](https://otos.stat.fi/bitstreams/f814d535-d394-411b-b813-daea6e78ead3/download)
- Ukrainians became the largest group of foreign citizens in 2025 (citizenship, not language) — [Yle](https://yle.fi/a/74-20244107) (snippet); Russian speakers remained the largest foreign-language group — [dp.ru, 1 Apr 2026](https://www.dp.ru/a/2026/04/01/russkojazichnie-ostalis-samoj)
- Foreign-language speakers in Uusimaa could double by 2045 — [City of Helsinki](https://www.hel.fi/en/news/number-of-foreign-language-speakers-in-uusimaa-could-double-by-2045)
- Ukrainian-speaking families nearly 7,000 — [Statistics Finland news](https://stat.fi/fi/uutinen/Vieraskieliset-perheet-yleistyneet-ukrainalaisia-perheitae-jo-laehes-7-000)
- Authorities serve mainly in Finnish/Swedish/English (Kela, Migri above), leaving a gap for the other languages — [Kela](https://kela.fi/other-languages); [Migri](https://migri.fi/en/telephone-service)

### Inferences
- Explanations in the user's native language plus read-aloud (TTS) suit low-literacy users, notably some Somali and Arabic speakers. Keep the formal reply in Finnish and give the user a native-language "what this says" mirror.
- Right-to-left layout (Arabic, Persian) needs real QA.
- Read-aloud of the plain-language explanation also counts as an accessibility feature (not researched against Finnish accessibility law here).

### Gaps
- No 2025 per-language Statistics Finland figures were retrieved.
- No survey data on app or language demand among immigrants specifically was found.

---

## 5. Legal limits: legal advice, GDPR, AI Act

### Takeaway
Finland has **no monopoly on legal advice**. Non-lawyers can give general legal advice; only the title "advocate" (asianajaja) and representation in general courts (licence required) are restricted. Opas can draft appeals and replies, as long as it doesn't call itself an attorney or represent users in court. AI Act Article 50 transparency duties (tell users they are dealing with AI) have applied since 2 Aug 2026. Letters routinely reveal special-category data (health via Kela sickness/disability, possibly religion or ethnicity via migration), so GDPR Art. 9 handling is needed.

### Cited Findings
- "The Finnish legal system does not include a monopoly on attorneys-at-law". General legal advice is open — [e-Justice: legal professions in Finland](https://e-justice.europa.eu/topics/find-legal-professional/types-legal-professions/fi_en)
- Only Finnish Bar Association members may use the title "advocate" (Advocates Act 1958) — [Latham & Watkins: Pro bono in Finland](https://www.lw.com/admin/Upload/Documents/Global%20Pro%20Bono%20Survey/pro-bono-in-finland.pdf); [Finnish Bar Association](https://asianajajaliitto.fi/en/attorney-services/why-choose-an-attorney-at-law)
- Since 2014, non-advocate attorneys need a licence (Act on Licensed Attorneys 715/2011) to represent clients in general courts. Parties are not required to use a lawyer — [e-Justice](https://e-justice.europa.eu/topics/find-legal-professional/types-legal-professions/fi_en); [L&W](https://www.lw.com/admin/Upload/Documents/Global%20Pro%20Bono%20Survey/pro-bono-in-finland.pdf)
- AI Act Art. 50(1) (disclose AI interaction) has applied since 2 Aug 2026 and was not delayed by the AI Omnibus (Reg. (EU) 2026/1744, in force 27 Jul 2026). Art. 50(2) machine-readable marking of AI-generated content for systems already on the market has a later date (2 Dec 2026 per most sources; Goodwin says 2 Dec 2027, a conflict). Fines up to €15M / 3% turnover — [Ropes & Gray](https://www.ropesgray.com/en/insights/viewpoints/102nfqm/you-talkin-to-me-operationalising-the-eu-ai-acts-transparency-obligations); [Morgan Lewis](https://www.morganlewis.com/ru/blogs/sourcingatmorganlewis/2026/08/eu-ai-acts-transparency-rules-what-went-into-effect-on-2-august); [Goodwin](https://www.goodwinlaw.com/en/insights/publications/2026/08/alerts-technology-dpc-eu-ai-act-transparency-obligations-now-in-force) (conflicting date)
- GDPR Art. 9 special categories include health data, racial or ethnic origin and religious beliefs. Processing needs an Art. 9(2) condition such as explicit consent — [GDPR text, EUR-Lex](https://eur-lex.europa.eu/eli/reg/2016/679/oj)

### Inferences
- Positioning: "plain-language explanation and drafting assistant, not a lawyer". Avoid "asianajaja" and "advocate" in marketing. Add a "Talk to a real lawyer / public legal aid (oikeusapu)" escape hatch for high-stakes cases (deportation, criminal matters).
- Collect explicit consent for special-category data at onboarding. Keep on-device redaction (already a core feature) as a privacy-by-design selling point, and use EU data residency.
- AI disclosure: label AI-generated explanations and drafts. Marking requirements under Art. 50(2) mainly affect providers of generative systems, so check whether Opas (as a deployer using a third-party model) or its model vendor carries that duty.
- A Finnish draft sent under the user's own name is the user's submission. Opas should make the user review it before sending, with no auto-submit.

### Gaps
- Whether Opas could be classed as high-risk under the AI Act (Annex III covers AI used *by authorities* for migration/asylum, and Opas is user-side, so probably not) — not verified.
- Finnish Consumer Protection or Data Protection Ombudsman guidance on AI legal-help apps was not found.
- Finnish national supervisory authority designation for the AI Act (Traficom coordination) was not researched.
