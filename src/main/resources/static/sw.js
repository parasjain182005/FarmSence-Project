// ─────────────────────────────────────────────────────────────
//  FarmSense — Service Worker (Offline PWA)
//  Strategy: Network-first with cache fallback for pages/assets
//            Cache-first for static resources (fonts, icons)
// ─────────────────────────────────────────────────────────────

const CACHE_NAME    = 'farmsense-v2';
const OFFLINE_URL   = '/offline.html';

// Core shell files to pre-cache on install
const PRECACHE_URLS = [
  '/',
  '/login.html',
  '/offline.html',
  '/manifest.json',
];

// ── Install — cache core shell ────────────────────────────────
self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => {
      console.log('[SW] Pre-caching core shell');
      return cache.addAll(PRECACHE_URLS);
    })
  );
  self.skipWaiting();
});

// ── Activate — clean old caches ───────────────────────────────
self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key !== CACHE_NAME)
          .map((key) => {
            console.log('[SW] Removing old cache:', key);
            return caches.delete(key);
          })
      )
    )
  );
  self.clients.claim();
});

// ── Fetch — network-first with offline fallback ───────────────
self.addEventListener('fetch', (event) => {
  const { request } = event;

  // Skip non-GET requests (POST to APIs, etc.)
  if (request.method !== 'GET') return;

  // Skip API/auth calls — these should never be cached
  const url = new URL(request.url);
  const skipPaths = ['/auth/', '/produce', '/advisory', '/market', '/tasks',
                     '/weather', '/soil', '/yield', '/image', '/diagnoses',
                     '/health', '/generateContent', '/schemes'];
  if (skipPaths.some(p => url.pathname.startsWith(p))) return;

  event.respondWith(
    // Strategy: Try network first
    fetch(request)
      .then((response) => {
        // Cache successful responses for offline use
        if (response.ok) {
          const clone = response.clone();
          caches.open(CACHE_NAME).then((cache) => {
            cache.put(request, clone);
          });
        }
        return response;
      })
      .catch(async () => {
        // Network failed — try cache
        const cached = await caches.match(request);
        if (cached) return cached;

        // If it's a page navigation and nothing in cache, show offline page
        if (request.mode === 'navigate') {
          return caches.match(OFFLINE_URL);
        }

        // Return a simple 503 for other failed requests
        return new Response('Offline', {
          status: 503,
          statusText: 'Service Unavailable',
        });
      })
  );
});

// ── Background sync placeholder (future enhancement) ──────────
self.addEventListener('message', (event) => {
  if (event.data === 'skipWaiting') {
    self.skipWaiting();
  }
});
