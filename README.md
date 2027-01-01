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

SLAB is a Compose Multiplatform desktop catalog for Windows and Linux (Kali/Debian). It reads the public Termux Hub metadata published by maazm7d and presents tools as a 3D card deck.

This project is **not** endorsed by maazm7d. Desktop port modifications dated **2026-12-31**. Desktop port credit: **Cyph3r Kab4l**.

> Termux Hub is a read-only index for discovery only and does not host, distribute, execute, or endorse any third-party tools; all use is at your own risk, and you are solely responsible for reviewing code, licenses, security, and legal compliance. This project is provided “AS IS”, with no warranties and no liability for any damage, security issues, or legal consequences.

## Features

- Full upstream catalog with search, category carousel, and Saved filter
- Aerial 3D tool deck with Flip, Suck, Burn, Shatter, Drop, and Random open effects
- Card fronts show each tool's upstream thumbnail, matched by tool id
- Card back with the tool description, then Install, Config, and Usage copy actions
- Original Termux commands plus reviewed Kali/Debian suggestions and WSL notes for Windows
- Embedded terminal that runs a command only after explicit confirmation
- Hall of Fame and About, with GPL-3.0 and upstream credit
- Offline metadata snapshot for first launch
- Bundled JRE in release packages

## Screenshots

Screenshots below are captured from the running app.

![SLAB main deck](docs/screenshots/hub.png)

![SLAB card back](docs/screenshots/card-back.png)

![SLAB about](docs/screenshots/about.png)

Bundled thumbnail match against the pinned catalog: **179 matched, 0 unmatched**.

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
