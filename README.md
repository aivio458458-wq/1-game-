# WonderKids AI

**Learn • Play • Explore • Create**

A colorful, child-safe, offline-first educational gaming platform for ages **5–12**, featuring **8 Learning Worlds**, **48 playable games**, and **1,000 open procedurally generated levels per game** across 5 difficulty stages (**Beginner**, **Explorer**, **Challenger**, **Expert**, **Master**).

## Web / GitHub Pages Structure (Root)

```text
index.html                         # Main mobile-framed entry point
404.html                           # GitHub Pages subpath-safe fallback redirect
.nojekyll                          # Disables Jekyll processing
manifest.json                      # PWA manifest (relative ./ paths)
service-worker.js                  # Offline-first service worker (dynamic scope)
css/style.css                      # 3D cartoon mobile-frame styling
js/
  app.js                           # App router, HUD, home, worlds, levels, settings
  catalog.js                       # 8 worlds, 48 games, 12 achievement badges
  level-engine.js                  # Deterministic 1,000-level engine & age scaling
  question-generator.js            # Validated procedural quiz/word/maze/puzzle generators
  progress-manager.js              # LocalStorage persistence (no backend, no login)
  sound-engine.js                  # Offline Web Audio synth (muted by default)
  games/arcade-engines.js          # Playable UI renderers for all game modes
assets/
  icon-192.png / icon-512.png      # Local PWA app icons
  hero-mascot.jpg                  # Sunny mascot hero banner
  world-learning.jpg               # Learning worlds artwork
  world-creative.jpg               # Creative Studio & Story World artwork
  world-explorer.jpg               # Science Lab & World Explorer artwork
.github/workflows/deploy-pages.yml # Automated GitHub Pages deployment workflow
```

## Native Android Project

The native Kotlin + Jetpack Compose Android version of WonderKids AI remains intact inside `app/`.

## Deploy to GitHub Pages (No 404 Errors)

1. Push this repository to GitHub on branch `main` (or `master`).
2. Open your repository on GitHub → **Settings** → **Pages**.
3. Under **Build and deployment**, choose **either**:
   - **GitHub Actions** *(Recommended)* — automatically runs `.github/workflows/deploy-pages.yml`, packages a clean `dist/` folder with `index.html`, and publishes it.
   - **Deploy from a branch** → select `main` and `/ (root)` — works immediately because `index.html`, `css/`, `js/`, `assets/`, `manifest.json`, `service-worker.js`, and `.nojekyll` are right at the repository root.
4. Visit `https://<your-username>.github.io/<repo-name>/` — WonderKids AI loads inside the mobile-phone frame on desktop and full-screen on phones, and caches itself for offline play after the first load!

## Child Safety & Privacy

- Zero AI APIs, zero backend servers, zero login required.
- Zero advertisements, chat, purchases, or external browsing links.
- Sound and music are muted until explicitly turned ON by the user.
- Parent Settings protected by a grown-up math confirmation check.
