# Launcher Android ShrekTime

Basé sur [Angel Aura Amethyst](https://github.com/AngelAuraMC/Amethyst-Android) (suite de PojavLauncher), licence LGPLv3.
`shrektime.patch` contient toutes nos modifications, `build.sh` récupère Amethyst au bon commit, les applique et construit l'APK.

- Les écrans sont ceux du launcher PC : `ui/prepare_ui.py` les extrait de son installeur, `ui/android-bridge.js` remplace
  Electron, `ui/android-ui.js` et `ui/android.css` adaptent au téléphone. Une nouvelle version PC : changer `PC_VERSION` dans
  `build.sh` ; si une phrase adaptée a changé, la préparation s'arrête et la nomme.
- Connexion Microsoft, ou simple pseudo comme sur PC.
- Même `manifest.json` que le launcher PC. Jamais installés sur téléphone : Iris et shaders, Controlify, e4mc,
  Crash Assistant, Ixeris, Cubes Without Borders, Dynamic FPS, ImmediatelyFast (liste dans `PackSync.java`).
- Versions du modpack : Légère (par défaut, Sodium + profil `lite`), Complète (tous les mods visuels sans shaders), Secours (sans Sodium).
- Clés facultatives du manifest : `mcVersion`, et un profil avec `"activateWhen": {"android": true}`.
- Commandes façon Bedrock (par défaut, sauf en mode Secours ; « Boutons classiques » dans les réglages pour revenir à ceux
  d'Amethyst). Trois mods livrés dans l'appli, pas dans le pack : rien ne change sur PC.
  - `mod/` : ShrekTime Mobile, notre mod (LGPLv3). Menus, tchat et inventaires à gros boutons, raccourcis de commandes
    partagés avec QCommand, interface réduite avec une manette. `BedrockControls.java`, côté appli, lui dit si le joueur
    utilise ses doigts, une manette ou un clavier et une souris.
    Dans les menus, la croix de la manette fait sauter le curseur de bouton en bouton (`GamepadNavigation`).
  - [TouchController](https://github.com/TouchController/TouchController) 0.3.2 (LGPLv3), non modifié.
  - [BedrockIfy](https://github.com/juancarloscp52/BedrockIfy) 1.11.8 (GPLv3), non modifié.
  - Essai sur PC : `-Dshrektime.mode.file=<fichier>`, le fichier contient `TOUCH`, `GAMEPAD` ou `DESKTOP`.
- Notifications (`ShrekNotifier.java`) : événements, votes, récompense du jour, même launcher fermé ; rien entre 23 h et 9 h par défaut.
- Mise à jour automatique (`ShrekUpdater.java`) : `release.sh` prépare `android.json`, à publier avec l'APK dans la version GitHub `android`.
- Samsung DeX : plein écran, boutons tactiles cachés avec un clavier, le jeu survit au branchement de l'écran.
