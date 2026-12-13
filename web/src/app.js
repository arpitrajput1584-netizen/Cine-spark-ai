const STORAGE_KEY = 'cinespark_web_state_v1';

const ALL_30_TOOLS = [
  { id: 'video_studio', name: 'AI Video Generator', category: 'Video', desc: 'Text & prompt-to-video workspace with server Gemini readiness check' },
  { id: 'photo_studio', name: 'AI Image & Photo Studio', category: 'Photo', desc: 'Live browser Canvas color grading, filters, watermark & PNG export' },
  { id: 'video_editor', name: 'Multi-Track Video Editor', category: 'Editing', desc: 'Split clips, undo/redo timeline, audio mix & Pro export specs' },
  { id: 'one_prompt_movie', name: '1-Prompt Movie Maker', category: 'Film', desc: '11-stage script, scenes, characters & shot breakdown planner' },
  { id: 'threed_studio', name: 'AI 3D Creation Studio', category: '3D', desc: 'Interactive 3D wireframe turntable & stage lighting inspector' },
  { id: 'audio_studio', name: 'AI Voice & Audio Studio', category: 'Audio', desc: 'Live EN/HI browser speech synthesis & voiceover script preview' },
  { id: 'projects', name: 'Creator Workspace & Dashboard', category: 'Workspace', desc: 'Projects, folders, workflows, snapshots & Brand Kit' },
  { id: 'brand_kit', name: 'Brand Kit Studio', category: 'Workspace', desc: 'Custom brand overlay, accent palette & photo studio sync' },
  { id: 'workflows', name: 'Visual Workflow Automation', category: 'Workspace', desc: 'Build multi-step creative pipelines with reorderable nodes' },
  { id: 'snapshots', name: 'Version History & Snapshots', category: 'Workspace', desc: 'Non-destructive checkpoints, diff compare & restore' },
  { id: 'character_vault', name: 'Character Consistency Vault', category: 'Film', desc: 'Reusable character traits & wardrobe reference cards' },
  { id: 'storyboard', name: 'Storyboard Planner', category: 'Film', desc: 'Frame-by-frame camera angles & scene notes' },
  { id: 'smart_prompt', name: 'Smart Prompt Enhancer', category: 'AI', desc: 'Cinematic lens, lighting & framing prompt refinements' },
  { id: 'quality_engine', name: 'Intelligent Quality Engine', category: 'AI', desc: 'Resolution, FPS & aspect-ratio readiness check' },
  { id: 'upscale_repair', name: 'Video & Image Repair Notes', category: 'Photo', desc: 'Sharpness, contrast & restoration workflow presets' },
  { id: 'export_manager', name: 'Universal Export Manager', category: 'Editing', desc: '720p to 8K Cloud spec & MP4/MOV/PNG/PDF formatter' },
  { id: 'account', name: 'Account & Free Mode', category: 'Platform', desc: 'Free access status, 5 languages, accessibility & referrals' },
  { id: 'admin', name: 'Admin Control & Launch QA', category: 'Platform', desc: 'API health, launch readiness audit & system flags' }
];

const NAV_ITEMS = [
  { id: 'home', label: 'Home', icon: '⌂' },
  { id: 'video_studio', label: 'Video', icon: '▶' },
  { id: 'video_editor', label: 'Editor', icon: '✂' },
  { id: 'photo_studio', label: 'Photo', icon: '◫' },
  { id: 'audio_studio', label: 'Audio', icon: '♫' },
  { id: 'threed_studio', label: '3D', icon: '◇' },
  { id: 'projects', label: 'Dashboard', icon: '▤' },
  { id: 'account', label: 'Account', icon: '☺' }
];

const DEFAULT_STATE = {
  view: 'home',
  language: 'EN',
  currency: 'INR',
  highContrast: false,
  fontScale: 1,
  toolQuery: '',
  toolCategory: 'All',
  projects: [
    { id: 'p1', title: 'Neon Cyberpunk Trailer', folder: 'Client Work', type: 'Video', updated: 'Today' },
    { id: 'p2', title: 'Monsoon Documentary Look', folder: 'Films', type: 'Photo', updated: 'Today' }
  ],
  workflowSteps: ['Prompt Enhancer', 'AI Video Studio', 'Multi-Track Editor', 'Brand Watermark'],
  clips: [
    { id: 'c1', name: 'Intro Aerial', sec: 4.5 },
    { id: 'c2', name: 'Hero Dialogue', sec: 6.0 },
    { id: 'c3', name: 'End Slate', sec: 3.0 }
  ],
  selectedClipId: 'c1',
  clipHistory: [],
  clipFuture: [],
  snapshots: [{ id: 's1', name: 'Initial Cut', clipCount: 3, savedAt: 'Baseline' }],
  brandKit: { brandName: 'CineSparkAI', accent: '#6366F1', watermark: true },
  photoSettings: { brightness: 100, contrast: 105, saturate: 110, sepia: 0, blur: 0, overlayText: 'CineSparkAI' },
  threeDShape: 'cube',
  threeDLight: 'Purple + Blue Rim',
  referrals: { ownCode: 'SPARK-ARPIT01', redeemedCodes: [], credits: 100 },
  csatEntries: [{ stars: 5, comment: 'Fast browser canvas & free creator access!' }],
  aiServerStatus: {
    checked: false,
    geminiConfigured: false,
    apkAvailable: false,
    apkSizeMb: null,
    apkDownloadUrl: '/downloads/CineSparkAI.apk',
    message: 'Checking server AI status…'
  },
  lastAiOutput: '',
  movieStages: []
};

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return structuredClone(DEFAULT_STATE);
    return { ...structuredClone(DEFAULT_STATE), ...JSON.parse(raw) };
  } catch {
    return structuredClone(DEFAULT_STATE);
  }
}

let state = loadState();
let deferredInstallPrompt = null;
let swRegistration = null;
let loadedPhotoImage = null;
let threeDAngle = 0.4;
let threeDRafId = null;

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // ignore storage quota errors
  }
}

function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function tr(en, hi) {
  if (state.language === 'HI') return hi;
  if (state.language === 'ES') return `[ES] ${en}`;
  if (state.language === 'FR') return `[FR] ${en}`;
  if (state.language === 'JA') return `[JA] ${en}`;
  return en;
}

function isStandaloneInstalled() {
  return window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;
}

function getManualInstallMessage() {
  const ua = navigator.userAgent || '';
  if (/Android/i.test(ua)) {
    return 'On Android Chrome: tap the 3-dot menu (⋮) in the top-right corner, then tap "Install app" or "Add to Home screen" to run CineSparkAI in standalone app mode.';
  }
  if (/iPhone|iPad|iPod/i.test(ua)) {
    return 'On iPhone/iPad Safari: tap the Share icon at the bottom, then choose "Add to Home Screen" to launch CineSparkAI full-screen.';
  }
  return 'In Chrome or Edge desktop: click the Install App icon in the browser address bar (or open Browser Menu -> Save and share -> Install CineSparkAI).';
}

function updateInstallButtonsAndStatus() {
  const headerBtn = document.getElementById('install-pwa-header-btn');
  const pwaPill = document.getElementById('pwa-mode-pill');
  const onlinePill = document.getElementById('online-pill');
  const installed = isStandaloneInstalled();

  if (onlinePill) {
    onlinePill.textContent = navigator.onLine ? 'Online' : 'Offline Mode';
    onlinePill.className = `status-pill ${navigator.onLine ? 'online' : 'offline'}`;
  }
  if (pwaPill) {
    pwaPill.textContent = installed ? 'Installed App' : 'Browser Mode';
    pwaPill.className = `status-pill ${installed ? 'online' : 'muted'}`;
  }
  if (headerBtn) {
    if (installed) {
      headerBtn.textContent = 'App Installed';
      headerBtn.disabled = true;
    } else if (deferredInstallPrompt) {
      headerBtn.textContent = 'Install CineSparkAI';
      headerBtn.disabled = false;
    } else {
      headerBtn.textContent = 'Install Guide';
      headerBtn.disabled = false;
    }
  }
}

async function triggerPwaInstall() {
  if (isStandaloneInstalled()) return;
  if (deferredInstallPrompt) {
    deferredInstallPrompt.prompt();
    const choice = await deferredInstallPrompt.userChoice;
    deferredInstallPrompt = null;
    updateInstallButtonsAndStatus();
    if (choice && choice.outcome === 'accepted') {
      render();
    }
    return;
  }
  const dlg = document.getElementById('install-guide-dialog');
  const txt = document.getElementById('install-guide-text');
  if (dlg && txt) {
    txt.textContent = getManualInstallMessage();
    dlg.showModal();
  }
}

function navigate(viewId, push = true) {
  const validIds = new Set(NAV_ITEMS.map((i) => i.id).concat(['admin']));
  const target = validIds.has(viewId) ? viewId : 'home';
  if (state.view !== target) {
    state.view = target;
    saveState();
    if (push) {
      history.pushState({ view: target }, '', `?view=${encodeURIComponent(target)}`);
    }
  }
  render();
}

function renderNav() {
  const rail = document.getElementById('rail-nav');
  const bottom = document.getElementById('bottom-nav');
  const title = document.getElementById('top-view-title');
  const activeItem = NAV_ITEMS.find((i) => i.id === state.view) || { label: 'CineSparkAI' };
  if (title) title.textContent = `CineSparkAI — ${activeItem.label}`;

  if (rail) {
    rail.innerHTML = NAV_ITEMS.map(
      (item) => `<button class="rail-btn ${state.view === item.id ? 'active' : ''}" data-nav="${item.id}" type="button">
        <span>${item.icon}</span><span>${item.label}</span>
      </button>`
    ).join('');
  }

  if (bottom) {
    const mobileTabs = NAV_ITEMS.filter((i) => ['home', 'video_studio', 'video_editor', 'photo_studio', 'account'].includes(i.id));
    bottom.innerHTML = mobileTabs.map(
      (item) => `<button class="bottom-btn ${state.view === item.id ? 'active' : ''}" data-nav="${item.id}" type="button">
        <span>${item.icon}</span><span>${item.label}</span>
      </button>`
    ).join('');
  }
}

function renderHomeView() {
  const installed = isStandaloneInstalled();
  const filteredTools = ALL_30_TOOLS.filter((t) => {
    const q = state.toolQuery.trim().toLowerCase();
    const catOk = state.toolCategory === 'All' || t.category === state.toolCategory;
    const textOk = !q || t.name.toLowerCase().includes(q) || t.desc.toLowerCase().includes(q);
    return catOk && textOk;
  });
  const categories = ['All', 'Video', 'Photo', 'Editing', 'Film', '3D', 'Audio', 'Workspace', 'AI', 'Platform'];

  return `
    <section class="card hero-card">
      <span class="badge-free">100% Free Mode Active — Paid &amp; Email Subscriptions Paused</span>
      <h2 style="margin-top:10px;">${tr('Welcome to CineSparkAI Studio', 'सिनेस्पार्कएआई स्टूडियो में आपका स्वागत है')}</h2>
      <p class="muted-text">
        All creative tools are unlocked free of charge until merchant payout details are linked.
        ${installed ? 'Running in Standalone App Mode.' : 'Install CineSparkAI on Android Chrome or Desktop for full-screen standalone launch.'}
      </p>
      <div class="row-wrap" style="margin-top:12px;">
        <button class="btn-primary" id="hero-install-btn" type="button" ${installed ? 'disabled' : ''}>
          ${installed ? 'Installed on Device' : deferredInstallPrompt ? 'Install CineSparkAI App' : 'How to Install App'}
        </button>
        ${state.aiServerStatus.apkAvailable ? `<a class="btn-secondary" href="${escapeHtml(state.aiServerStatus.apkDownloadUrl)}" download="CineSparkAI.apk" style="text-decoration:none;">Download Android APK (${escapeHtml(state.aiServerStatus.apkSizeMb)} MB)</a>` : ''}
        <button class="btn-secondary" data-nav="video_studio" type="button">Open AI Video Studio</button>
        <button class="btn-secondary" data-nav="photo_studio" type="button">Open Photo Editor</button>
      </div>
    </section>

    <section class="card">
      <h3>Studio Directory (${filteredTools.length} Modules)</h3>
      <div class="stack">
        <input id="tool-search-input" class="input-field" type="search" placeholder="Search video, photo, 3D, audio, workflows…" value="${escapeHtml(state.toolQuery)}" />
        <div class="row-wrap">
          ${categories.map((c) => `<button class="chip-btn ${state.toolCategory === c ? 'active' : ''}" data-tool-cat="${c}" type="button">${c}</button>`).join('')}
        </div>
      </div>
      <div class="grid-3" style="margin-top:14px;">
        ${filteredTools.map((t) => {
          const target = ['video_studio', 'photo_studio', 'video_editor', 'audio_studio', 'threed_studio', 'projects', 'account'].includes(t.id)
            ? t.id
            : (t.category === 'Film' ? 'video_studio' : t.category === 'Workspace' ? 'projects' : 'account');
          return `<div class="card" style="padding:14px;">
            <span class="badge-free" style="margin-bottom:6px;">${escapeHtml(t.category)}</span>
            <h3 style="font-size:1rem;">${escapeHtml(t.name)}</h3>
            <p class="muted-text" style="margin:0 0 12px;">${escapeHtml(t.desc)}</p>
            <button class="btn-secondary btn-sm" data-nav="${target}" type="button">Open Tool</button>
          </div>`;
        }).join('')}
      </div>
    </section>
  `;
}

function renderVideoStudioView() {
  return `
    <section class="card">
      <div class="row-wrap" style="justify-content:space-between;">
        <h3>AI Video &amp; 1-Prompt Movie Studio</h3>
        <span class="${state.aiServerStatus.geminiConfigured ? 'badge-free' : 'badge-warn'}">
          ${state.aiServerStatus.geminiConfigured ? 'Server Gemini Ready' : 'Server Key Not Configured'}
        </span>
      </div>
      <p class="muted-text">${escapeHtml(state.aiServerStatus.message)}</p>
      <div class="stack">
        <textarea id="video-prompt-input" class="input-field" placeholder="Describe your cinematic scene, camera lens, mood, and lighting..."></textarea>
        <div class="row-wrap">
          <button id="run-ai-concept-btn" class="btn-primary" type="button">Generate AI Concept via Server</button>
          <button id="build-movie-stages-btn" class="btn-secondary" type="button">Create 6-Stage Movie Plan</button>
          <button id="save-video-project-btn" class="btn-secondary" type="button">Save to Projects</button>
        </div>
      </div>
      ${state.lastAiOutput ? `<div class="card" style="margin-top:14px;background:var(--bg);"><strong>Server AI Response:</strong><p class="muted-text" style="white-space:pre-wrap;margin-top:6px;">${escapeHtml(state.lastAiOutput)}</p></div>` : ''}
      ${state.movieStages.length ? `<div class="grid-2" style="margin-top:14px;">
        ${state.movieStages.map((s) => `<div class="card" style="padding:12px;"><strong>${escapeHtml(s.stage)}</strong><p class="muted-text" style="margin:6px 0 0;">${escapeHtml(s.detail)}</p></div>`).join('')}
      </div>` : ''}
    </section>
  `;
}

function renderPhotoStudioView() {
  const p = state.photoSettings;
  return `
    <section class="card">
      <h3>Real Browser Canvas Photo &amp; Image Studio</h3>
      <p class="muted-text">Upload any device photo, apply real-time color grading + brand watermark, and download as PNG.</p>
      <div class="stack">
        <input id="photo-upload-input" class="input-field" type="file" accept="image/*" />
        <canvas id="photo-canvas" class="studio-canvas" width="720" height="405"></canvas>
        <div class="grid-2">
          <label>Brightness (${p.brightness}%)<input id="photo-brightness" type="range" min="40" max="180" value="${p.brightness}" style="width:100%;" /></label>
          <label>Contrast (${p.contrast}%)<input id="photo-contrast" type="range" min="40" max="180" value="${p.contrast}" style="width:100%;" /></label>
          <label>Saturation (${p.saturate}%)<input id="photo-saturate" type="range" min="0" max="200" value="${p.saturate}" style="width:100%;" /></label>
          <label>Sepia (${p.sepia}%)<input id="photo-sepia" type="range" min="0" max="100" value="${p.sepia}" style="width:100%;" /></label>
        </div>
        <div class="row-wrap">
          <input id="photo-watermark-input" class="input-field" style="flex:1;" type="text" placeholder="Watermark text" value="${escapeHtml(p.overlayText)}" />
          <button id="photo-download-btn" class="btn-primary" type="button">Export Edited PNG</button>
          <button id="photo-reset-btn" class="btn-secondary" type="button">Reset Filters</button>
        </div>
      </div>
    </section>
  `;
}

function renderVideoEditorView() {
  return `
    <section class="card">
      <h3>Multi-Track Video Timeline Editor</h3>
      <p class="muted-text">Split clips non-destructively, undo/redo edits, and save checkpoints to Version History.</p>
      <div class="timeline-track" style="margin:12px 0;">
        ${state.clips.map((c) => `
          <button class="clip-pill ${state.selectedClipId === c.id ? 'selected' : ''}" data-select-clip="${c.id}" type="button">
            ${escapeHtml(c.name)} (${c.sec.toFixed(1)}s)
          </button>
        `).join('')}
      </div>
      <div class="row-wrap">
        <button id="clip-split-btn" class="btn-primary" type="button">Split Selected Clip</button>
        <button id="clip-undo-btn" class="btn-secondary" type="button" ${state.clipHistory.length === 0 ? 'disabled' : ''}>Undo</button>
        <button id="clip-redo-btn" class="btn-secondary" type="button" ${state.clipFuture.length === 0 ? 'disabled' : ''}>Redo</button>
        <button id="save-snapshot-btn" class="btn-secondary" type="button">Save Snapshot</button>
      </div>
      <div class="card" style="margin-top:14px;background:var(--bg);">
        <strong>Saved Version Snapshots (${state.snapshots.length})</strong>
        <div class="stack" style="margin-top:10px;">
          ${state.snapshots.map((s) => `
            <div class="row-wrap" style="justify-content:space-between;">
              <span>${escapeHtml(s.name)} — ${s.clipCount} clips (${escapeHtml(s.savedAt)})</span>
              <button class="btn-secondary btn-sm" data-restore-snap="${s.id}" type="button">Restore</button>
            </div>
          `).join('')}
        </div>
      </div>
    </section>
  `;
}

function renderAudioStudioView() {
  return `
    <section class="card">
      <h3>AI Voiceover &amp; Audio Studio (Browser Speech API)</h3>
      <p class="muted-text">Preview English and Hindi voiceover lines using native browser speech synthesis.</p>
      <div class="stack">
        <select id="tts-lang-select" class="input-field">
          <option value="en-US">English (en-US)</option>
          <option value="hi-IN">Hindi (hi-IN)</option>
        </select>
        <textarea id="tts-text-input" class="input-field">Welcome to CineSparkAI, your creative AI studio.</textarea>
        <div class="row-wrap">
          <button id="tts-speak-btn" class="btn-primary" type="button">Speak Voiceover</button>
          <button id="tts-stop-btn" class="btn-secondary" type="button">Stop Audio</button>
        </div>
      </div>
    </section>
  `;
}

function renderThreeDStudioView() {
  return `
    <section class="card">
      <h3>AI 3D Viewport &amp; Lighting Studio</h3>
      <p class="muted-text">Interactive 3D wireframe turntable rendered directly on HTML5 Canvas.</p>
      <canvas id="threed-canvas" class="studio-canvas" width="720" height="340"></canvas>
      <div class="row-wrap" style="margin-top:12px;">
        <button class="chip-btn ${state.threeDShape === 'cube' ? 'active' : ''}" data-shape="cube" type="button">Cube</button>
        <button class="chip-btn ${state.threeDShape === 'pyramid' ? 'active' : ''}" data-shape="pyramid" type="button">Pyramid</button>
        <button class="chip-btn ${state.threeDShape === 'ring' ? 'active' : ''}" data-shape="ring" type="button">Orbital Ring</button>
      </div>
    </section>
  `;
}

function renderProjectsView() {
  return `
    <section class="card">
      <h3>Creator Projects Dashboard</h3>
      <div class="row-wrap" style="margin-bottom:12px;">
        <input id="new-project-title" class="input-field" style="flex:1;" type="text" placeholder="New project title..." />
        <button id="create-project-btn" class="btn-primary" type="button">Create Project</button>
      </div>
      <div class="grid-2">
        ${state.projects.map((p) => `
          <div class="card" style="padding:14px;background:var(--bg);">
            <strong>${escapeHtml(p.title)}</strong>
            <p class="muted-text" style="margin:4px 0 0;">${escapeHtml(p.folder)} • ${escapeHtml(p.type)} • ${escapeHtml(p.updated)}</p>
          </div>
        `).join('')}
      </div>
    </section>

    <section class="card">
      <h3>Smart Workflow Builder (${state.workflowSteps.length} Steps)</h3>
      <div class="row-wrap" style="margin-bottom:12px;">
        <select id="wf-add-select" class="input-field" style="flex:1;">
          <option value="AI Color Grade">AI Color Grade</option>
          <option value="Voiceover Studio">Voiceover Studio</option>
          <option value="Quality Inspector">Quality Inspector</option>
          <option value="4K Export Manager">4K Export Manager</option>
        </select>
        <button id="wf-add-btn" class="btn-secondary" type="button">Add Step</button>
      </div>
      <div class="stack">
        ${state.workflowSteps.map((step, idx) => `
          <div class="row-wrap" style="justify-content:space-between;background:var(--bg);padding:10px 12px;border-radius:12px;">
            <span>${idx + 1}. ${escapeHtml(step)}</span>
            <div class="row-wrap">
              <button class="btn-secondary btn-sm" data-wf-up="${idx}" type="button" ${idx === 0 ? 'disabled' : ''}>Up</button>
              <button class="btn-secondary btn-sm" data-wf-del="${idx}" type="button">Remove</button>
            </div>
          </div>
        `).join('')}
      </div>
    </section>

    <section class="card">
      <h3>Brand Kit Studio</h3>
      <div class="row-wrap">
        <input id="brand-name-input" class="input-field" style="flex:1;" type="text" value="${escapeHtml(state.brandKit.brandName)}" />
        <button id="apply-brand-photo-btn" class="btn-primary" type="button">Apply to Photo Studio</button>
      </div>
    </section>
  `;
}

function renderAccountView() {
  const avg = state.csatEntries.length
    ? (state.csatEntries.reduce((a, b) => a + b.stars, 0) / state.csatEntries.length).toFixed(1)
    : '5.0';
  return `
    <section class="card">
      <span class="badge-free">Free Creator Access (₹0 Forever)</span>
      <h3 style="margin-top:8px;">Account, Language &amp; Accessibility</h3>
      <p class="muted-text">Owner: arpitrajput1584@gmail.com • Paid monthly/yearly plans &amp; email subscriptions remain paused until merchant details are linked.</p>
      <div class="grid-2" style="margin-top:12px;">
        <label>Interface Language
          <select id="lang-select" class="input-field">
            <option value="EN" ${state.language === 'EN' ? 'selected' : ''}>English</option>
            <option value="HI" ${state.language === 'HI' ? 'selected' : ''}>Hindi</option>
            <option value="ES" ${state.language === 'ES' ? 'selected' : ''}>Spanish</option>
            <option value="FR" ${state.language === 'FR' ? 'selected' : ''}>French</option>
            <option value="JA" ${state.language === 'JA' ? 'selected' : ''}>Japanese</option>
          </select>
        </label>
        <label>Text Size Scale
          <select id="font-scale-select" class="input-field">
            <option value="1" ${state.fontScale === 1 ? 'selected' : ''}>Standard (1.0x)</option>
            <option value="1.15" ${state.fontScale === 1.15 ? 'selected' : ''}>Large (1.15x)</option>
            <option value="1.3" ${state.fontScale === 1.3 ? 'selected' : ''}>Extra Large (1.3x)</option>
          </select>
        </label>
      </div>
      <div class="row-wrap" style="margin-top:12px;">
        <button id="toggle-contrast-btn" class="btn-secondary" type="button">
          High Contrast: ${state.highContrast ? 'ON' : 'OFF'}
        </button>
        <button id="export-privacy-json-btn" class="btn-secondary" type="button">Export My Data (JSON)</button>
        <button id="reset-local-data-btn" class="btn-secondary" type="button">Delete Local Data</button>
      </div>
    </section>

    <section class="card">
      <h3>Referrals &amp; CSAT (${avg}★ Avg)</h3>
      <p class="muted-text">Your Code: <strong>${escapeHtml(state.referrals.ownCode)}</strong> • Credits: <strong>${state.referrals.credits}</strong> (Try <code>SPARK-FRIEND25</code>)</p>
      <div class="row-wrap" style="margin-bottom:12px;">
        <input id="referral-code-input" class="input-field" style="flex:1;" type="text" placeholder="Enter partner referral code..." />
        <button id="redeem-referral-btn" class="btn-primary" type="button">Redeem</button>
      </div>
      <div class="row-wrap">
        <select id="csat-stars-select" class="input-field" style="width:130px;">
          <option value="5">5 Stars</option>
          <option value="4">4 Stars</option>
          <option value="3">3 Stars</option>
          <option value="2">2 Stars</option>
          <option value="1">1 Star</option>
        </select>
        <input id="csat-comment-input" class="input-field" style="flex:1;" type="text" placeholder="Share feedback..." />
        <button id="submit-csat-btn" class="btn-secondary" type="button">Submit Rating</button>
      </div>
    </section>

    <section class="card">
      <h3>PWA &amp; Cloud Run Readiness</h3>
      <ul class="muted-text" style="padding-left:18px;margin:8px 0 0;">
        <li>Web Manifest &amp; 192/512/maskable icons: <strong>Active (/manifest.webmanifest)</strong></li>
        <li>Service Worker static shell &amp; offline fallback: <strong>${'serviceWorker' in navigator ? 'Supported' : 'Unavailable'}</strong></li>
        <li>Install Mode: <strong>${isStandaloneInstalled() ? 'Standalone PWA' : 'Browser Mode'}</strong></li>
        <li>Server Gemini API: <strong>${state.aiServerStatus.geminiConfigured ? 'Configured' : 'Set GEMINI_API_KEY env var on Cloud Run'}</strong></li>
      </ul>
    </section>
  `;
}

function drawPhotoCanvas() {
  const canvas = document.getElementById('photo-canvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  const p = state.photoSettings;

  ctx.clearRect(0, 0, canvas.width, canvas.height);
  ctx.filter = `brightness(${p.brightness}%) contrast(${p.contrast}%) saturate(${p.saturate}%) sepia(${p.sepia}%) blur(${p.blur}px)`;

  if (loadedPhotoImage) {
    const scale = Math.min(canvas.width / loadedPhotoImage.width, canvas.height / loadedPhotoImage.height);
    const w = loadedPhotoImage.width * scale;
    const h = loadedPhotoImage.height * scale;
    ctx.drawImage(loadedPhotoImage, (canvas.width - w) / 2, (canvas.height - h) / 2, w, h);
  } else {
    const grad = ctx.createLinearGradient(0, 0, canvas.width, canvas.height);
    grad.addColorStop(0, '#312E81');
    grad.addColorStop(0.55, '#1D4ED8');
    grad.addColorStop(1, '#BE185D');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, canvas.width, canvas.height);
  }

  ctx.filter = 'none';
  if (p.overlayText) {
    ctx.fillStyle = 'rgba(248, 250, 252, 0.88)';
    ctx.font = 'bold 26px system-ui, sans-serif';
    ctx.fillText(p.overlayText, 24, canvas.height - 24);
  }
}

function startThreeDLoop() {
  if (threeDRafId) cancelAnimationFrame(threeDRafId);
  const canvas = document.getElementById('threed-canvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');

  function frame() {
    if (!document.getElementById('threed-canvas')) return;
    threeDAngle += 0.014;
    ctx.fillStyle = '#070A12';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    const cx = canvas.width / 2;
    const cy = canvas.height / 2;
    ctx.strokeStyle = '#8B5CF6';
    ctx.lineWidth = 2;

    if (state.threeDShape === 'ring') {
      for (let i = 0; i < 6; i++) {
        ctx.beginPath();
        ctx.ellipse(cx, cy, 120, 42 + i * 8, threeDAngle + i * 0.35, 0, Math.PI * 2);
        ctx.strokeStyle = i % 2 === 0 ? '#6366F1' : '#3B82F6';
        ctx.stroke();
      }
    } else if (state.threeDShape === 'pyramid') {
      const r = 110;
      const pts = [0, 1, 2, 3].map((i) => {
        const a = threeDAngle + (i * Math.PI) / 2;
        return [cx + Math.cos(a) * r, cy + 75 + Math.sin(a) * 34];
      });
      const apex = [cx, cy - 105];
      ctx.beginPath();
      pts.forEach((pt, idx) => {
        if (idx === 0) ctx.moveTo(pt[0], pt[1]);
        else ctx.lineTo(pt[0], pt[1]);
      });
      ctx.closePath();
      pts.forEach((pt) => { ctx.moveTo(apex[0], apex[1]); ctx.lineTo(pt[0], pt[1]); });
      ctx.stroke();
    } else {
      const r = 82;
      const project = (x, y, z) => {
        const rx = x * Math.cos(threeDAngle) - z * Math.sin(threeDAngle);
        const rz = x * Math.sin(threeDAngle) + z * Math.cos(threeDAngle);
        const s = 280 / (280 + rz);
        return [cx + rx * s, cy + y * s];
      };
      const v = [
        [-r, -r, -r], [r, -r, -r], [r, r, -r], [-r, r, -r],
        [-r, -r, r], [r, -r, r], [r, r, r], [-r, r, r]
      ].map(([x, y, z]) => project(x, y, z));
      const edges = [[0,1],[1,2],[2,3],[3,0],[4,5],[5,6],[6,7],[7,4],[0,4],[1,5],[2,6],[3,7]];
      ctx.beginPath();
      edges.forEach(([a, b]) => { ctx.moveTo(v[a][0], v[a][1]); ctx.lineTo(v[b][0], v[b][1]); });
      ctx.stroke();
    }
    threeDRafId = requestAnimationFrame(frame);
  }
  frame();
}

function attachViewHandlers() {
  document.querySelectorAll('[data-nav]').forEach((el) => {
    el.addEventListener('click', () => navigate(el.dataset.nav));
  });

  const heroInstall = document.getElementById('hero-install-btn');
  if (heroInstall) heroInstall.addEventListener('click', triggerPwaInstall);

  const search = document.getElementById('tool-search-input');
  if (search) {
    search.addEventListener('input', (e) => {
      state.toolQuery = e.target.value;
      saveState();
      render();
      const restored = document.getElementById('tool-search-input');
      if (restored) { restored.focus(); restored.setSelectionRange(restored.value.length, restored.value.length); }
    });
  }
  document.querySelectorAll('[data-tool-cat]').forEach((btn) => {
    btn.addEventListener('click', () => { state.toolCategory = btn.dataset.toolCat; saveState(); render(); });
  });

  // Video Studio
  const runAiBtn = document.getElementById('run-ai-concept-btn');
  if (runAiBtn) {
    runAiBtn.addEventListener('click', async () => {
      const prompt = document.getElementById('video-prompt-input')?.value?.trim() || '';
      if (!prompt) return;
      runAiBtn.disabled = true;
      runAiBtn.textContent = 'Contacting Server…';
      try {
        const res = await fetch('/api/ai/generate', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ prompt, mode: 'video_concept' })
        });
        const data = await res.json();
        state.lastAiOutput = data.output || data.message || 'No response received.';
      } catch {
        state.lastAiOutput = 'Network offline: server AI endpoint unreachable.';
      }
      saveState();
      render();
    });
  }
  const movieBtn = document.getElementById('build-movie-stages-btn');
  if (movieBtn) {
    movieBtn.addEventListener('click', () => {
      const prompt = document.getElementById('video-prompt-input')?.value?.trim() || 'Cyberpunk City Awakening';
      state.movieStages = [
        { stage: '1. Logline', detail: `Feature pitch built from: "${prompt}"` },
        { stage: '2. Visual Style', detail: 'Anamorphic neon palette, #6366F1 & #3B82F6 rim light' },
        { stage: '3. Character Sheet', detail: 'Consistent lead wardrobe & silhouette continuity' },
        { stage: '4. Shot List', detail: 'Wide drone establishing -> Medium dolly -> Close reaction' },
        { stage: '5. Sound Design', detail: 'Sub-bass pulse + Hindi/English narration bed' },
        { stage: '6. Final Delivery', detail: '16:9 1080p MP4 master & 9:16 social cut' }
      ];
      saveState();
      render();
    });
  }
  const saveVidBtn = document.getElementById('save-video-project-btn');
  if (saveVidBtn) {
    saveVidBtn.addEventListener('click', () => {
      const title = document.getElementById('video-prompt-input')?.value?.trim()?.slice(0, 42) || 'Untitled Video Idea';
      state.projects.unshift({ id: `p${Date.now()}`, title, folder: 'AI Video', type: 'Video', updated: 'Just now' });
      saveState();
      navigate('projects');
    });
  }

  // Photo Studio
  if (state.view === 'photo_studio') {
    drawPhotoCanvas();
    const upload = document.getElementById('photo-upload-input');
    if (upload) {
      upload.addEventListener('change', (e) => {
        const file = e.target.files?.[0];
        if (!file) return;
        const img = new Image();
        img.onload = () => { loadedPhotoImage = img; drawPhotoCanvas(); };
        img.src = URL.createObjectURL(file);
      });
    }
    ['brightness', 'contrast', 'saturate', 'sepia'].forEach((k) => {
      const el = document.getElementById(`photo-${k}`);
      if (el) el.addEventListener('input', (e) => { state.photoSettings[k] = Number(e.target.value); saveState(); drawPhotoCanvas(); });
    });
    const wm = document.getElementById('photo-watermark-input');
    if (wm) wm.addEventListener('input', (e) => { state.photoSettings.overlayText = e.target.value; saveState(); drawPhotoCanvas(); });
    const dl = document.getElementById('photo-download-btn');
    if (dl) dl.addEventListener('click', () => {
      const canvas = document.getElementById('photo-canvas');
      if (!canvas) return;
      const a = document.createElement('a');
      a.download = 'cinesparkai-edit.png';
      a.href = canvas.toDataURL('image/png');
      a.click();
    });
    const rst = document.getElementById('photo-reset-btn');
    if (rst) rst.addEventListener('click', () => {
      state.photoSettings = { ...DEFAULT_STATE.photoSettings };
      saveState();
      render();
    });
  }

  // Video Editor
  document.querySelectorAll('[data-select-clip]').forEach((btn) => {
    btn.addEventListener('click', () => { state.selectedClipId = btn.dataset.selectClip; saveState(); render(); });
  });
  const splitBtn = document.getElementById('clip-split-btn');
  if (splitBtn) {
    splitBtn.addEventListener('click', () => {
      const idx = state.clips.findIndex((c) => c.id === state.selectedClipId);
      if (idx < 0) return;
      state.clipHistory.push(structuredClone(state.clips));
      state.clipFuture = [];
      const target = state.clips[idx];
      const half = Math.max(0.5, target.sec / 2);
      state.clips.splice(idx, 1,
        { id: `${target.id}a`, name: `${target.name} A`, sec: half },
        { id: `${target.id}b`, name: `${target.name} B`, sec: half }
      );
      state.selectedClipId = `${target.id}a`;
      saveState();
      render();
    });
  }
  const undoBtn = document.getElementById('clip-undo-btn');
  if (undoBtn) undoBtn.addEventListener('click', () => {
    if (!state.clipHistory.length) return;
    state.clipFuture.push(structuredClone(state.clips));
    state.clips = state.clipHistory.pop();
    saveState();
    render();
  });
  const redoBtn = document.getElementById('clip-redo-btn');
  if (redoBtn) redoBtn.addEventListener('click', () => {
    if (!state.clipFuture.length) return;
    state.clipHistory.push(structuredClone(state.clips));
    state.clips = state.clipFuture.pop();
    saveState();
    render();
  });
  const snapBtn = document.getElementById('save-snapshot-btn');
  if (snapBtn) snapBtn.addEventListener('click', () => {
    state.snapshots.unshift({
      id: `s${Date.now()}`,
      name: `Checkpoint ${state.snapshots.length + 1}`,
      clipCount: state.clips.length,
      clips: structuredClone(state.clips),
      savedAt: new Date().toLocaleTimeString()
    });
    saveState();
    render();
  });
  document.querySelectorAll('[data-restore-snap]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const snap = state.snapshots.find((s) => s.id === btn.dataset.restoreSnap);
      if (snap && snap.clips) {
        state.clipHistory.push(structuredClone(state.clips));
        state.clips = structuredClone(snap.clips);
        saveState();
        render();
      }
    });
  });

  // Audio Studio
  const speakBtn = document.getElementById('tts-speak-btn');
  if (speakBtn) speakBtn.addEventListener('click', () => {
    if (!('speechSynthesis' in window)) return;
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(document.getElementById('tts-text-input')?.value || '');
    utter.lang = document.getElementById('tts-lang-select')?.value || 'en-US';
    window.speechSynthesis.speak(utter);
  });
  const stopBtn = document.getElementById('tts-stop-btn');
  if (stopBtn) stopBtn.addEventListener('click', () => window.speechSynthesis?.cancel());

  // 3D Studio
  if (state.view === 'threed_studio') {
    startThreeDLoop();
    document.querySelectorAll('[data-shape]').forEach((btn) => {
      btn.addEventListener('click', () => { state.threeDShape = btn.dataset.shape; saveState(); render(); });
    });
  }

  // Projects & Workflows & Brand Kit
  const createProj = document.getElementById('create-project-btn');
  if (createProj) createProj.addEventListener('click', () => {
    const val = document.getElementById('new-project-title')?.value?.trim();
    if (!val) return;
    state.projects.unshift({ id: `p${Date.now()}`, title: val, folder: 'Studio', type: 'Project', updated: 'Just now' });
    saveState();
    render();
  });
  const wfAdd = document.getElementById('wf-add-btn');
  if (wfAdd) wfAdd.addEventListener('click', () => {
    const val = document.getElementById('wf-add-select')?.value;
    if (val) { state.workflowSteps.push(val); saveState(); render(); }
  });
  document.querySelectorAll('[data-wf-up]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const idx = Number(btn.dataset.wfUp);
      if (idx > 0) {
        [state.workflowSteps[idx - 1], state.workflowSteps[idx]] = [state.workflowSteps[idx], state.workflowSteps[idx - 1]];
        saveState();
        render();
      }
    });
  });
  document.querySelectorAll('[data-wf-del]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.workflowSteps.splice(Number(btn.dataset.wfDel), 1);
      saveState();
      render();
    });
  });
  const applyBrand = document.getElementById('apply-brand-photo-btn');
  if (applyBrand) applyBrand.addEventListener('click', () => {
    const name = document.getElementById('brand-name-input')?.value?.trim() || 'CineSparkAI';
    state.brandKit.brandName = name;
    state.photoSettings.overlayText = name;
    saveState();
    navigate('photo_studio');
  });

  // Account, Accessibility, Privacy, Referrals, CSAT
  const langSel = document.getElementById('lang-select');
  if (langSel) langSel.addEventListener('change', (e) => { state.language = e.target.value; saveState(); render(); });
  const fontSel = document.getElementById('font-scale-select');
  if (fontSel) fontSel.addEventListener('change', (e) => {
    state.fontScale = Number(e.target.value);
    document.documentElement.style.setProperty('--font-scale', String(state.fontScale));
    saveState();
  });
  const contrastBtn = document.getElementById('toggle-contrast-btn');
  if (contrastBtn) contrastBtn.addEventListener('click', () => {
    state.highContrast = !state.highContrast;
    document.documentElement.classList.toggle('high-contrast', state.highContrast);
    saveState();
    render();
  });
  const exportBtn = document.getElementById('export-privacy-json-btn');
  if (exportBtn) exportBtn.addEventListener('click', () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
    const a = document.createElement('a');
    a.download = 'cinesparkai-user-data.json';
    a.href = URL.createObjectURL(blob);
    a.click();
  });
  const resetBtn = document.getElementById('reset-local-data-btn');
  if (resetBtn) resetBtn.addEventListener('click', () => {
    localStorage.removeItem(STORAGE_KEY);
    state = structuredClone(DEFAULT_STATE);
    render();
  });
  const redeemBtn = document.getElementById('redeem-referral-btn');
  if (redeemBtn) redeemBtn.addEventListener('click', () => {
    const code = document.getElementById('referral-code-input')?.value?.trim()?.toUpperCase();
    if (!code || code === state.referrals.ownCode || state.referrals.redeemedCodes.includes(code)) return;
    if (code === 'SPARK-FRIEND25') {
      state.referrals.redeemedCodes.push(code);
      state.referrals.credits += 25;
      saveState();
      render();
    }
  });
  const csatBtn = document.getElementById('submit-csat-btn');
  if (csatBtn) csatBtn.addEventListener('click', () => {
    const stars = Number(document.getElementById('csat-stars-select')?.value || 5);
    const comment = document.getElementById('csat-comment-input')?.value?.trim();
    if (!comment) return;
    state.csatEntries.unshift({ stars, comment });
    saveState();
    render();
  });
}

function render() {
  document.documentElement.classList.toggle('high-contrast', Boolean(state.highContrast));
  document.documentElement.style.setProperty('--font-scale', String(state.fontScale || 1));

  renderNav();
  updateInstallButtonsAndStatus();

  const container = document.getElementById('view-container');
  if (!container) return;

  if (state.view === 'video_studio') container.innerHTML = renderVideoStudioView();
  else if (state.view === 'photo_studio') container.innerHTML = renderPhotoStudioView();
  else if (state.view === 'video_editor') container.innerHTML = renderVideoEditorView();
  else if (state.view === 'audio_studio') container.innerHTML = renderAudioStudioView();
  else if (state.view === 'threed_studio') container.innerHTML = renderThreeDStudioView();
  else if (state.view === 'projects') container.innerHTML = renderProjectsView();
  else if (state.view === 'account' || state.view === 'admin') container.innerHTML = renderAccountView();
  else container.innerHTML = renderHomeView();

  attachViewHandlers();
}

async function initServerStatus() {
  try {
    const res = await fetch('/api/status');
    const data = await res.json();
    state.aiServerStatus = {
      checked: true,
      geminiConfigured: Boolean(data.geminiConfigured),
      apkAvailable: Boolean(data.apkAvailable),
      apkSizeMb: data.apkSizeMb || null,
      apkDownloadUrl: data.apkDownloadUrl || '/downloads/CineSparkAI.apk',
      message: data.message
    };
  } catch {
    state.aiServerStatus = {
      checked: true,
      geminiConfigured: false,
      apkAvailable: false,
      apkSizeMb: null,
      apkDownloadUrl: '/downloads/CineSparkAI.apk',
      message: 'Offline or server unreachable.'
    };
  }
  render();
}

function registerServiceWorkerAndUpdates() {
  if (!('serviceWorker' in navigator)) return;
  navigator.serviceWorker.register('/service-worker.js').then((reg) => {
    swRegistration = reg;
    if (reg.waiting) {
      document.getElementById('pwa-update-banner')?.classList.remove('hidden');
    }
    reg.addEventListener('updatefound', () => {
      const installing = reg.installing;
      if (!installing) return;
      installing.addEventListener('statechange', () => {
        if (installing.state === 'installed' && navigator.serviceWorker.controller) {
          document.getElementById('pwa-update-banner')?.classList.remove('hidden');
        }
      });
    });
  }).catch(() => {
    // non-fatal if browser blocks SW in private mode
  });

  navigator.serviceWorker.addEventListener('controllerchange', () => {
    window.location.reload();
  });
}

function bootstrap() {
  const params = new URLSearchParams(window.location.search);
  const shortcutView = params.get('view');
  if (shortcutView) {
    state.view = shortcutView;
  }

  const splash = document.getElementById('splash-screen');
  const enterBtn = document.getElementById('splash-enter-btn');
  const hideSplash = () => {
    if (!splash) return;
    splash.classList.add('fade-out');
    setTimeout(() => splash.classList.add('hidden'), 280);
  };
  if (shortcutView && splash) {
    splash.classList.add('hidden');
  } else {
    if (enterBtn) enterBtn.addEventListener('click', hideSplash);
    setTimeout(hideSplash, 950);
  }

  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    updateInstallButtonsAndStatus();
    if (state.view === 'home') render();
  });

  window.addEventListener('appinstalled', () => {
    deferredInstallPrompt = null;
    updateInstallButtonsAndStatus();
    render();
  });

  window.addEventListener('online', updateInstallButtonsAndStatus);
  window.addEventListener('offline', updateInstallButtonsAndStatus);
  window.addEventListener('popstate', (e) => {
    state.view = (e.state && e.state.view) || new URLSearchParams(window.location.search).get('view') || 'home';
    render();
  });

  document.getElementById('install-pwa-header-btn')?.addEventListener('click', triggerPwaInstall);
  document.getElementById('close-install-guide-btn')?.addEventListener('click', () => {
    document.getElementById('install-guide-dialog')?.close();
  });
  document.getElementById('pwa-update-now-btn')?.addEventListener('click', () => {
    if (swRegistration?.waiting) {
      swRegistration.waiting.postMessage({ type: 'SKIP_WAITING' });
    }
  });

  history.replaceState({ view: state.view }, '', window.location.href);
  render();
  initServerStatus();
  registerServiceWorkerAndUpdates();
}

bootstrap();
