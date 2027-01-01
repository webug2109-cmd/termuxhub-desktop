# SLAB

<p align="center">
  <img src="desktop/src/main/resources/brand/slab-logo.png" alt="SLAB" width="640" />
</p>

<p align="center">
  Unofficial desktop fork of <a href="https://github.com/maazm7d/TermuxHub">Termux Hub</a> by <a href="https://github.com/maazm7d">maazm7d</a>.
</p>

<p align="center">
  <a href="https://github.com/webug2109-cmd/termuxhub-desktop/actions/workflows/ci.yml"><img src="https://github.com/webug2109-cmd/termuxhub-desktop/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-white" alt="License"></a>
  <a href="https://github.com/webug2109-cmd/termuxhub-desktop/releases"><img src="https://img.shields.io/github/v/release/webug2109-cmd/termuxhub-desktop" alt="Release"></a>
</p>

SLAB is a Compose Multiplatform desktop catalog for Windows and Linux (Kali/Debian). The card deck uses SLAB's own 184-tool catalog. The project remains an unofficial desktop fork of Termux Hub by maazm7d, and the upstream Android sources, credit, and GPL-3.0 license stay in this repository.

This project is **not** endorsed by maazm7d. Desktop port modifications dated **2026-12-31**. Desktop port credit: **Cyph3r Kab4l**.

> Termux Hub is a read-only index for discovery only and does not host, distribute, execute, or endorse any third-party tools; all use is at your own risk, and you are solely responsible for reviewing code, licenses, security, and legal compliance. This project is provided “AS IS”, with no warranties and no liability for any damage, security issues, or legal consequences.

## Features

- 184-tool SLAB catalog with search, a 14-category carousel, and a Saved filter
- Aerial 3D tool deck with Flip, Suck, Burn, Shatter, Drop, and Random open effects
- Card fronts show the bundled setB image and the tool name on one line below it
- Card backs show the description, then Install, Config, and Usage with Copy buttons and Kali, Windows, and Termux tabs
- Interactive PTY terminal running the user shell on Linux, or PowerShell/WSL on Windows
- Run in terminal pastes a command and executes it only after Enter
- Hall of Fame and About, with GPL-3.0 and upstream credit
- Offline metadata snapshot for first launch
- Bundled JRE in release packages

## Screenshots

Screenshots below are captured from the running app.

![SLAB main deck](docs/screenshots/hub.png)

![SLAB card back](docs/screenshots/card-back.png)

![SLAB terminal](docs/screenshots/terminal.png)

![SLAB about](docs/screenshots/about.png)

SLAB catalog: **184 tools**. Bundled setB images: **184 matched, 0 unmatched**. Install fields verified against Debian, Kali, Termux, or winget-pkgs: **463 verified, 273 unverified**.

## Install

### Windows

1. Download `Slab.msi` or `Slab-portable.zip` from the [Releases](https://github.com/webug2109-cmd/termuxhub-desktop/releases) page.
2. Install the MSI, or unzip the portable build and run `Slab.exe`.
3. No system Java is required.

### Kali / Debian

```bash
sudo apt install ./slab_1.0.0_amd64.deb
```

Or make the AppImage executable and run it:

```bash
chmod +x Slab-x86_64.AppImage
./Slab-x86_64.AppImage
```

If FUSE is unavailable:

```bash
./Slab-x86_64.AppImage --appimage-extract-and-run
```

## Build from source

Requirements: JDK 21.

```bash
./gradlew :desktop:test :desktop:run
```

Linux packages:

```bash
./gradlew :desktop:packageDeb :desktop:createDistributable
bash desktop/packaging/build-appimage.sh
```

## Architecture

- `app/` keeps the upstream Android sources from Termux Hub.
- `desktop/` is the SLAB Compose Multiplatform JVM app.
- Catalog refresh order: remote upstream metadata, last local SQLite cache, bundled snapshot.
- Favorites live in a separate table and survive catalog refresh.
- `CategoryCarousel` and `AerialDeck` are self-contained so they can be restyled.

## Credits

- Original Termux Hub application and catalog: [maazm7d](https://github.com/maazm7d) — [maazm7d/TermuxHub](https://github.com/maazm7d/TermuxHub)
- Desktop port: Cyph3r Kab4l
- Fonts: Outfit and IBM Plex Mono, SIL Open Font License

Donation links in the About screen support the original author, maazm7d.

## License

SLAB is licensed under the GNU General Public License version 3. See [LICENSE](LICENSE).

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3.

The complete corresponding source for each binary release is this repository at the matching tag.
