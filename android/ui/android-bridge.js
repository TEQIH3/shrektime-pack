// Remplace le process principal d'Electron : fournit window.api aux écrans du launcher PC, sans les modifier.
// Les modules du launcher PC (liaison du compte, boutique, annonces, mode performance, captures) sont repris tels quels (pc-modules.js).
(() => {
  "use strict";
  const N = window.ShrekNative;
  // WebView pas à jour : fonctions arrivées en 2020 et 2021
  if (!Object.hasOwn) Object.hasOwn = (o, k) => Object.prototype.hasOwnProperty.call(o, k);
  if (!Element.prototype.replaceChildren) Element.prototype.replaceChildren = function (...n) { this.textContent = ""; this.append(...n); };
  const parse = (s, d = null) => { try { return s == null ? d : JSON.parse(s); } catch { return d; } };

  // ---------- Appels vers l'appli ----------
  let seq = 0;
  const waiting = new Map(), listeners = {};
  const native = (name, ...args) => new Promise((ok, ko) => { waiting.set(++seq, [ok, ko]); N.call(seq, name, JSON.stringify(args)); });
  const emit = (channel, data) => (listeners[channel] || []).forEach((cb) => { try { cb(data); } catch (e) { console.error(e); } });
  window.__shrek = {
    done(id, ok, data) { const w = waiting.get(id); if (!w) return; waiting.delete(id); ok ? w[0](data) : w[1](new Error(String(data || "Erreur inconnue."))); },
    emit
  };

  // ---------- Ce que les modules du PC attendent de Node ----------
  const fail = (p) => { throw Object.assign(new Error("ENOENT: " + p), { code: "ENOENT" }); };
  const fs = {
    readFileSync(p) { const s = N.fsRead(p); return s == null ? fail(p) : s; },
    writeFileSync(p, text) { if (!N.fsWrite(p, String(text))) throw new Error("Écriture impossible."); },
    mkdirSync() {}, existsSync: (p) => N.fsStat(p) != null,
    readdirSync(p) { return parse(N.fsList(p)) || fail(p); },
    statSync(p) { const s = parse(N.fsStat(p)); return s ? { size: s.size, mtimeMs: s.mtime, isFile: () => s.file } : fail(p); },
    unlinkSync(p) { if (!N.fsDelete(p)) fail(p); }
  };
  const path = {
    join: (...a) => a.join("/").replace(/\/+/g, "/"),
    dirname: (p) => p.replace(/\/[^/]*$/, "") || "/",
    basename: (p) => p.replace(/^.*[/\\]/, "")
  };
  const AbortSignal = { timeout: (ms) => ({ ms }) };
  async function fetch(url, o = {}) { // requête faite par l'appli : pas de blocage entre sites
    const r = await native("http", { url, method: o.method || "GET", headers: o.headers || {}, body: o.body == null ? null : String(o.body), timeout: (o.signal && o.signal.ms) || 10000 });
    const bytes = () => Uint8Array.from(atob(r.body), (c) => c.charCodeAt(0));
    const text = () => new TextDecoder().decode(bytes());
    return { status: r.status, ok: r.status >= 200 && r.status < 300, type: r.type || "", base64: r.body, bytes, text: async () => text(), json: async () => JSON.parse(text()) };
  }
  const cache = {};
  function require(id) {
    id = id.replace(/^\.\//, "");
    if (id === "fs") return fs;
    if (id === "path") return path;
    if (id === "./zipread" || id === "zipread") return { openZip() { throw new Error("indisponible"); } };
    if (!cache[id]) { const m = (cache[id] = { exports: {} }); window.PC_MODULES[id](require, m, m.exports, fetch, AbortSignal, "/ui"); }
    return cache[id].exports;
  }
  const config = require("config");

  // ---------- Réglages ----------
  // Mémoire, connexion directe, Xaero et version du modpack sont gardés par l'appli ; le reste dans settings.json
  const FILE = "/data/settings.json", NATIVE = ["ram", "autoConnect", "xaero", "packProfile", "controls"];
  const loadSettings = () => ({ performance: false, perfBackup: null, pseudo: "", hideOnLaunch: true, notifications: true, night: false, background: true, discordPresence: false, ...parse(N.fsRead(FILE), {}), ...parse(N.prefs(), {}) });
  function saveSettings(patch) {
    const s = { ...loadSettings(), ...patch }, keep = {};
    s.performance = !!s.performance; s.notifications = s.notifications !== false; s.night = s.night === true; s.pseudo = String(s.pseudo || "").slice(0, 16);
    for (const k of ["performance", "perfBackup", "pseudo", "notifications", "night"]) keep[k] = s[k];
    fs.writeFileSync(FILE, JSON.stringify(keep));
    const p = {}; for (const k of NATIVE) if (patch && k in patch) p[k] = patch[k];
    if (Object.keys(p).length) N.setPrefs(JSON.stringify(p));
    if (patch && ("notifications" in patch || "night" in patch)) native("notifySync");
    return loadSettings();
  }

  // ---------- Serveur ----------
  const pluginApi = require("pluginapi").makePluginApi({ baseUrl: config.API_URL, file: "/data/link.json", safeStorage: null });
  const SHOP_URL = config.NEWS_URL.replace(/[^/]*$/, "shop.json");
  const assets = require("shopdata").makeAssets({ root: "/mc", mcVersion: config.MC_VERSION, cacheDir: "/data/icons" });
  const LINKS = { discord: "https://discord.gg/xKFRseXsCK", site: "https://shrektime.fr/", patchnotes: "https://shrektime.fr/patchnotes.php" };
  const LINK_HOSTS = new Set(["github.com", "discord.gg", "discord.com", "shrektime.fr", "www.shrektime.fr", "top-serveurs.net", "game-rank.com", "www.curseforge.com", "modrinth.com"]);
  let lastActivity = null, lastMe = null, running = false, lastError = null;
  const activity = () => { if (!lastActivity || Date.now() - lastActivity.at > 30000) lastActivity = { at: Date.now(), data: pluginApi.activity() }; return lastActivity.data; };
  const readMe = async () => { const me = await pluginApi.me(); lastMe = { at: Date.now(), me }; return me; };

  async function serverStatus() {
    try {
      const r = await fetch(`https://api.mcsrvstat.us/3/${config.SERVER_HOST}`, { signal: AbortSignal.timeout(6000) });
      const d = await r.json(), p = d.players || {};
      return { online: !!d.online, players: p.online || 0, max: p.max || 0, list: (p.list || []).map((x) => x && x.name).filter((n) => typeof n === "string").slice(0, 40) };
    } catch { return { online: null }; }
  }

  const NAME = /^[A-Za-z0-9_.]{1,16}$/, headCache = new Map(), skinCache = new Map();
  async function head(name, size) {
    const key = `${name}@${size}`;
    if (headCache.has(key)) return headCache.get(key);
    for (const url of [`https://minotar.net/helm/${encodeURIComponent(name)}/${size}.png`, `https://mc-heads.net/avatar/${encodeURIComponent(name)}/${size}`]) {
      try {
        const r = await fetch(url, { signal: AbortSignal.timeout(5000) });
        if (!r.ok || !/^image\/[a-z]+/.test(r.type)) continue;
        const uri = `data:${r.type.split(";")[0]};base64,${r.base64}`;
        headCache.set(key, uri); return uri;
      } catch { /* source suivante */ }
    }
    return null;
  }
  async function playerHeads(names, size) {
    const px = size === 128 ? 128 : 32, out = {};
    await Promise.all((Array.isArray(names) ? names : []).filter((n) => typeof n === "string" && NAME.test(n)).slice(0, 40).map(async (n) => { out[n] = await head(n, px); }));
    return out;
  }
  async function serverSkin(name) { // skin choisi sur le serveur, connu seulement pour le compte lié
    try {
      if (!pluginApi.status().linked) return "";
      const me = lastMe && Date.now() - lastMe.at < 60000 ? lastMe.me : await readMe();
      return me.linked && me.name.toLowerCase() === name.toLowerCase() ? me.skin : "";
    } catch { return ""; }
  }
  async function skin(name, official) {
    if (typeof name !== "string" || !NAME.test(name)) return null;
    const hash = official ? "" : await serverSkin(name), key = hash || name;
    if (skinCache.has(key)) return skinCache.get(key);
    for (const url of [...(hash ? [`https://textures.minecraft.net/texture/${hash}`] : []), `https://minotar.net/skin/${encodeURIComponent(name)}`, `https://mc-heads.net/skin/${encodeURIComponent(name)}`]) {
      try {
        const r = await fetch(url, { signal: AbortSignal.timeout(6000) });
        if (!r.ok) continue;
        const b = r.bytes(), v = new DataView(b.buffer);
        if (b.length < 34 || b.length > 200000 || v.getUint32(0) !== 0x89504e47 || v.getUint32(16) !== 64 || ![32, 64].includes(v.getUint32(20))) continue;
        const uri = "data:image/png;base64," + r.base64;
        if (!hash || url.endsWith(hash)) skinCache.set(key, uri);
        return uri;
      } catch { /* source suivante */ }
    }
    return null;
  }

  // Images fournies avec l'appli, sinon null (l'écran se rabat sur autre chose)
  function shopIcons(list) {
    const out = {}, has = window.PC_ICONS;
    for (const m of (Array.isArray(list) ? list : []).slice(0, 200)) {
      if (!/^_?[a-z0-9_]{1,64}(@\d{1,9})?$/.test(m)) continue;
      out[m] = has.shop.includes(m) ? `assets/shop/${m}.png` : has.items.includes(m) ? `assets/items/${m}.png` : null;
    }
    return out;
  }

  // ---------- Jouer, réparer ----------
  function applyPerf() {
    const s = loadSettings();
    const next = require("perf").applyPerformance({ root: "/game", enabled: s.performance, backup: s.perfBackup, renderDistance: config.PERF_RENDER_DISTANCE || 6 });
    if (JSON.stringify(next) !== JSON.stringify(s.perfBackup)) saveSettings({ perfBackup: next });
  }
  async function exclusive(job) {
    if (running) throw new Error("Une opération est déjà en cours.");
    running = true;
    try { return await job(); } catch (e) { lastError = e.message; throw e; } finally { running = false; }
  }
  const play = () => exclusive(async () => {
    if (!parse(N.account())) throw new Error("Connecte-toi d'abord.");
    await native("prepare");
    applyPerf();
    emit("status", "Lancement de Minecraft…");
    await native("launch");
  });

  // ---------- Fonctions « x: » ----------
  const GAMES = ["catch", "run", "onion", "tower", "memo"], PSEUDO = /^[A-Za-z0-9_]{2,16}$/, SHOTS = "/game/screenshots";
  const COPY = { host: config.SERVER_HOST, port: String(config.BEDROCK_PORT), friend: "ShrekTime3329" };
  const X = {
    profile: () => pluginApi.profile(),
    score: (game, score) => (!GAMES.includes(game) || !Number.isInteger(score) || score < 0 || score > 2147483647 ? { ok: false, code: "score_invalide" } : pluginApi.submitScore(game, score)),
    leaderboard: (game) => { if (!GAMES.includes(game)) throw new Error("Jeu inconnu."); return pluginApi.leaderboard(game); },
    activity,
    bedrock: () => native("openLink", `minecraft://?addExternalServer=ShrekTime%7C${config.SERVER_HOST}:${config.BEDROCK_PORT}`),
    copy: (what) => (Object.hasOwn(COPY, what) ? native("copyText", COPY[what]) : null),
    "skin-of": (name) => (typeof name === "string" && PSEUDO.test(name) ? skin(name, true) : null),
    skin(c) {
      if (c && c.reset === true) return pluginApi.changeSkin({ reset: true });
      if (c && typeof c.name === "string" && PSEUDO.test(c.name)) return pluginApi.changeSkin({ name: c.name });
      if (c && typeof c.png === "string" && c.png.length <= 32000 && /^[A-Za-z0-9+/]+=*$/.test(c.png)) return pluginApi.changeSkin({ png: c.png, slim: c.slim === true });
      return { ok: false, code: "skin_image" };
    },
    shots(action, name) {
      const S = require("screenshots");
      if (action === "list") return S.listScreenshots(SHOTS, 60);
      if (action === "folder") return native("openFolder", SHOTS);
      const file = S.resolveShot(SHOTS, name);
      if (!file) throw new Error("Capture introuvable.");
      if (action === "thumb") return native("image", file, 240);
      if (action === "view") return native("image", file, 1400);
      if (action === "copy") return native("share", file);
      if (action === "delete") { fs.unlinkSync(file); return true; }
      throw new Error("Action inconnue.");
    }
  };

  window.api = {
    installUpdate: () => native("updateGo"),
    info: async () => ({ launcherVersion: N.version(), mc: config.MC_VERSION, loader: config.LOADER, newsEnabled: true, shopEnabled: true, linkEnabled: pluginApi.enabled, settings: loadSettings() }),
    saveSettings: async (patch) => { const { perfBackup, ...safe } = patch || {}; return saveSettings(safe); },
    serverStatus, playerHeads, playerSkin: (n) => skin(n),
    getNews: () => require("news").loadNews(config.NEWS_URL, "/data/news-cache.json"),
    getShop: () => require("shopdata").loadShop(SHOP_URL, "/data/shop-cache.json", () => pluginApi.shop()),
    shopIcons: async (m) => shopIcons(m),
    shopLang: async (k) => assets.lang(k),
    shopStatus: async () => ({ jar: false, bundled: true, french: assets.status().french }),
    accountStatus: async () => pluginApi.status(),
    linkAccount: async (code) => { lastActivity = null; return pluginApi.link(code); },
    getBalance: readMe,
    discordLinked: async (n) => (typeof n === "string" && NAME.test(n) ? pluginApi.discordLinked(n) : null),
    shopBuy: async (r) => {
      const valid = r && typeof r.txid === "string" && typeof r.section === "string" && typeof r.material === "string"
        && Number.isInteger(r.page) && Number.isInteger(r.index) && Number.isInteger(r.qty) && Number.isFinite(r.price);
      if (!valid) return { ok: false, code: "requete_invalide" };
      return pluginApi.buy({ txid: r.txid, section: r.section, page: r.page, index: r.index, material: r.material, price: r.price, qty: r.qty });
    },
    unlinkAccount: async () => { lastMe = lastActivity = null; return pluginApi.unlink(); },
    repair: () => exclusive(async () => { await native("repair"); emit("progress", 100); emit("status", "Réparation terminée. Le jeu se revérifie au prochain lancement."); return true; }),
    copyReport: () => native("copyReport", { "Mode performance": loadSettings().performance ? "oui" : "non", "Version du modpack": loadSettings().packProfile, "Dernière erreur": lastError || "aucune" }),
    openLink: async (key) => {
      let url = Object.hasOwn(LINKS, key) ? LINKS[key] : null;
      if (!url && typeof key === "string" && key.startsWith("https://")) { try { const u = new URL(key); if (LINK_HOSTS.has(u.hostname)) url = u.href; } catch { /* lien invalide */ } }
      if (url) await native("openLink", url);
    },
    openFolder: () => native("openFolder", "/game"),
    allowNotifications: () => native("notifyAllow"),
    loginMicrosoft: () => { N.open("microsoft"); return new Promise(() => {}); }, // l'écran de Microsoft remplace celui-ci ; la suite arrive par « account »
    loginOffline: async (name) => {
      if (!/^[A-Za-z0-9_]{3,16}$/.test(name || "")) throw new Error("Pseudo invalide : 3 à 16 caractères (lettres, chiffres, _).");
      const acc = await native("loginOffline", name);
      saveSettings({ pseudo: name });
      return acc;
    },
    restore: async () => parse(N.account()),
    logout: () => native("logout"),
    play,
    x: async (name, ...args) => { if (!Object.hasOwn(X, name)) throw new Error("Indisponible sur téléphone."); return X[name](...args); },
    on: (channel, cb) => { (listeners[channel] = listeners[channel] || []).push(cb); }
  };

  // ---------- Taille : l'écran entier sert, comme la fenêtre qui s'agrandit sur PC ----------
  const meta = document.createElement("meta");
  meta.name = "viewport"; document.head.append(meta);
  let size = "";
  function fit(w, h) {
    const typing = document.activeElement && /^(INPUT|TEXTAREA)$/.test(document.activeElement.tagName);
    if (!(w > 0 && h > 0) || (typing && size && size.split("x")[0] === String(w))) return; // le clavier réduit la hauteur : on ne change rien
    size = `${w}x${h}`;
    let width;
    if (w < 700 && h > w) width = Math.max(w, 400);                                  // téléphone debout
    else if (h < 560) width = Math.round(Math.max(900, (w * 460) / h));              // téléphone couché
    else width = Math.round(w / Math.max(.8, Math.min(w / 944, h / 581)));           // tablette, DeX : comme la fenêtre du PC
    meta.content = `width=${width}, user-scalable=no`;
  }
  window.__shrek.fit = fit;
  const s = parse(N.viewSize(), {}); fit(s.w, s.h);

  // ---------- Notifications et mises à jour : gérées par l'appli, même fermée ----------
  window.__shrek.today = () => { if (document.readyState === "complete" && N.takeToday()) emit("open-today"); };
  window.addEventListener("load", () => setTimeout(window.__shrek.today, 300));
  native("notifySync");
  const checkUpdate = () => native("updateCheck").catch(() => {});
  // une fois la page complète : sur un téléphone lent, le bandeau n'existe pas encore avant
  window.addEventListener("load", () => { setTimeout(checkUpdate, 2000); setInterval(checkUpdate, 4 * 3600000); });

  // ---------- Touche retour ----------
  window.__shrek.back = () => {
    const seen = (id) => { const e = document.getElementById(id); return e && !e.classList.contains("hidden"); };
    const dialogs = [...document.querySelectorAll("dialog[open]")];
    if (dialogs.length) { dialogs.pop().close(); return true; }
    if (!["link-box", "game", "shop", "news-panel", "players-panel", "menu-panel"].some(seen)) return false;
    const from = seen("link-box") ? document.getElementById("link-box") : document;
    from.dispatchEvent(new KeyboardEvent("keydown", { key: "Escape", bubbles: true, cancelable: true }));
    return true;
  };
})();
