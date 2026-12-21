#!/usr/bin/env node
// Stamp a small repository link into the prototype HTML: it shows the app
// version the design corresponds to and opens that version's Git tag on GitHub.
//
// The link sits outside the phone frame as publishing chrome, so it does not
// change the app design, the rendered prototypes, or the screenshot tests.
//
// Usage:
//   node tools/design/stamp-prototype.mjs [--html <index.html>] [--meta <version.json>]
//
// Defaults: docs/design/index.html, docs/design/version.json
// The stamped block is delimited by <!-- od-version-link:start/end --> and is
// replaced on every run, so the sync script can call this after copying.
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
const metaPath = path.resolve(option('--meta', path.join(ROOT, 'docs/design/version.json')));
const REPO = 'kkoshin/Muse';

const meta = JSON.parse(fs.readFileSync(metaPath, 'utf8'));
for (const key of ['versionName', 'versionCode', 'tag']) {
  if (meta[key] === undefined || meta[key] === null || meta[key] === '') {
    console.error(`version metadata is missing "${key}": ${metaPath}`);
    process.exit(1);
  }
}
const tag = String(meta.tag);
const tagUrl = `https://github.com/${REPO}/releases/tag/${encodeURIComponent(tag)}`;
const text = `Muse ${meta.versionName} (${meta.versionCode}) · git tag ${tag} ↗`;
const escapeHtml = (value) =>
  String(value).replace(/[&<>"]/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[ch]);

const START = '<!-- od-version-link:start -->';
const END = '<!-- od-version-link:end -->';
const block = `${START}
  <style>
    /* Repository publishing chrome: links this prototype to the app version it matches.
       Outside the phone frame, so it is not part of the app design or its screenshots. */
    .od-version-link {
      position: fixed;
      top: 12px;
      right: 14px;
      z-index: 100;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 6px 12px;
      border-radius: 999px;
      font: 500 12px/1.4 Roboto, "Noto Sans", system-ui, sans-serif;
      letter-spacing: .2px;
      color: var(--phone-system-fg, #17181a);
      background: var(--m-surface, #ffffff);
      border: 1px solid color-mix(in srgb, var(--phone-system-fg, #17181a) 16%, transparent);
      box-shadow: 0 2px 8px rgba(0, 0, 0, .14);
      text-decoration: none;
      opacity: .88;
      transition: opacity .15s ease, color .15s ease, border-color .15s ease;
    }
    .od-version-link:hover,
    .od-version-link:focus-visible {
      opacity: 1;
      color: var(--m-primary, #5D9CED);
      border-color: var(--m-primary, #5D9CED);
    }
  </style>
  <a class="od-version-link" href="${tagUrl}" target="_blank" rel="noopener"
     title="Open the Git tag for Muse ${escapeHtml(meta.versionName)} (${escapeHtml(meta.versionCode)}) on GitHub"
     aria-label="${escapeHtml(text)} — open on GitHub">${escapeHtml(text)}</a>
  ${END}`;

let html = fs.readFileSync(htmlPath, 'utf8');
const existing = new RegExp(`${START.replace(/[.*+?^${}()|[\]\\-]/g, '\\$&')}[\\s\\S]*?${END.replace(/[.*+?^${}()|[\]\\-]/g, '\\$&')}`);
if (existing.test(html)) {
  html = html.replace(existing, () => block);
} else if (html.includes('</body>')) {
  html = html.replace('</body>', () => `${block}\n</body>`);
} else {
  console.error(`cannot stamp ${htmlPath}: no </body> found`);
  process.exit(1);
}
fs.writeFileSync(htmlPath, html);
console.log(`stamped ${path.relative(ROOT, htmlPath) || htmlPath}: ${text}`);
