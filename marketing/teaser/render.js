// Renders teaser.html to MP4, frame by frame.
//   node marketing/teaser/render.js square   → docs/media/opas-teaser-square.mp4 (+ .jpg poster)
//   node marketing/teaser/render.js tall     → docs/media/opas-teaser-vertical.mp4
//   node marketing/teaser/render.js square 12.5   → one still at t=12.5s (for checking)
// Needs Playwright with Chromium, and ffmpeg on PATH.
const { chromium } = require('playwright');
const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const os = require('os');

const fmt = process.argv[2] || 'square';
const still = process.argv[3];
const FPS = 30;
const size = fmt === 'tall' ? { width: 1080, height: 1920 } : { width: 1080, height: 1080 };
const root = path.resolve(__dirname, '..', '..');
const outDir = path.join(root, 'docs', 'media');
const name = fmt === 'tall' ? 'opas-teaser-vertical' : 'opas-teaser-square';

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: size, deviceScaleFactor: 1 });
  const url = 'file://' + path.join(__dirname, 'teaser.html') + '?capture=1&f=' + fmt;
  await page.goto(url, { waitUntil: 'load' });
  await page.evaluate(() => document.fonts.ready);
  await page.waitForTimeout(400);
  const duration = await page.evaluate(() => window.DURATION);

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
    if (i % 60 === 0) process.stdout.write(`${fmt} ${i}/${total}\n`);
  }
  await browser.close();

  fs.mkdirSync(outDir, { recursive: true });
  const mp4 = path.join(outDir, name + '.mp4');
  execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-framerate', String(FPS), '-i', path.join(frames, 'f%05d.jpg'),
    '-c:v', 'libx264', '-preset', 'slow', '-crf', fmt === 'tall' ? '23' : '24', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', mp4]);
  // Poster: the moment the plain English appears in the app.
  execFileSync('ffmpeg', ['-y', '-loglevel', 'error', '-i', path.join(frames, `f${String(Math.round(11.6 * FPS)).padStart(5, '0')}.jpg`),
    '-q:v', '4', path.join(outDir, name + '.jpg')]);
  fs.rmSync(frames, { recursive: true, force: true });
  console.log('wrote', mp4);
})();
