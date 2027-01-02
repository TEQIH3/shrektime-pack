// Petites différences de l'écran sur téléphone : réglages propres à Android, rien d'autre.
(() => {
  const $ = (id) => document.getElementById(id);
  const N = window.ShrekNative;
  const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text != null) e.textContent = text; return e; };

  // sans effet sur un téléphone (les notifications arrivent toujours, launcher fermé ou non) : le jeu prend tout l'écran, et Discord n'affiche l'activité que depuis un PC
  for (const id of ["hide-on-launch", "background", "discord-presence"]) { const c = $(id); if (c) c.closest("label").hidden = true; }

  // mémoire : on ne propose pas plus que ce que le téléphone peut donner au jeu
  $("ram").max = String(N.maxRam());

  // notifications : rien la nuit, sauf demande
  const nLabel = el("label", "check"), night = el("input");
  night.type = "checkbox"; night.id = "night";
  nLabel.append(night, document.createTextNode(" Même la nuit "), el("span", "muted", "(entre 23 h et 9 h)"));
  $("notify").closest("label").after(nLabel);
  night.addEventListener("change", () => window.api.saveSettings({ night: night.checked }));
  $("notify").addEventListener("change", () => { night.disabled = !$("notify").checked; if ($("notify").checked) window.api.allowNotifications(); });

  // mise à jour : en données mobiles on demande avant de télécharger
  const bar = $("update-banner");
  window.api.on("update", (u) => { // après update-ui.js, qui connaît les autres états
    const [text, btn] = bar.children;
    btn.textContent = u.state === "ask" ? "Télécharger" : "Installer";
    if (u.state === "ask") text.textContent = `Nouvelle version ${u.version} (${u.mb} Mo)`;
    if (u.state === "installing") text.textContent = `Installation de la version ${u.version}…`;
    if (u.state === "error") text.textContent = u.message;
    if (u.state === "ask" || u.state === "error") btn.hidden = false;
  });

  // version du modpack
  const wrap = el("label", "field"), sel = el("select"), note = el("small", "muted", "Le changement s'applique au prochain lancement du jeu.");
  sel.id = "pack-profile";
  for (const [v, t] of [["lite", "Légère : la plus fluide (conseillée)"], ["full", "Complète : avec les mods visuels"], ["secours", "Secours : si le jeu ne démarre pas"]]) { const o = el("option", "", t); o.value = v; sel.append(o); }
  wrap.append(el("span", "", "Version du modpack"), sel, note);
  $("performance").closest("label").after(wrap);
  sel.addEventListener("change", () => window.api.saveSettings({ packProfile: sel.value }));

  // commandes pendant le jeu
  const cWrap = el("label", "field"), cSel = el("select");
  cSel.id = "controls";
  for (const [v, t] of [["bedrock", "Comme sur Bedrock (conseillées)"], ["classic", "Boutons classiques, à placer soi-même"]]) { const o = el("option", "", t); o.value = v; cSel.append(o); }
  cWrap.append(el("span", "", "Commandes tactiles"), cSel, el("small", "muted", "Avec une manette, l'interface se réduit toute seule."));
  wrap.after(cWrap);
  cSel.addEventListener("change", () => window.api.saveSettings({ controls: cSel.value }));

  $("btn-settings").addEventListener("click", async () => { const s = (await window.api.info()).settings; sel.value = s.packProfile; cSel.value = s.controls; night.checked = s.night; night.disabled = !s.notifications; });

  // commandes tactiles, manette et moteur de rendu : écrans de l'appli
  const tools = el("div", "row tools android-tools");
  for (const [screen, label] of [["controls", "Boutons classiques"], ["gamepad", "Manette"], ["advanced", "Réglages avancés"], ["renderer", "Moteur de rendu"], ["log", "Partager le journal"]]) {
    const b = el("button", "", label); b.type = "button"; b.addEventListener("click", () => N.open(screen)); tools.append(b);
  }
  const trouble = [...$("settings").querySelectorAll("h3")].find((h) => h.textContent === "Dépannage");
  trouble.before(el("h3", "sub", "Téléphone"), tools);
  $("settings").append(el("p", "muted note", "Basé sur Angel Aura Amethyst et PojavLauncher (licence LGPLv3). Non affilié à Mojang ni à Microsoft."));

  // connexion Microsoft : elle se termine après la fermeture de l'écran de Microsoft
  if (N.loginPending()) $("login-error").textContent = "Connexion à Microsoft en cours…";
  window.api.on("account", (acc) => { $("login-error").textContent = ""; showPlay(acc); });
  window.api.on("login-error", (t) => { $("login-error").textContent = t; });
})();
