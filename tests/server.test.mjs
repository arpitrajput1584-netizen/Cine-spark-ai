import test from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import { createApp } from '../server.js';

function startTestServer() {
  const app = createApp();
  return new Promise((resolve) => {
    const server = http.createServer(app);
    server.listen(0, '127.0.0.1', () => {
      const addr = server.address();
      resolve({ server, baseUrl: `http://127.0.0.1:${addr.port}` });
    });
  });
}

test('Express server serves Cloud Run health, PWA manifest, SW, icons, offline page, and downloadable APK', async () => {
  const { server, baseUrl } = await startTestServer();
  try {
    const health = await fetch(`${baseUrl}/healthz`);
    assert.equal(health.status, 200);
    const healthJson = await health.json();
    assert.equal(healthJson.ok, true);

    const status = await fetch(`${baseUrl}/api/status`);
    assert.equal(status.status, 200);
    const statusJson = await status.json();
    assert.equal(statusJson.freeMode, true);
    assert.equal(statusJson.paidSubscriptionsEnabled, false);
    assert.equal(statusJson.apkAvailable, true);
    assert.equal(statusJson.apkDownloadUrl, '/downloads/CineSparkAI.apk');

    const manifest = await fetch(`${baseUrl}/manifest.webmanifest`);
    assert.equal(manifest.status, 200);
    assert.match(manifest.headers.get('content-type') || '', /application\/manifest\+json/);
    const manifestJson = await manifest.json();
    assert.equal(manifestJson.name, 'CineSparkAI');
    assert.equal(manifestJson.short_name, 'CineSpark');
    assert.equal(manifestJson.display, 'standalone');
    assert.equal(manifestJson.shortcuts.length, 3);

    const sw = await fetch(`${baseUrl}/service-worker.js`);
    assert.equal(sw.status, 200);
    assert.match(sw.headers.get('cache-control') || '', /no-cache/);

    const offline = await fetch(`${baseUrl}/offline.html`);
    assert.equal(offline.status, 200);

    for (const iconPath of ['/icons/icon-192.png', '/icons/icon-512.png', '/icons/icon-maskable-192.png', '/icons/icon-maskable-512.png']) {
      const iconRes = await fetch(`${baseUrl}${iconPath}`);
      assert.equal(iconRes.status, 200);
      assert.match(iconRes.headers.get('content-type') || '', /image\/png/);
    }

    const apkRes = await fetch(`${baseUrl}/downloads/CineSparkAI.apk`);
    assert.equal(apkRes.status, 200);
    assert.match(apkRes.headers.get('content-type') || '', /android\.package-archive/);
    const apkBuf = Buffer.from(await apkRes.arrayBuffer());
    assert.equal(apkBuf.subarray(0, 2).toString('ascii'), 'PK');
    assert.ok(apkBuf.length > 1000000);

    const aiNoKey = await fetch(`${baseUrl}/api/ai/generate`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ prompt: 'Test drone shot' })
    });
    assert.equal(aiNoKey.status, 503);
  } finally {
    await new Promise((resolve) => server.close(resolve));
  }
});
