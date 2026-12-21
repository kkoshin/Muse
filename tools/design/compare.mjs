#!/usr/bin/env node
// Compose side-by-side comparison images: Open Design prototype (left) vs.
// Muse app screenshot (right).
//
// Usage:
//   node tools/design/compare.mjs [--od <dir>] [--app <dir>] [--out <dir>] [--pairs <pairs.json>]
//
// Defaults:
//   --od    build/od-compare/open-design   (from render-prototype.mjs)
//   --app   build/od-compare/app           (from the Robolectric *ScreenshotTest* run)
//   --out   build/od-compare/side-by-side
//   --pairs tools/design/pairs.json
//
// Pairs whose screenshots are missing are skipped with a note, so it is fine to
// run this before every screen has both sides.
import { createRequire } from 'node:module';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const args = process.argv.slice(2);
const option = (name, fallback) => {
  const index = args.indexOf(name);
  return index >= 0 && args[index + 1] ? args[index + 1] : fallback;
};

const odDir = path.resolve(option('--od', path.join(ROOT, 'build/od-compare/open-design')));
const appDir = path.resolve(option('--app', path.join(ROOT, 'build/od-compare/app')));
const outDir = path.resolve(option('--out', path.join(ROOT, 'build/od-compare/side-by-side')));
const pairsPath = path.resolve(option('--pairs', path.join(ROOT, 'tools/design/pairs.json')));
const chromePath = process.env.CHROME_PATH || '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';

function loadPuppeteer() {
  const bases = [
    process.env.PUPPETEER_CORE_DIR,
    path.join(ROOT, 'node_modules'),
    '/Applications/Open Design.app/Contents/Resources/app/node_modules',
  ].filter(Boolean);
  for (const base of bases) {
    try {
      return createRequire(path.join(base, 'noop.js'))('puppeteer-core');
    } catch {
      // try next base
    }
  }
  console.error(
    'puppeteer-core not found. Install it (`npm i puppeteer-core`) or set PUPPETEER_CORE_DIR to a node_modules directory that contains it.',
  );
  process.exit(1);
}

const puppeteer = loadPuppeteer();
const pairs = JSON.parse(fs.readFileSync(pairsPath, 'utf8'));
fs.mkdirSync(outDir, { recursive: true });

const escapeHtml = (value) =>
  String(value).replace(/[&<>"]/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[ch]);

const browser = await puppeteer.launch({
  executablePath: chromePath,
  headless: true,
  args: ['--allow-file-access-from-files'],
});

let composed = 0;
for (const scheme of ['light', 'dark']) {
  const page = await browser.newPage();
  for (const pair of pairs) {
    const appFile = scheme === 'dark' ? pair.appDark : pair.app;
    if (!appFile) continue;
    const odFile = `od-${pair.od}-${scheme}.png`;
    const odPath = path.join(odDir, odFile);
    const appPath = path.join(appDir, appFile);
    if (!fs.existsSync(odPath) || !fs.existsSync(appPath)) {
      console.log(`skip ${pair.name} (${scheme}): needs ${odFile} and ${appFile}`);
      continue;
    }
    const label = escapeHtml(`${pair.name} · ${scheme}`);
    const html = `<!doctype html><html><body style="margin:0;background:#d9dde3;font-family:system-ui,-apple-system,sans-serif">
  <div style="display:flex;gap:24px;padding:20px;align-items:flex-start">
    <figure style="margin:0;text-align:center"><figcaption style="font:600 15px system-ui;padding:6px">Open Design · ${label}</figcaption><img src="file://${odPath}" style="width:350px;display:block;border-radius:8px;box-shadow:0 2px 10px #0003"></figure>
    <figure style="margin:0;text-align:center"><figcaption style="font:600 15px system-ui;padding:6px">Muse app (Robolectric) · ${label}</figcaption><img src="file://${appPath}" style="width:350px;display:block;border-radius:8px;box-shadow:0 2px 10px #0003"></figure>
  </div></body></html>`;
    const tmp = path.join(outDir, `_${pair.name}-${scheme}.html`);
    fs.writeFileSync(tmp, html);
    await page.setViewport({ width: 780, height: 600, deviceScaleFactor: 2 });
    await page.goto('file://' + tmp, { waitUntil: ['load', 'networkidle0'] });
    await page.evaluate(() => Promise.all([...document.images].map((img) => img.decode().catch(() => {}))));
    const output = path.join(outDir, `compare-${pair.name}-${scheme}.png`);
    await page.screenshot({ path: output, fullPage: true });
    fs.unlinkSync(tmp);
    composed += 1;
    console.log(`wrote ${path.relative(ROOT, output)}`);
  }
  await page.close();
}
await browser.close();
console.log(`${composed} comparison(s) written to ${path.relative(ROOT, outDir)}`);
