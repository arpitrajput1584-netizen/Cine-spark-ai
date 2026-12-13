import express from 'express';
import fs from 'node:fs';
import path from 'node:path';

export function createApp() {
  const app = express();
  const rootDir = process.cwd();
  const distDir = path.join(rootDir, 'web', 'dist');

  app.disable('x-powered-by');
  app.use(express.json({ limit: '1mb' }));

  app.use((req, res, next) => {
    res.setHeader('X-Content-Type-Options', 'nosniff');
    res.setHeader('X-Frame-Options', 'SAMEORIGIN');
    res.setHeader('Referrer-Policy', 'strict-origin-when-cross-origin');
    next();
  });

  function resolveApkPath() {
    const candidates = [
      path.join(distDir, 'downloads', 'CineSparkAI.apk'),
      path.join(rootDir, 'web', 'src', 'downloads', 'CineSparkAI.apk'),
      path.join(rootDir, 'app', 'build', 'outputs', 'apk', 'debug', 'app-debug.apk'),
      path.join(rootDir, '.build-outputs', 'app-debug.apk')
    ];
    return candidates.find((p) => fs.existsSync(p)) || null;
  }

  app.get('/healthz', (req, res) => {
    res.status(200).json({ ok: true, service: 'cinesparkai', port: process.env.PORT || 8080 });
  });

  app.get('/api/status', (req, res) => {
    const geminiConfigured = Boolean(process.env.GEMINI_API_KEY && process.env.GEMINI_API_KEY.trim());
    const apkPath = resolveApkPath();
    const apkSizeBytes = apkPath ? fs.statSync(apkPath).size : 0;
    res.json({
      service: 'CineSparkAI',
      freeMode: true,
      paidSubscriptionsEnabled: false,
      geminiConfigured,
      apkAvailable: Boolean(apkPath),
      apkSizeMb: apkSizeBytes ? (apkSizeBytes / (1024 * 1024)).toFixed(1) : null,
      apkDownloadUrl: apkPath ? '/downloads/CineSparkAI.apk' : null,
      message: geminiConfigured
        ? 'Server Gemini API key is configured for live creative concept generation.'
        : 'Server Gemini API key is not configured yet (set GEMINI_API_KEY in Cloud Run). Local photo, timeline, audio, and 3D tools remain active.'
    });
  });

  app.post('/api/ai/generate', async (req, res) => {
    const prompt = typeof req.body?.prompt === 'string' ? req.body.prompt.trim() : '';
    if (!prompt) {
      return res.status(400).json({ error: 'Prompt is required.' });
    }
    const apiKey = process.env.GEMINI_API_KEY?.trim();
    if (!apiKey) {
      return res.status(503).json({
        configured: false,
        message: 'GEMINI_API_KEY is not set on the server. Configure GEMINI_API_KEY in Cloud Run environment variables/Secrets to enable live server-side Gemini generation.'
      });
    }

    try {
      const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(apiKey)}`;
      const upstream = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          contents: [
            {
              parts: [
                {
                  text: `You are a concise cinematic director assistant for CineSparkAI. Given this user prompt, write a structured 4-bullet visual shot & lighting plan:\n\n${prompt}`
                }
              ]
            }
          ]
        })
      });
      if (!upstream.ok) {
        return res.status(502).json({ configured: true, message: `Gemini API returned HTTP ${upstream.status}.` });
      }
      const data = await upstream.json();
      const text = data?.candidates?.[0]?.content?.parts?.[0]?.text || 'No response text generated.';
      return res.json({ configured: true, output: text });
    } catch {
      return res.status(502).json({ configured: true, message: 'Failed to reach Gemini API from server.' });
    }
  });

  app.get('/downloads/CineSparkAI.apk', (req, res) => {
    const apkPath = resolveApkPath();
    if (!apkPath) {
      return res.status(404).json({ error: 'CineSparkAI.apk build is not currently present on disk.' });
    }
    res.setHeader('Content-Type', 'application/vnd.android.package-archive');
    res.setHeader('Content-Disposition', 'attachment; filename="CineSparkAI.apk"');
    res.setHeader('Cache-Control', 'no-cache');
    return res.sendFile(apkPath);
  });

  app.get('/manifest.webmanifest', (req, res) => {
    res.type('application/manifest+json');
    res.setHeader('Cache-Control', 'no-cache');
    res.sendFile(path.join(distDir, 'manifest.webmanifest'));
  });

  app.get('/service-worker.js', (req, res) => {
    res.type('application/javascript');
    res.setHeader('Cache-Control', 'no-cache, no-store, must-revalidate');
    res.sendFile(path.join(distDir, 'service-worker.js'));
  });

  app.use(express.static(distDir, {
    setHeaders: (res, filePath) => {
      if (filePath.endsWith('.html')) {
        res.setHeader('Cache-Control', 'no-cache');
      } else if (filePath.includes(`${path.sep}icons${path.sep}`)) {
        res.setHeader('Cache-Control', 'public, max-age=604800');
      }
    }
  }));

  app.get('*', (req, res) => {
    if (req.path.startsWith('/api/') || req.path.startsWith('/icons/') || req.path.startsWith('/downloads/')) {
      return res.status(404).json({ error: 'Not found' });
    }
    return res.sendFile(path.join(distDir, 'index.html'));
  });

  return app;
}

if (import.meta.url === `file://${process.argv[1]}`) {
  const port = Number(process.env.PORT || 8080);
  const app = createApp();
  app.listen(port, '0.0.0.0', () => {
    console.log(`CineSparkAI server listening on http://0.0.0.0:${port}`);
  });
}
