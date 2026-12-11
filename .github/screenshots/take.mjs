// Takes screenshots of the LIVE application (run by the "Screenshots" workflow).
import { chromium } from 'playwright';
import { mkdirSync } from 'fs';

const base = process.env.APP_URL;
const out = 'docs/screenshots';
mkdirSync(out, { recursive: true });

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });

// wake the free Render instance first
for (let i = 0; i < 12; i++) {
  try { const r = await page.request.get(base + '/actuator/health', { timeout: 20000 }); if (r.ok()) break; } catch {}
  await page.waitForTimeout(5000);
}

await page.goto(base + '/', { waitUntil: 'networkidle' });
await page.waitForSelector('#books-body tr td strong', { timeout: 60000 });
await page.waitForFunction(() => !document.querySelector('#external-status').textContent.startsWith('Contacting'), null, { timeout: 60000 });
await page.screenshot({ path: `${out}/01-full-page.png`, fullPage: true });
await page.locator('#local').screenshot({ path: `${out}/02-our-books.png` });
await page.locator('#external').screenshot({ path: `${out}/03-external-supplier-products.png` });

// validation error shown in the form
await page.click('#save-btn');
await page.waitForSelector('#form-errors:not(:empty)');
await page.locator('#book-form').screenshot({ path: `${out}/04-validation-error.png` });

// raw JSON endpoints
for (const [file, path] of [['05-api-products.png', '/api/products'], ['06-api-external-products.png', '/api/external-products']]) {
  await page.goto(base + path);
  await page.screenshot({ path: `${out}/${file}` });
}
await browser.close();
