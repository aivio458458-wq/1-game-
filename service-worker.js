/**
 * WonderKids AI — Root Offline-First PWA Service Worker (service-worker.js)
 * Safe for GitHub Pages deployment under ANY repository subpath.
 * Resolves all precached URLs dynamically against self.registration.scope.
 */

const CACHE_VERSION = 'wonderkids-ai-v1.1.0';
const STATIC_CACHE = `${CACHE_VERSION}-static`;
const RUNTIME_CACHE = `${CACHE_VERSION}-runtime`;

const CORE_SHELL_PATHS = [
  './',
  './index.html',
  './404.html',
  './manifest.json',
  './css/style.css',
  './js/app.js',
  './js/catalog.js',
  './js/level-engine.js',
  './js/question-generator.js',
  './js/progress-manager.js',
  './js/sound-engine.js',
  './js/games/arcade-engines.js',
  './assets/icon-192.png',
  './assets/icon-512.png',
  './assets/hero-mascot.jpg',
  './assets/world-learning.jpg',
  './assets/world-creative.jpg',
  './assets/world-explorer.jpg',
];

function resolveScopedUrls(paths) {
  const baseUrl = self.registration ? self.registration.scope : self.location.href;
  return paths.map((relativePath) => new URL(relativePath, baseUrl).toString());
}

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(STATIC_CACHE).then(async (cache) => {
      const urls = resolveScopedUrls(CORE_SHELL_PATHS);
      await Promise.allSettled(
        urls.map(async (url) => {
          try {
            const response = await fetch(url, { cache: 'reload' });
            if (response.ok) {
              await cache.put(url, response);
            }
          } catch (_err) {
            // Skip unreachable asset during install; runtime fetch will populate it
          }
        })
      );
      await self.skipWaiting();
    })
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) =>
        Promise.all(
          keys
            .filter((key) => !key.startsWith(CACHE_VERSION))
            .map((staleKey) => caches.delete(staleKey))
        )
      )
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  const { request } = event;
  if (request.method !== 'GET') return;

  const reqUrl = new URL(request.url);
  if (reqUrl.origin !== self.location.origin) return;

  const baseScope = self.registration ? self.registration.scope : `${self.location.origin}/`;

  // Navigation requests: network-first, falling back cleanly to cached index.html
  if (request.mode === 'navigate') {
    event.respondWith(
      fetch(request)
        .then((response) => {
          if (response.ok) {
            const clone = response.clone();
            caches.open(RUNTIME_CACHE).then((cache) => cache.put(request, clone));
          }
          return response;
        })
        .catch(async () => {
          const cachedExact = await caches.match(request);
          if (cachedExact) return cachedExact;
          const fallbackIndex = new URL('./index.html', baseScope).toString();
          return (await caches.match(fallbackIndex)) || (await caches.match(baseScope));
        })
    );
    return;
  }

  // Static local assets: cache-first with background refresh
  event.respondWith(
    caches.match(request).then((cachedResponse) => {
      const networkFetch = fetch(request)
        .then((networkResponse) => {
          if (networkResponse && networkResponse.ok) {
            const clone = networkResponse.clone();
            caches.open(RUNTIME_CACHE).then((cache) => cache.put(request, clone));
          }
          return networkResponse;
        })
        .catch(() => cachedResponse);

      return cachedResponse || networkFetch;
    })
  );
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'SKIP_WAITING') {
    self.skipWaiting();
  }
});
