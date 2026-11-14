#!/usr/bin/env bash
# macOS distributables with the minimal jlink runtime: <App>.app inside a .dmg and inside a .zip, plus the
# universal jar. Not signed with a Developer ID and not notarized (jpackage only signs ad hoc).
# Run through Gradle (packageMacDist), which sets JAVA_HOME, APP_NAME, VERSION, MAIN_CLASS, JAR_DIR,
# MAIN_JAR, ARCH, ICON, DEST and WORK. Must run on the macOS system bash (3.2).
set -Eeuo pipefail

for name in JAVA_HOME APP_NAME VERSION MAIN_CLASS JAR_DIR MAIN_JAR ARCH ICON DEST WORK; do
  if [[ -z "${!name:-}" ]]; then
    echo "Missing ${name}. Run through Gradle: ./gradlew packageMacDist" >&2
    exit 1
  fi
done

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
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
mkdir -p "$work_dir/in" "$work_dir/dmg"
# Stage only the current jar: build/libs may hold jars of other versions.
cp -- "$jar" "$work_dir/in/"

DEST="$work_dir/jre-min" bash "$here/jlink-unix.sh"

"$jpackage" --type app-image \
  --name "$APP_NAME" \
  --app-version "$VERSION" \
  --input "$work_dir/in" \
  --main-jar "$MAIN_JAR" \
  --main-class "$MAIN_CLASS" \
  --runtime-image "$work_dir/jre-min" \
  --icon "$icon_abs" \
  --dest "$work_dir/app"
bundle="$work_dir/app/${APP_NAME}.app"
[[ -x "$bundle/Contents/MacOS/$APP_NAME" ]] || { echo "App bundle not generated: $bundle" >&2; exit 1; }

base="${out_dir}/${APP_NAME}-${VERSION}-macos-${ARCH}"
rm -f -- "${base}.dmg" "${base}.zip"
# ditto keeps the bundle symlinks and the ad hoc signature; plain zip can break both.
ditto -c -k --sequesterRsrc --keepParent "$bundle" "${base}.zip"
# hdiutil directly (no Finder scripting like jpackage --type dmg, which needs a GUI session).
ditto "$bundle" "$work_dir/dmg/${APP_NAME}.app"
ln -s /Applications "$work_dir/dmg/Applications"
hdiutil create -volname "${APP_NAME} ${VERSION}" -srcfolder "$work_dir/dmg" -ov -format UDZO "${base}.dmg"
cp -f -- "$jar" "$out_dir/"
echo "macOS distributables created in $out_dir"
