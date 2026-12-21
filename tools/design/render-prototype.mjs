#!/usr/bin/env node
// Render the Open Design prototype (docs/design/index.html) to per-screen PNGs.
//
// Drives the prototype like a user (real clicks through its own navigation
// script) under headless Chrome and screenshots the phone screen for every
// scenario in both light and dark color schemes.
//
// Usage:
//   node tools/design/render-prototype.mjs [--html <index.html>] [--out <dir>]
//
// Defaults: docs/design/index.html -> build/od-compare/open-design/
// Output:   od-<scenario>-<light|dark>.png
//
// Requirements: Google Chrome (override with CHROME_PATH) and puppeteer-core.
// puppeteer-core is resolved from PUPPETEER_CORE_DIR, the repo's node_modules,
// or the Open Design app bundle, in that order.
//
// The scenario below depends on element ids/classes in the current prototype
// (#fab-new, #sound-prompt, [data-tab="Dictation"], ...). When the prototype's
// markup is restructured, update the selectors here; a missing selector is
// reported as a warning and skipped instead of aborting the whole run.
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

const htmlPath = path.resolve(option('--html', path.join(ROOT, 'docs/design/index.html')));
const outDir = path.resolve(option('--out', path.join(ROOT, 'build/od-compare/open-design')));
const chromePath = process.env.CHROME_PATH || '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const FAKE_API_KEY = 'sk_test_1234567890';
const SOUND_PROMPT = 'Rain on a tin roof, gentle distant thunder';
const CREATOR_TEXT =
  'Welcome to Muse. Turn any text into natural speech, then export it as an audiobook or use it to practise a new language.';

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

if (!fs.existsSync(htmlPath)) {
  console.error(`prototype not found: ${htmlPath}`);
  process.exit(1);
}
const puppeteer = loadPuppeteer();
fs.mkdirSync(outDir, { recursive: true });
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

const browser = await puppeteer.launch({
  executablePath: chromePath,
  headless: true,
  args: ['--allow-file-access-from-files', '--hide-scrollbars', '--force-color-profile=srgb'],
});

for (const scheme of ['light', 'dark']) {
  const page = await browser.newPage();
  await page.setViewport({ width: 560, height: 1100, deviceScaleFactor: 2 });
  await page.emulateMediaFeatures([{ name: 'prefers-color-scheme', value: scheme }]);

  let skipped = 0;
  const warn = (label, error) => {
    skipped += 1;
    console.warn(`warn: skipped (${label}): ${String(error.message || error).split('\n')[0]}`);
  };

  const load = async () => {
    await page.goto('file://' + htmlPath, { waitUntil: ['load', 'networkidle0'] });
    await page.evaluate(() => document.fonts && document.fonts.ready);
    await sleep(250);
  };
  const click = async (selector, wait = 420) => {
    try {
      await page.waitForSelector(selector, { timeout: 3000 });
      await page.evaluate((sel) => document.querySelector(sel).click(), selector);
      await sleep(wait);
    } catch (error) {
      warn(`click ${selector}`, error);
    }
  };
  const type = async (selector, text) => {
    try {
      await page.waitForSelector(selector, { timeout: 3000 });
      await page.focus(selector);
      await page.type(selector, text, { delay: 2 });
      await sleep(150);
    } catch (error) {
      warn(`type ${selector}`, error);
    }
  };
  const shot = async (name, wait = 320) => {
    await sleep(wait);
    const element = await page.$('.phone-screen');
    const output = path.join(outDir, `od-${name}-${scheme}.png`);
    await element.screenshot({ path: output });
    console.log(`wrote ${path.relative(ROOT, output)}`);
  };

  // Projects list + Settings without an API key.
  await load();
  await shot('dashboard');
  await click('#open-settings-btn');
  await shot('settings-no-key');
  await click('#pref-api-key');
  await shot('api-key-dialog');
  await click('#apikey-cancel');

  // Sound Effect: empty, prompt typed, Duration panel, Prompt Influence panel.
  await load();
  await click('#fab-noise');
  await shot('sound-config-empty');
  await type('#sound-prompt', SOUND_PROMPT);
  await shot('sound-config-prompt');
  await click('#sound-duration-btn');
  await shot('sound-config-duration');
  await click('#sound-duration-btn');
  await click('#sound-influence-btn');
  await shot('sound-config-influence');

  // Audio Isolation preview sheet.
  await load();
  await click('#fab-isolation');
  await shot('audio-isolation-sheet');

  // New project: empty and typed.
  await load();
  await click('#fab-new');
  await shot('script-creator-empty');
  await type('#creator-input', CREATOR_TEXT);
  await shot('script-creator-text');

  // Editor: Reading, Dictation, API key required sheet, About API Key.
  await load();
  await click('.script-row');
  await shot('editor-reading');
  await click('[data-tab="Dictation"]');
  await shot('editor-dictation');
  await click('[data-tab="Reading"]');
  await click('#editor-export-fab');
  await shot('api-key-required-sheet');
  await click('#apikey-sheet-help');
  await shot('api-key-help');

  // Settings with API key, Voices, Export Config sheet, Processing, Export done.
  await load();
  await click('#open-settings-btn');
  await click('#pref-api-key');
  await type('#apikey-input', FAKE_API_KEY);
  await click('#apikey-confirm');
  await shot('settings-with-key');
  await click('#pref-voices');
  await shot('voices');
  await click('#voices-back');
  await click('#settings-back');
  await click('.script-row');
  await click('#editor-export-fab');
  await shot('export-config-sheet');
  await click('#export-chips .chip');
  await click('#export-continue');
  await shot('processing', 150);
  await shot('processing-success', 3300);

  // Open source licenses.
  await load();
  await click('#open-settings-btn');
  await click('#pref-license');
  await shot('open-source');

  if (skipped > 0) {
    console.warn(`${scheme}: ${skipped} step(s) skipped — check the selectors against the prototype.`);
  }
  await page.close();
}

await browser.close();
