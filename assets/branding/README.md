# Antiagy branding

The official Antiagy identity. Everything here is derived from the supplied original logo by cropping, resizing and
masking only — the artwork itself is never redrawn, recoloured or distorted.

| File | What it is | Where it is used |
|---|---|---|
| `antiagy-logo-original.png` | The supplied source image, untouched (2048×2048) | source of truth |
| `antiagy-logo-tile.png` | The logo cropped to its own rounded-square tile (1648×1648) | social preview, source for the others |
| `antiagy-logo-512.png` | The same tile at 512×512 (lighter, for the README) | README |
| `antiagy-app-icon.png` | Clean square app icon, 1024×1024, no outer canvas and no sparkle | store listings, docs |
| `antiagy-logo-transparent.png` | The mark on transparency | anywhere a logo is needed over a background |
| `antiagy-mark-transparent.png` | The mark alone, transparent, cropped to its content | overlays |
| `antiagy-social-preview.png` | 1280×640 repository social preview | GitHub |

The Android launcher assets are generated from the same source and live in `app/src/main/res/`:
`drawable-nodpi/ic_launcher_foreground.png` (adaptive foreground, mark inside the 66% safe zone),
`drawable-nodpi/ic_launcher_monochrome.png` (themed icons), `drawable/ic_launcher_background.xml` (the flat colour of
the logo's own tile corner, `#0D1019`) and `mipmap-*/ic_launcher[_round].png` at 48–192 px.

## Uploading the social preview

GitHub does not take the social preview from the repository, so it is set once by hand:

1. Open <https://github.com/sufiyan-sabeel/Antiagy> → **Settings**.
2. Scroll to **Social preview** → **Edit** → **Upload an image…**
3. Choose `assets/branding/antiagy-social-preview.png` (1280×640, under GitHub's 1 MB limit).
4. **Save**. The image appears when the repository is shared on social platforms and in link previews.
