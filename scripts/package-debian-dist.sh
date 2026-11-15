#!/usr/bin/env bash
# Debian distributables with the minimal jlink runtime: self-extracting .run, zip of the app folder,
# .deb, plus the universal jar.
# Run through Gradle (packageDebianDist), which sets JAVA_HOME, APP_NAME, VERSION, MAIN_CLASS, JAR_DIR,
# MAIN_JAR, ARCH, ICON, DEST and WORK.
set -Eeuo pipefail

# Also reached by ./gradlew packageDebianDist without the shortcut: refuse the Windows checkout under WSL
# (DrvFs shows every file as 777, which ends up in the zip/.run and makes dpkg-deb fail).
case "$(stat -f -c %T "$(dirname "${BASH_SOURCE[0]}")")" in
  v9fs | 9p | drvfs)
    echo "This checkout is on a Windows drive. Build from a clone on the Linux disk." >&2
    exit 2
    ;;
esac

for name in JAVA_HOME APP_NAME VERSION MAIN_CLASS JAR_DIR MAIN_JAR ARCH ICON DEST WORK; do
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
# Same package name as the CI deb and earlier releases, so dpkg upgrades in place.
"$jpackage" --type deb "${common[@]}" --linux-package-name bibyte --linux-shortcut --description "${APP_NAME} converter" --dest "$work_dir/deb"

base="${out_dir}/${APP_NAME}-${VERSION}-debian-${ARCH}"
rm -f -- "${base}.run" "${base}.zip" "${base}.deb"
bash "$repo/tools/sfx/make_run.sh" "${APP_NAME}-${VERSION}-runtime-minimo" "${APP_NAME}/bin/${APP_NAME}" \
  "$work_dir/app" "$APP_NAME" "${base}.run"
# Paths inside the zip are relative to the app folder parent (no build path prefixes).
(cd "$work_dir/app" && zip -q -r -y "${base}.zip" "$APP_NAME")
generated="$(find "$work_dir/deb" -maxdepth 1 -type f -name '*.deb' -print | sort | tail -n 1)"
[[ -n "$generated" ]] || { echo "No DEB generated in $work_dir/deb" >&2; exit 1; }
mv -f -- "$generated" "${base}.deb"
cp -f -- "$jar" "$out_dir/"
echo "Debian distributables created in $out_dir"
