/* La app se mudó: este link lleva al nuevo. También limpia lo que la versión anterior dejó guardado en el navegador. */
(function () {
  function ir() { location.replace('/pre-juveniles-prueba/'); }
  var limpia = Promise.all([
    'serviceWorker' in navigator ? navigator.serviceWorker.getRegistrations().then(function (L) {
      return Promise.all(L.filter(function (r) { return /\/pre-juveniles-apk\//.test(r.scope); }).map(function (r) { return r.unregister(); }));
    }) : 0,
    window.caches ? Promise.all(['pre-contenido', 'pre-externos', 'pre-cascara-v2'].map(function (k) { return caches.delete(k); })) : 0
  ]).catch(function () {});
  Promise.race([limpia, new Promise(function (r) { setTimeout(r, 1200); })]).then(ir, ir);
})();
