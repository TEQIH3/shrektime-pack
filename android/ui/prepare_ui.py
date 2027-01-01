#!/usr/bin/env python3
"""Prépare les écrans du launcher PC pour l'appli Android.
Usage : prepare_ui.py <source> <destination>
source : installeur Windows (.exe, il faut 7z) ou dossier de l'appli déjà extrait (celui qui contient main.js)."""
import json, pathlib, shutil, struct, subprocess, sys, tempfile

HERE = pathlib.Path(__file__).resolve().parent
MODULES = ["config", "pluginapi", "shopdata", "news", "perf", "screenshots"]
# (fichier, texte du PC, texte du téléphone) ; une phrase introuvable arrête la préparation : l'écran du PC a changé
TEXTS = [
    ("index.html", "Une image de ton PC", "Une image de ton téléphone"),
    ("index.html", " Tu peux aussi le déposer ici.", ""),
    ("index.html", "Ajouter le serveur sur ce PC", "Ajouter le serveur sur ce téléphone"),
    ("index.html", " si ton PC ne l'a pas", ""),
    ("index.html", "Clique sur une valeur", "Touche une valeur"),
    ("today-ui.js", "n'est pas installé sur ce PC. Sur téléphone ou console, utilise", "n'est pas installé sur ce téléphone. Sur console, utilise"),
    ("profile-ui.js", 'el("h3", "Sur ce PC"', 'el("h3", "Sur ce téléphone"'),
    ("skin-ui.js", "ne marche pas sur ce PC", "ne marche pas sur ce téléphone"),
    ("screenshots-ui.js", '"Copier l\'image"', '"Partager l\'image"'),
    ("screenshots-ui.js", "Image copiée : colle-la sur Discord avec Ctrl + V.", "Choisis Discord ou une autre appli."),
    ("screenshots-ui.js", "Clique sur une image", "Touche une image"),
    ("screenshots-ui.js", "Appuie sur F2 en jeu pour en faire une.", "Appuie sur F2 en jeu pour en faire une (au clavier, ou avec un bouton tactile F2)."),
    ("more-ui.js", '"pc-advice-ui.js", ', ""),
    ("index.html", '<script src="pack-profile-ui.js"></script>\n', ""),
    ("index.html", '<link rel="stylesheet" href="menu-ui.css">', '<link rel="stylesheet" href="menu-ui.css">\n<link rel="stylesheet" href="android.css">\n<script src="pc-modules.js"></script>\n<script src="android-bridge.js"></script>'),
    ("index.html", "</body>", '<script src="android-ui.js"></script>\n</body>'),
]


def extract(exe, tmp):
    subprocess.run(["7z", "x", "-y", f"-o{tmp}/a", str(exe), "$PLUGINSDIR/app-64.7z"], check=True, stdout=subprocess.DEVNULL)
    subprocess.run(["7z", "x", "-y", f"-o{tmp}/b", f"{tmp}/a/$PLUGINSDIR/app-64.7z", "resources/app.asar"], check=True, stdout=subprocess.DEVNULL)
    data = (tmp / "b/resources/app.asar").read_bytes()
    size, length = struct.unpack("<I", data[4:8])[0], struct.unpack("<I", data[12:16])[0]
    header, base, out = json.loads(data[16:16 + length]), 8 + size, tmp / "src"

    def walk(node, where):
        for name, child in node["files"].items():
            if name in ("node_modules", "..") or "/" in name: continue
            if "files" in child: walk(child, where / name)
            elif "offset" in child:
                where.mkdir(parents=True, exist_ok=True)
                start = base + int(child["offset"])
                (where / name).write_bytes(data[start:start + child["size"]])
    walk(header, out)
    return out


def main(source, dest):
    with tempfile.TemporaryDirectory() as t:
        src = source if source.is_dir() else extract(source, pathlib.Path(t))
        if dest.exists(): shutil.rmtree(dest)
        shutil.copytree(src / "src", dest)
        (dest / "pc-advice-ui.js").unlink()
        (dest / "pack-profile-ui.js").unlink()
        for name, old, new in TEXTS:
            text = (dest / name).read_text("utf-8")
            if old not in text: sys.exit(f"Introuvable dans {name} : {old}")
            (dest / name).write_text(text.replace(old, new), "utf-8")
        js = ['"use strict";', "window.PC_MODULES = {"]
        for m in MODULES:
            js.append(f"{json.dumps(m)}: function (require, module, exports, fetch, AbortSignal, __dirname) {{\n{(src / (m + '.js')).read_text('utf-8')}\n}},")
        js.append("};")
        icons = {k: sorted(p.stem for p in (dest / "assets" / k).glob("*.png")) for k in ("shop", "items")}
        js.append("window.PC_ICONS = " + json.dumps(icons, separators=(",", ":")) + ";")
        (dest / "pc-modules.js").write_text("\n".join(js), "utf-8")
        for f in ("android-bridge.js", "android-ui.js", "android.css"): shutil.copy(HERE / f, dest / f)


if __name__ == "__main__":
    if len(sys.argv) != 3: sys.exit(__doc__)
    main(pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2]))
