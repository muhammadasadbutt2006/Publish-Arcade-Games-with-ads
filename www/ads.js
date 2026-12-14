/* Pocket Arcade ads: banner, interstitial and consent (UMP) through the AdMob plugin.
 * App Open ads live in native code (PocketArcadeApp.java); this file tells it when to start.
 * In a normal browser every function here does nothing, so the games still run.
 *
 * Ad IDs: debug builds (the CI "debug" APK, Android Studio Run) get Google's test ads,
 * release builds get your real ads. Never tap your own live ads. */
(function () {
  'use strict';

  var IDS = {
    live: {
      banner: 'ca-app-pub-5402259589427112/6846318091',
      interstitial: 'ca-app-pub-5402259589427112/4016653975'
    },
    test: {
      banner: 'ca-app-pub-3940256099942544/6300978111',
      interstitial: 'ca-app-pub-3940256099942544/1033173712'
    }
  };

  /* Interstitial pacing: a finished game counts once. The ad is offered only when the player
   * taps "Play again" / "New round" (never while they are still tapping to play), and only
   * after enough finished games and enough time since the last full-screen ad. */
  var EVERY = { snake: 3, 'block-puzzle': 3, 'tic-tac-toe': 5 };
  var MIN_GAP_MS = 90 * 1000;

  var noop = { gameOver: function () {}, beforeRestart: function (k, go) { go(); } };
  var cap = window.Capacitor;
  if (!cap || !cap.isNativePlatform || !cap.isNativePlatform()) { window.PocketAds = noop; return; }

  var AdMob = cap.registerPlugin('AdMob');
  var Env = cap.registerPlugin('PAEnv');

  var testing = true;          // stays true if the build type cannot be read: safer than live ads
  var adsOk = false;
  var counts = {};
  var lastFullscreenAt = Date.now();
  var interstitialReady = false, preparing = false;
  var pendingGo = null, failSafe = 0;

  function setPad(h) {
    var px = h > 0 ? h + 12 : 0;   // banner height + a clear gap so taps near the edge are not ad taps
    try { document.documentElement.style.setProperty('--ad-h', px + 'px'); } catch (e) {}
  }

  function finish() {
    clearTimeout(failSafe);
    var go = pendingGo; pendingGo = null;
    lastFullscreenAt = Date.now();
    if (go) go();
  }

  function prepareInterstitial() {
    if (!adsOk || preparing || interstitialReady) return;
    preparing = true;
    AdMob.prepareInterstitial({ adId: testing ? IDS.test.interstitial : IDS.live.interstitial, isTesting: testing })
      .then(function () { interstitialReady = true; preparing = false; })
      .catch(function () { preparing = false; setTimeout(prepareInterstitial, 60 * 1000); });
  }

  function due(kind) {
    return adsOk && interstitialReady &&
      (counts[kind] || 0) >= (EVERY[kind] || 3) &&
      Date.now() - lastFullscreenAt >= MIN_GAP_MS;
  }

  window.PocketAds = {
    /** Call when a game or round has ended. */
    gameOver: function (kind) { counts[kind] = (counts[kind] || 0) + 1; },
    /** Wrap the "play again" action: shows an interstitial first when one is due, then calls go(). */
    beforeRestart: function (kind, go) {
      if (!due(kind) || pendingGo) { go(); return; }
      counts[kind] = 0;
      interstitialReady = false;
      pendingGo = go;
      failSafe = setTimeout(finish, 5000);   // if the ad never appears, do not block the player
      AdMob.showInterstitial().then(function () {
        clearTimeout(failSafe);              // it is on screen: wait for the dismiss event
      }).catch(function () { finish(); prepareInterstitial(); });
    }
  };

  AdMob.addListener('interstitialAdDismissed', function () { finish(); prepareInterstitial(); });
  AdMob.addListener('interstitialAdFailedToShow', function () { finish(); prepareInterstitial(); });
  AdMob.addListener('bannerAdSizeChanged', function (s) { setPad(s && s.height ? s.height : 0); });
  AdMob.addListener('bannerAdFailedToLoad', function () { setPad(0); });

  function consentThenInit() {
    return AdMob.requestConsentInfo()
      .then(function (info) {
        if (info && info.isConsentFormAvailable && info.status === 'REQUIRED') return AdMob.showConsentForm();
        return info;
      })
      .then(function (info) {
        // NOT_REQUIRED (outside the EEA/UK) or OBTAINED: ads may be requested.
        return !!info && (info.status === 'NOT_REQUIRED' || info.status === 'OBTAINED');
      })
      .catch(function () { return false; });
  }

  Env.info().then(function (i) { testing = !(i && i.debug === false); }, function () {})
    .then(consentThenInit)
    .then(function (ok) {
      if (!ok) return;
      return AdMob.initialize().then(function () {
        adsOk = true;
        Env.appOpenReady();
        AdMob.showBanner({
          adId: testing ? IDS.test.banner : IDS.live.banner,
          adSize: 'ADAPTIVE_BANNER',
          position: 'BOTTOM_CENTER',
          margin: 0,
          isTesting: testing
        }).catch(function () { setPad(0); });
        prepareInterstitial();
      });
    })
    .catch(function () {});
})();
