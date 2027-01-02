#!/usr/bin/env python3
"""Icône adaptative Android à partir de celle du launcher PC : make_icon.py <icon.png> <dossier res>

Android découpe lui-même la forme de l'icône (celle de Samsung, un rond, etc.) : le fond doit donc remplir tout le carré
de 108 dp, sans coins arrondis, et Shrek doit être à part, dans le premier plan.
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage

SIZE = 432          # 108 dp en xxxhdpi
ICON = 272          # taille de l'icône PC dans ce carré ; 288 = la partie visible
DENSITIES = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}


def main(source: Path, res: Path):
    im = np.asarray(Image.open(source).convert("RGBA")).astype(float)
    n = im.shape[0]
    rgb, alpha = im[..., :3], im[..., 3]
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]

    # Shrek : tout ce qui n'est ni rouge ni rose (rouge mélangé à du blanc : vert = bleu, rouge bien au-dessus)
    red = (r - np.maximum(g, b) > 45) & (abs(g - b) < 14)
    labels, _ = ndimage.label(~red & (alpha > 250))
    sizes = np.bincount(labels.ravel())
    sizes[0] = 0
    mask = ndimage.binary_fill_holes(labels == sizes.argmax())
    mask = ndimage.binary_opening(mask, iterations=1)

    # fond : dégradé vertical + rayons, prolongés vers l'extérieur d'après l'anneau visible autour de Shrek
    yy, xx = np.mgrid[:n, :n]
    c = (n - 1) / 2
    clean = ~ndimage.binary_dilation(mask, iterations=3) & (alpha > 250)
    white = np.minimum(g, b) / np.maximum(r, 1)
    rows = []
    for y in range(n):
        line = clean[y]
        k = np.argsort(white[y][line])[: max(8, line.sum() // 4)]
        rows.append(np.median(rgb[y][line][k], axis=0) if line.any() else [np.nan] * 3)
    rows = np.array(rows)
    ok = ~np.isnan(rows[:, 0])
    rows = np.stack([np.interp(np.arange(n), np.flatnonzero(ok), rows[ok, i]) for i in range(3)], 1)
    rows = ndimage.gaussian_filter1d(rows, 6, axis=0, mode="nearest")
    full = np.repeat(rows[:, None], n, 1)
    ray = np.clip(((rgb - full) / np.maximum(255 - full, 1))[..., 1:].mean(-1), 0, 1)

    out = np.zeros((SIZE, SIZE, 3))
    scale = n / ICON
    Y, X = np.mgrid[:SIZE, :SIZE]
    sy, sx = (Y - (SIZE - 1) / 2) * scale, (X - (SIZE - 1) / 2) * scale
    radius, angle = np.hypot(sx, sy), np.arctan2(sy, sx)
    edge = n * .47

    # les rayons sont des droites tangentes à un petit cercle : on cherche son rayon en comparant deux anneaux
    def ring(theta, rho):
        return ndimage.map_coordinates(ray, [c + np.sin(theta) * rho, c + np.cos(theta) * rho], order=1, mode="nearest")

    def turn(rho, p):
        return np.sign(p) * np.arccos(np.clip(abs(p) / np.maximum(rho, 1e-6), 0, 1))

    t = np.linspace(-np.pi, np.pi, 1440, endpoint=False)
    inner = n * .42
    swirl = max(np.linspace(-n * .3, n * .3, 241),
                key=lambda p: np.corrcoef(ring(t, inner), ring(t - turn(inner, p) + turn(edge, p), edge))[0, 1])
    print("tangente :", round(swirl / n, 3))
    far = ring(angle - turn(radius, swirl) + turn(edge, swirl), edge)
    yrow = np.clip(c + sy, 0, n - 1)
    for i in range(3):
        base = np.interp(yrow, np.arange(n), rows[:, i])
        synth = base + (255 - base) * far
        near = ndimage.map_coordinates(rgb[..., i], [c + sy, c + sx], order=1, mode="nearest")
        ok = ndimage.map_coordinates(clean.astype(float), [c + sy, c + sx], order=1, cval=0)
        w = ok * np.clip((edge - radius) / 6, 0, 1)
        out[..., i] = synth * (1 - w) + near * w
    back = Image.fromarray(out.clip(0, 255).astype("uint8"))

    shrek = np.dstack([rgb, mask * 255.]).astype("uint8")
    # couleurs étendues sous le bord, pour ne pas garder de liseré rouge
    idx = ndimage.distance_transform_edt(~ndimage.binary_erosion(mask), return_distances=False, return_indices=True)
    shrek[..., :3] = rgb[idx[0], idx[1]]
    a = Image.fromarray(shrek[..., 3]).filter(ImageFilter.GaussianBlur(.6))
    cut = Image.fromarray(shrek[..., :3]).convert("RGBA")
    cut.putalpha(a)
    front = Image.new("RGBA", (SIZE, SIZE))
    front.paste(cut.resize((ICON, ICON), Image.LANCZOS), ((SIZE - ICON) // 2,) * 2)

    for name, size in DENSITIES.items():
        d = res / f"mipmap-{name}"
        back.resize((size, size), Image.LANCZOS).save(d / "ic_launcher_background.webp", quality=95)
        front.resize((size, size), Image.LANCZOS).save(d / "ic_launcher_foreground.webp", lossless=True)


main(Path(sys.argv[1]), Path(sys.argv[2]))
