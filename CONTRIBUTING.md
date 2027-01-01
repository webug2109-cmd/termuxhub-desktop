# Contributing to SLAB

SLAB is an unofficial desktop fork of [Termux Hub](https://github.com/maazm7d/TermuxHub) by maazm7d.

## Catalog tools

New Termux tools belong in the upstream Termux Hub catalog, not in this desktop fork. Follow the upstream [CONTRIBUTING.md](https://github.com/maazm7d/TermuxHub/blob/main/CONTRIBUTING.md).

## Desktop changes

- Keep install commands copy-only. Do not add automatic execution.
- Keep original Termux commands visible.
- Add Kali/Debian suggestions only after a reviewed mapping.
- Preserve GPL-3.0, upstream copyright notices, and credit to maazm7d.
- Do not imply endorsement by maazm7d.

## Build

```bash
./gradlew :desktop:test :desktop:run
```
