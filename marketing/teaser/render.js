// Renders a film composition to MP4, frame by frame.
//   node marketing/teaser/render.js square|tall [still]              → the teaser: docs/media/opas-teaser-square|vertical.mp4
//   node marketing/teaser/render.js word:viimeistaan tall [still]    → docs/media/opas-word-viimeistaan-vertical.mp4
//   node marketing/teaser/render.js letter:migri square [still]      → docs/media/opas-letter-migri-square.mp4
// A still (a time in seconds) writes one PNG to the temp folder instead, for checking.
// Each render also writes a .jpg poster at the composition's window.POSTER time.
// Sound: the composition's window.SOUND cue sheet is mixed by marketing/sound/opas_sound.py and laid
// under the picture (AAC, -14 LUFS). `audio` in place of a still re-scores the existing MP4 only:
//   node marketing/teaser/render.js word:viimeistaan tall audio
// Needs Playwright with Chromium, ffmpeg on PATH, and Python 3 with numpy and scipy.
const { chromium } = require('playwright');
const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const os = require('os');

const args = process.argv.slice(2);
let spec = 'teaser';
if (args[0] && !['square', 'tall'].includes(args[0])) spec = args.shift();
const fmt = args[0] || 'square';
const audioOnly = args[1] === 'audio';
const still = audioOnly ? undefined : args[1];
const [kind, id] = spec.split(':');
const COMPS = {
  teaser: { file: 'teaser.html', query: '', name: 'opas-teaser' },
  word: { file: 'word.html', query: `&w=${id}`, name: `opas-word-${id}` },
  letter: { file: 'letter.html', query: `&l=${id}`, name: `opas-letter-${id}` },
};
const comp = COMPS[kind];
if (!comp || (kind !== 'teaser' && !id)) {
  console.error('usage: render.js [teaser|word:<id>|letter:<id>] square|tall [still]');
  process.exit(1);
}
const FPS = 30;
const size = fmt === 'tall' ? { width: 1080, height: 1920 } : { width: 1080, height: 1080 };
const root = path.resolve(__dirname, '..', '..');
const outDir = path.join(root, 'docs', 'media');
const name = comp.name + (fmt === 'tall' ? '-vertical' : '-square');

// Mixes the cue sheet and lays it under the video stream of `video`, writing `mp4`.
function score(sound, duration, video, mp4) {
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'opas-sound-'));
  const cues = path.join(tmp, 'cues.json'), wav = path.join(tmp, 'mix.wav'), out = path.join(tmp, 'out.mp4');
  fs.writeFileSync(cues, JSON.stringify(sound));
  execFileSync('python3', [path.join(root, 'marketing', 'sound', 'opas_sound.py'), 'mix', cues, String(duration), wav], { stdio: 'inherit' });
  execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-i', video, '-i', wav, '-map', '0:v:0', '-map', '1:a:0',
    '-c:v', 'copy', '-c:a', 'aac', '-b:a', '192k', '-ar', '48000', '-shortest', '-movflags', '+faststart', out]);
  fs.copyFileSync(out, mp4);
  fs.rmSync(tmp, { recursive: true, force: true });
}

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: size, deviceScaleFactor: 1 });
  const errors = [];
  page.on('pageerror', e => errors.push(e.message));
  const url = 'file://' + path.join(__dirname, comp.file) + '?capture=1&f=' + fmt + comp.query;
  await page.goto(url, { waitUntil: 'load' });
  await page.evaluate(() => document.fonts.ready);
  await page.waitForTimeout(400);
  const { duration, poster, sound } = await page.evaluate(() => ({ duration: window.DURATION, poster: window.POSTER || 11.6, sound: window.SOUND || null }));
  if (errors.length) { console.error(errors.join('\n')); process.exit(1); }

  if (audioOnly) {
    await browser.close();
    const mp4 = path.join(outDir, name + '.mp4');
    if (!sound) { console.error('no window.SOUND in', comp.file); process.exit(1); }
    if (!fs.existsSync(mp4)) { console.error('render the film first:', mp4); process.exit(1); }
    score(sound, duration, mp4, mp4);
    console.log('scored', mp4);
    return;
  }

  if (still !== undefined) {
    await page.evaluate(t => window.render(t), +still);
    const p = path.join(os.tmpdir(), `${name}-${still}.png`);
    await page.screenshot({ path: p });
    console.log(p);
    await browser.close();
    return;
  }

  const frames = fs.mkdtempSync(path.join(os.tmpdir(), 'opas-frames-'));
  const total = Math.round(duration * FPS);
  for (let i = 0; i < total; i++) {
    await page.evaluate(t => window.render(t), i / FPS);
    await page.screenshot({ path: path.join(frames, `f${String(i).padStart(5, '0')}.jpg`), type: 'jpeg', quality: 94 });
    if (i % 90 === 0) process.stdout.write(`${name} ${i}/${total}\n`);
  }
  await browser.close();
  if (errors.length) { console.error(errors.join('\n')); process.exit(1); }

  fs.mkdirSync(outDir, { recursive: true });
  const mp4 = path.join(outDir, name + '.mp4');
  execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-framerate', String(FPS), '-i', path.join(frames, 'f%05d.jpg'),
    '-c:v', 'libx264', '-preset', 'slow', '-crf', fmt === 'tall' ? '23' : '24', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', mp4]);
  if (sound) score(sound, duration, mp4, mp4);
  const pf = Math.min(total - 1, Math.round(poster * FPS));
  execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-i', path.join(frames, `f${String(pf).padStart(5, '0')}.jpg`),
    '-q:v', '4', path.join(outDir, name + '.jpg')]);
  fs.rmSync(frames, { recursive: true, force: true });
  console.log('wrote', mp4);
})();
