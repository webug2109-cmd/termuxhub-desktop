#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
DIST_ROOT="$ROOT/desktop/build/compose/binaries/main/app"
if [[ ! -d "$DIST_ROOT" ]]; then
  DIST_ROOT="$(find "$ROOT/desktop/build/compose/binaries" -type d -name 'Slab' | head -n 1 || true)"
fi
if [[ -z "${DIST_ROOT}" || ! -d "$DIST_ROOT" ]]; then
  echo "Distributable not found. Run ./gradlew :desktop:createDistributable first." >&2
  exit 1
fi

OUT_DIR="$ROOT/desktop/build/compose/binaries/main/appimage"
APPDIR="$OUT_DIR/Slab.AppDir"
rm -rf "$APPDIR"
mkdir -p "$APPDIR/usr/bin" "$APPDIR/usr/share/applications" "$APPDIR/usr/share/icons/hicolor/512x512/apps" "$APPDIR/usr/share/doc/slab"

cp -a "$DIST_ROOT/." "$APPDIR/usr/bin/"
cp "$ROOT/desktop/packaging/icons/slab-512.png" "$APPDIR/slab.png"
cp "$ROOT/desktop/packaging/icons/slab-512.png" "$APPDIR/usr/share/icons/hicolor/512x512/apps/slab.png"
cp "$ROOT/desktop/packaging/slab.desktop" "$APPDIR/slab.desktop"
cp "$ROOT/desktop/packaging/slab.desktop" "$APPDIR/usr/share/applications/slab.desktop"
cp "$ROOT/LICENSE" "$APPDIR/usr/share/doc/slab/LICENSE"
cp "$ROOT/NOTICE" "$APPDIR/usr/share/doc/slab/NOTICE" 2>/dev/null || true
cp "$ROOT/THIRD_PARTY_NOTICES.md" "$APPDIR/usr/share/doc/slab/THIRD_PARTY_NOTICES.md" 2>/dev/null || true

cat > "$APPDIR/AppRun" <<'EOF'
#!/usr/bin/env bash
HERE="$(dirname "$(readlink -f "$0")")"
exec "$HERE/usr/bin/bin/Slab" "$@"
EOF
chmod +x "$APPDIR/AppRun"

if [[ ! -x "$APPDIR/usr/bin/bin/Slab" ]]; then
  BIN="$(find "$APPDIR/usr/bin" -type f -name 'Slab' | head -n 1 || true)"
  if [[ -n "$BIN" ]]; then
    cat > "$APPDIR/AppRun" <<EOF
#!/usr/bin/env bash
HERE="\$(dirname "\$(readlink -f "\$0")")"
exec "\$HERE/${BIN#$APPDIR/}" "\$@"
EOF
    chmod +x "$APPDIR/AppRun"
  fi
fi

TOOL="$OUT_DIR/appimagetool-x86_64.AppImage"
if [[ ! -x "$TOOL" ]]; then
  wget -q -O "$TOOL" "https://github.com/AppImage/AppImageKit/releases/download/continuous/appimagetool-x86_64.AppImage"
  chmod +x "$TOOL"
fi

ARCH=x86_64 "$TOOL" --appimage-extract-and-run "$APPDIR" "$OUT_DIR/Slab-x86_64.AppImage"
echo "Wrote $OUT_DIR/Slab-x86_64.AppImage"
