# Bitmapji sample icon

A golden smiling emoji dissolves into chunky pixels on ink navy, connecting the
sample's emoji input with its bitmap output. The mint accent is a detached pixel,
not a notification badge. This artwork is specific to the sample launcher; the
library API, package name, version and release signing are unchanged.

![Launcher variants and native-size previews](preview.png)

## Source and regeneration

- `generated-source.png` preserves the original generated artwork bytes.
- `generation.json` records the exact prompt, model, requested settings, reported
  settings, actual dimensions and original SHA-256. The service returned a
  1254px image at reported low quality despite the medium-quality request.
- `icon-master.png` is the normalized, opaque 1024px square master.
- `generate.py` derives every raster asset from the original artwork; it does not
  redraw the face or substitute stock/vector art.

From the repository root, using Python 3.10+:

```sh
python3 -m venv app/build/icon-venv
app/build/icon-venv/bin/pip install -r app/icon/requirements.txt
app/build/icon-venv/bin/python app/icon/generate.py
app/build/icon-venv/bin/python app/icon/generate.py --check
```

The pinned Pillow version makes encoded PNG output reproducible. `--check`
regenerates in memory, validates the resources and compares every generated PNG
byte-for-byte without modifying files. Normal generation also writes a dimension,
mode, safe-zone and SHA-256 inventory to `app/build/icon-check/asset-validation.json`.
Source changes intentionally require updating the source digest in the generator
and provenance record together.

## Android resources

- Full-bleed legacy squares: 48, 72, 96, 144 and 192px.
- Legacy round variants: the same artwork with an antialiased circular alpha mask.
- Adaptive foregrounds: 108, 162, 216, 324 and 432px for 108dp layers. The complete
  face and detached pixels fit inside a conservative 64dp-diameter safe circle.
- The uniform background is `#142232`. The original foreground interior is kept
  opaque; only its exterior edge is unmatted from the generated background.
- API 26 adaptive definitions contain background and foreground layers. API 33
  definitions add a dedicated monochrome layer with transparent eyes and smile.
- The existing `drawable-v24/ic_launcher_foreground.xml` is a bitmap wrapper with
  `gravity="fill"`. It must not be left as the Android Studio robot, and no extra
  inset should be applied to the already padded raster layers.
- Both manifest launcher names (`ic_launcher` and `ic_launcher_round`) are
  maintained. The preview crops the central 72dp of the 108dp adaptive layer
  before applying launcher masks; its legacy samples use actual pixel sizes.
- `app/lint.xml` narrowly exempts the intentional opaque legacy square PNGs from
  the older silhouette guidance, and the API 26 XMLs from the monochrome warning
  because their API 33 overrides supply that layer. No other icon or lint checks
  are disabled.

The exporter checks all densities, alpha coverage/radius, opaque exports, facial
negative space and XML references. A native Android build and launcher inspection
remain separate checks; image validation alone does not prove device rendering.
