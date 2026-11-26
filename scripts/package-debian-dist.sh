#!/usr/bin/env bash
# Debian distributables with the minimal jlink runtime: self-extracting .run, zip of the app folder,
# .deb, plus the universal jar.
# Run through Gradle (packageDebianDist), which sets JAVA_HOME, APP_NAME, VERSION, MAIN_CLASS, JAR_DIR,
# MAIN_JAR, ARCH, ICON, DEST and WORK. APP_NAME is the slug (package, command, folder and file names);
# APP_DISPLAY_NAME is the name people see (.desktop entry, package description).
set -Eeuo pipefail

# Also reached by ./gradlew packageDebianDist without the shortcut: refuse the Windows checkout under WSL
# (DrvFs shows every file as 777, which ends up in the zip/.run and makes dpkg-deb fail).
case "$(stat -f -c %T "$(dirname "${BASH_SOURCE[0]}")")" in
  v9fs | 9p | drvfs)
    echo "This checkout is on a Windows drive. Build from a clone on the Linux disk." >&2
    exit 2
    ;;
esac

for name in JAVA_HOME APP_NAME APP_DISPLAY_NAME VERSION MAIN_CLASS JAR_DIR MAIN_JAR ARCH ICON DEST WORK; do
  if [[ -z "${!name:-}" ]]; then
    echo "Missing ${name}. Run through Gradle: ./gradlew packageDebianDist" >&2
    exit 1
  fi
done
for tool in zip fakeroot dpkg-deb; do
  if ! command -v "$tool" >/dev/null 2>&1; then
    echo "Required tool not found: ${tool} (sudo apt install zip fakeroot)" >&2
    exit 1
  fi
done

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
repo="$(dirname "$here")"
jar="${JAR_DIR}/${MAIN_JAR}"
mkdir -p "$DEST"
out_dir="$(cd "$DEST" && pwd)"
work_dir="$WORK"
jpackage="${JAVA_HOME}/bin/jpackage"
[[ -f "$jar" ]] || { echo "Main JAR not found: $jar" >&2; exit 1; }
[[ -f "$ICON" ]] || { echo "Icon not found: $ICON" >&2; exit 1; }
[[ -x "$jpackage" ]] || { echo "jpackage not found at $jpackage (JAVA_HOME must point to a JDK)" >&2; exit 1; }
icon_abs="$(cd "$(dirname "$ICON")" && pwd)/$(basename "$ICON")"

rm -rf -- "$work_dir"
mkdir -p "$work_dir/in" "$work_dir/deb"
# Stage only the current jar: build/libs may hold jars of other versions.
cp -- "$jar" "$work_dir/in/"

DEST="$work_dir/jre-min" bash "$here/jlink-unix.sh"

common=(
  --name "$APP_NAME"
  --app-version "$VERSION"
  --input "$work_dir/in"
  --main-jar "$MAIN_JAR"
  --main-class "$MAIN_CLASS"
  --runtime-image "$work_dir/jre-min"
  --icon "$icon_abs"
)
"$jpackage" --type app-image "${common[@]}" --dest "$work_dir/app"
# The app folder (zip, .run) carries the licenses (GPLv3: the package holds FlatLaf, see LICENSE).
install -m 0644 "$repo/LICENSE" "$work_dir/app/$APP_NAME/LICENSE"
install -m 0644 "$repo/LICENSE-GPL-3.0" "$work_dir/app/$APP_NAME/LICENSE-GPL-3.0"
# jpackage builds the deb (it computes Depends) with the app in /opt/<package>/. No --linux-shortcut: the
# .desktop file is added below in the standard place instead of jpackage's xdg-desktop-menu postinst.
"$jpackage" --type deb "${common[@]}" --linux-package-name "$APP_NAME" \
  --description "$APP_DISPLAY_NAME" --dest "$work_dir/deb"
generated="$(find "$work_dir/deb" -maxdepth 1 -type f -name '*.deb' -print | sort | tail -n 1)"
[[ -n "$generated" ]] || { echo "No DEB generated in $work_dir/deb" >&2; exit 1; }

# Repack with what jpackage cannot write: maintainer, the old package names this one replaces (7.0.x "bibyte",
# older local builds "bitbyte"), the /usr/bin command and the .desktop entry.
pkg_root="$work_dir/deb-root"
fakeroot dpkg-deb -R "$generated" "$pkg_root"
[[ -x "$pkg_root/opt/$APP_NAME/bin/$APP_NAME" ]] || { echo "Launcher not found in the deb: /opt/$APP_NAME/bin/$APP_NAME" >&2; exit 1; }
sed -i -E \
  -e '/^(Maintainer|Provides|Conflicts|Replaces):/d' \
  -e '/^Description:/i Maintainer: Mauricio Menon <54405514+mauriciomenon@users.noreply.github.com>\nConflicts: bibyte, bitbyte\nReplaces: bibyte, bitbyte\nProvides: bibyte, bitbyte' \
  "$pkg_root/DEBIAN/control"
grep -q '^Conflicts: bibyte, bitbyte$' "$pkg_root/DEBIAN/control" || { echo "DEBIAN/control was not updated" >&2; exit 1; }
mkdir -p "$pkg_root/usr/bin" "$pkg_root/usr/share/applications" "$pkg_root/usr/share/pixmaps"
install -m 0644 "$icon_abs" "$pkg_root/usr/share/pixmaps/$APP_NAME.png"
ln -s "/opt/$APP_NAME/bin/$APP_NAME" "$pkg_root/usr/bin/$APP_NAME"
printf '%s\n' '[Desktop Entry]' 'Type=Application' "Name=$APP_DISPLAY_NAME" \
  'Comment=Conversao BITBYT/PNTNO e tabelas de UTRs do SCADA NMR5' "Exec=/usr/bin/$APP_NAME" \
  "Icon=$APP_NAME" 'Terminal=false' 'Categories=Utility;' \
  > "$pkg_root/usr/share/applications/$APP_NAME.desktop"
chmod 0644 "$pkg_root/usr/share/applications/$APP_NAME.desktop"
# License: the full text next to the app; both copyright files (Debian's and jpackage's) in plain text, license
# line only (owner: no copyright name or year).
install -m 0644 "$repo/LICENSE" "$pkg_root/opt/$APP_NAME/LICENSE"
install -m 0644 "$repo/LICENSE-GPL-3.0" "$pkg_root/opt/$APP_NAME/LICENSE-GPL-3.0"
mkdir -p "$pkg_root/usr/share/doc/$APP_NAME"
for copyright in "$pkg_root/usr/share/doc/$APP_NAME/copyright" "$pkg_root/opt/$APP_NAME/share/doc/copyright"; do
  printf '%s\n' 'Licenca: GPL-2.0-or-later. Texto completo em /usr/share/common-licenses/GPL-2.' > "$copyright"
  chmod 0644 "$copyright"
done
rm -f -- "$generated"
fakeroot dpkg-deb --root-owner-group --build "$pkg_root" "$generated"

base="${out_dir}/${APP_NAME}-${VERSION}-debian-${ARCH}"
rm -f -- "${base}.run" "${base}.zip" "${base}.deb"
bash "$repo/tools/sfx/make_run.sh" "${APP_NAME}-${VERSION}-runtime-minimo" "${APP_NAME}/bin/${APP_NAME}" \
  "$work_dir/app" "$APP_NAME" "${base}.run"
# Paths inside the zip are relative to the app folder parent (no build path prefixes).
(cd "$work_dir/app" && zip -q -r -y "${base}.zip" "$APP_NAME")
mv -f -- "$generated" "${base}.deb"
cp -f -- "$jar" "$out_dir/"
echo "Debian distributables created in $out_dir"
