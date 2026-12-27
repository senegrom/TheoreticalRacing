// Service worker: the game without a network. It keeps one version of the page, checked against its hashes, and answers for its files;
// everything else goes to the network. An open page changes over to a newer version as its next race starts (offline.js).
const VERSION = 0, FILES = {}; // the time of the commit, and name: SHA-256; written by the build (web/scripts/site_artifact.py)
const SCOPE = self.registration.scope;
const OURS = 'theoretical-racing '; // other apps of this origin have caches too
const CACHE = OURS + VERSION;
const address = name => SCOPE + (name === 'index.html' ? '' : name);

async function isRight(name, response) {
  if (!response?.ok) return false;
  const hash = await crypto.subtle.digest('SHA-256', await response.clone().arrayBuffer());
  return Array.from(new Uint8Array(hash), b => b.toString(16).padStart(2, '0')).join('') === FILES[name];
}

/** A file of this version, out of the store if it has not changed. For some minutes after a release a cache on the way answers with
 *  the version before, whatever it is asked. Then this one is not installed: what is stored stays, and the next time that a page
 *  looks for a newer version, the browser tries again. */
async function file(name) {
  let response = await caches.match(address(name));
  if (!await isRight(name, response)) response = await fetch(address(name), {cache: 'no-cache'});
  if (!await isRight(name, response)) throw new Error(`The site does not have this version's ${name} yet`);
  return response;
}

async function store() {
  const names = Object.keys(FILES), files = await Promise.all(names.map(file)), cache = await caches.open(CACHE);
  await Promise.all(names.map((name, i) => cache.put(address(name), files[i])));
}

async function isWhole() {
  const cache = await caches.open(CACHE), right = await Promise.all(Object.keys(FILES).map(async name => isRight(name, await cache.match(address(name)))));
  return right.every(Boolean);
}

self.addEventListener('install', event => event.waitUntil((async () => {
  // Another cache on the way can still have an older version of this script, too.
  if ((await caches.keys()).some(name => name.startsWith(OURS) && Number(name.slice(OURS.length)) > VERSION)) throw new Error('A newer version is stored');
  await store();
  await self.skipWaiting();
})()));

self.addEventListener('activate', event => event.waitUntil((async () => {
  for (const name of await caches.keys()) if (name.startsWith(OURS) && name !== CACHE) await caches.delete(name);
  await self.clients.claim();
  for (const page of await self.clients.matchAll()) page.postMessage(VERSION);
})()));

// A page asks which version is stored, and for a newer one. A browser can have thrown files away in the meantime: then the answer is 0,
// for none, and this version's number once they have come again. (If the page itself called update(), WebKit could lose this and all
// later updates when that page goes in the middle of it.)
self.addEventListener('message', event => {
  event.waitUntil((async () => {
    if (!await isWhole()) {
      event.source?.postMessage(0);
      await store();
    }
    event.source?.postMessage(VERSION);
  })().catch(() => {}));
  event.waitUntil(self.registration.update().catch(() => {}));
});

self.addEventListener('fetch', event => {
  const {request} = event, name = request.url.slice(SCOPE.length).split(/[?#]/)[0] || 'index.html';
  if (request.method !== 'GET' || !request.url.startsWith(SCOPE) || !Object.keys(FILES).includes(name)) return;
  const stored = caches.open(CACHE).then(cache => cache.match(address(name))).catch(() => {}); // A broken store must not shut anybody out.
  event.respondWith(stored.then(response => response ?? fetch(request)));
});
