# Launcher Android ShrekTime

Basé sur [Angel Aura Amethyst](https://github.com/AngelAuraMC/Amethyst-Android) (suite de PojavLauncher), licence LGPLv3.
`shrektime.patch` contient toutes nos modifications, `build.sh` récupère Amethyst au bon commit, les applique et construit l'APK.

- Même `manifest.json` que le launcher PC. Jamais installés sur téléphone : Iris et shaders, Controlify, e4mc,
  Crash Assistant, Ixeris, Cubes Without Borders, Dynamic FPS, ImmediatelyFast (liste dans `PackSync.java`).
- Modes : Fluide (Sodium + profil `lite`), Beau (tous les mods visuels sans shaders), Secours (sans Sodium).
- Clés facultatives du manifest : `mcVersion`, et un profil avec `"activateWhen": {"android": true}`.
- Samsung DeX : plein écran, boutons tactiles cachés avec un clavier, le jeu survit au branchement de l'écran.
