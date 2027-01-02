#!/usr/bin/env python3
"""Télécharge ce qu'il faut pour compiler le mod ShrekTime Mobile, et les deux mods Bedrock livrés dans l'appli.
usage : fetch_deps.py <dossier>  ->  client.jar, libs/, mods/, bedrock/"""
import hashlib, json, pathlib, shutil, sys, urllib.request

MC, LOADER = "26.2", "0.20.1"
PACK_MODS = ["fabric-api-", "modmenu-", "fabric-language-kotlin-", "qcommand-"]
# noms utilisés par PackSync.BEDROCK_MODS
BEDROCK = {"touchcontroller-0.3.2.jar": "c69d5f952e24befad53a8c98a88ceedfd110c9c7",
           "bedrockify-1.11.8.jar": "33a4be67697ffea2563f8cee4b58f6ae1ee27dd2"}


def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "shrektime-mobile-build"}), timeout=60) as r:
        return r.read()


def save(url, dest, sha1=None):
    if dest.is_file() and (sha1 is None or hashlib.sha1(dest.read_bytes()).hexdigest() == sha1):
        return
    data = get(url)
    if sha1 and hashlib.sha1(data).hexdigest() != sha1:
        sys.exit(f"Empreinte inattendue : {url}")
    dest.write_bytes(data)


def main():
    out = pathlib.Path(sys.argv[1])
    for d in ("libs", "mods", "bedrock"):
        (out / d).mkdir(parents=True, exist_ok=True)
    versions = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["versions"]
    version = json.loads(get(next(v["url"] for v in versions if v["id"] == MC)))
    client = version["downloads"]["client"]
    save(client["url"], out / "client.jar", client["sha1"])
    for lib in version["libraries"]:
        a = lib["downloads"].get("artifact")
        if a and "natives" not in a["path"]:
            save(a["url"], out / "libs" / pathlib.PurePosixPath(a["path"]).name, a["sha1"])
    for lib in json.loads(get(f"https://meta.fabricmc.net/v2/versions/loader/{MC}/{LOADER}/profile/json"))["libraries"]:
        group, name, ver = lib["name"].split(":")[:3]
        save(f"{lib['url']}{group.replace('.', '/')}/{name}/{ver}/{name}-{ver}.jar", out / "libs" / f"{name}-{ver}.jar")

    pack = pathlib.Path(__file__).resolve().parents[2] / "files" / "mods"
    for prefix in PACK_MODS:
        for jar in pack.glob(prefix + "*.jar"):
            shutil.copy(jar, out / "mods")
    for name, sha1 in BEDROCK.items():
        files = json.loads(get(f"https://api.modrinth.com/v2/version_file/{sha1}?algorithm=sha1"))["files"]
        save(next(f["url"] for f in files if f["hashes"]["sha1"] == sha1), out / "bedrock" / name, sha1)
    shutil.copy(out / "bedrock" / "touchcontroller-0.3.2.jar", out / "mods" / "TouchController-0.3.2.jar")


main()
