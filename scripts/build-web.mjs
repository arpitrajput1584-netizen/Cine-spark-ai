import fs from 'node:fs';
import path from 'node:path';

const rootDir = process.cwd();
const srcDir = path.join(rootDir, 'web', 'src');
const distDir = path.join(rootDir, 'web', 'dist');

function copyRecursive(from, to) {
  fs.mkdirSync(to, { recursive: true });
  for (const entry of fs.readdirSync(from, { withFileTypes: true })) {
    const srcPath = path.join(from, entry.name);
    const destPath = path.join(to, entry.name);
    if (entry.isDirectory()) {
      copyRecursive(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

fs.rmSync(distDir, { recursive: true, force: true });
copyRecursive(srcDir, distDir);

// Bundle latest compiled Android APK into web/dist/downloads/CineSparkAI.apk if present
const candidateApks = [
  path.join(srcDir, 'downloads', 'CineSparkAI.apk'),
  path.join(rootDir, 'app', 'build', 'outputs', 'apk', 'debug', 'app-debug.apk'),
  path.join(rootDir, '.build-outputs', 'app-debug.apk')
];
const foundApk = candidateApks.find((p) => fs.existsSync(p));
if (foundApk) {
  const downloadsDir = path.join(distDir, 'downloads');
  fs.mkdirSync(downloadsDir, { recursive: true });
  const targetApk = path.join(downloadsDir, 'CineSparkAI.apk');
  if (!fs.existsSync(targetApk)) {
    fs.copyFileSync(foundApk, targetApk);
  }
}

const requiredFiles = [
  'index.html',
  'styles.css',
  'app.js',
  'manifest.webmanifest',
  'service-worker.js',
  'offline.html',
  'icons/icon-192.png',
  'icons/icon-512.png',
  'icons/icon-maskable-192.png',
  'icons/icon-maskable-512.png'
];

for (const rel of requiredFiles) {
  const full = path.join(distDir, rel);
  if (!fs.existsSync(full)) {
    throw new Error(`Missing required web build artifact: ${rel}`);
  }
}

console.log(`Built CineSparkAI web bundle into ${distDir} (APK bundled: ${Boolean(foundApk)})`);
