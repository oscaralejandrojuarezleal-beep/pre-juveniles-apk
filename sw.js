/* La app se mudó: se borra lo guardado por la versión anterior y las pestañas abiertas pasan al link nuevo. */
self.addEventListener('install', function () { self.skipWaiting(); });
self.addEventListener('activate', function (e) {
  e.waitUntil(caches.keys().then(function (K) {
    return Promise.all(K.filter(function (k) { return k.indexOf('pre-cascara-') === 0 || k === 'pre-externos' || k === 'pre-contenido'; }).map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }).then(function () { return self.clients.matchAll({ type: 'window' }); }).then(function (L) {
    return self.registration.unregister().then(function () { return Promise.all(L.filter(function (c) { return c.url.indexOf('/devocional/') < 0; }).map(function (c) { return c.navigate('/pre-juveniles-prueba/').catch(function () {}); })); });
  }));
});
