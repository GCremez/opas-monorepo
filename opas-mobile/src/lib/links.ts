// Public pages the app links to. They live in the repo's docs/ folder, served by GitHub
// Pages at getopas.app, so they work without the app (Google requires the deletion page to).
const WEB = 'https://getopas.app';

export const LINKS = {
  privacy: `${WEB}/privacy/`,
  terms: `${WEB}/terms/`,
  deleteAccount: `${WEB}/delete-account/`,
  support: `${WEB}/support/`,
};

// Opas is independent; these are the authorities' own sites, linked wherever we say so.
// Google Play's Misleading Claims policy wants the original source of every authority the
// app talks about: keep this list in step with the senders named in store/play/listing.md.
export const OFFICIAL_SITES = [
  { name: 'Kela', url: 'https://www.kela.fi' },
  { name: 'Vero', url: 'https://www.vero.fi' },
  { name: 'Migri', url: 'https://migri.fi' },
  { name: 'DVV', url: 'https://dvv.fi' },
  // TE services moved to municipalities in 2025; Job Market Finland is their shared site.
  { name: 'Työmarkkinatori', url: 'https://tyomarkkinatori.fi' },
  { name: 'Suomi.fi', url: 'https://www.suomi.fi' },
];
