#!/usr/bin/env bash
# bash build.sh MODULE /path/to/lsd.jar        MODULE: enhanced-status-bar | media-visualizers
# lsd.jar: the classes of your own unit's lsd.jxe (K3663), unpacked with jxe2jar. It is not part of this repository.
# Result: out/sdcard, to be copied to the root of an M.I.B. SD card.
# Needs JDK 17+, python3, and the first time network access for ASM (Maven Central), or ASM_DIR with asm-9.7.jar and asm-tree-9.7.jar.
# A third argument "emu" makes out/emu/NAME.jar for the emulator instead, with a way in without a media source. EMU_JAR and EMU_DEMO: the names
# of the jar and of the demo flag in the emulator image.
set -euo pipefail
R=$(cd "$(dirname "$0")" && pwd); M=$R/${1%/}; LSD=$(realpath "$2"); EMU=${3:-}; . "$M/module.conf"
echo "908bf52c4ad2a491ad36fca47bfd0e34dba8402bb80e7ab918699456763019fb  $LSD" | sha256sum -c --quiet || { echo "this lsd.jar is not the one of K3663"; exit 1; }
A=${ASM_DIR:-$R/out/asm}; mkdir -p "$R/out/asm"
for n in asm asm-tree; do
  [ -f "$A/$n-9.7.jar" ] || curl -fsSL -o "$A/$n-9.7.jar" "https://repo1.maven.org/maven2/org/ow2/asm/$n/9.7/$n-9.7.jar"
done
CP=$A/asm-9.7.jar:$A/asm-tree-9.7.jar
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT; mkdir "$W/c" "$W/t" "$W/s"
jc(){ javac -encoding UTF-8 -nowarn -proc:none -Xlint:none -XDignore.symbol.file "$@" 2> "$W/err" || { cat "$W/err"; exit 1; }; }
export JAVA_TOOL_OPTIONS=; J="java -Dfile.encoding=UTF-8 -Djava.awt.headless=true"

cp -r "$M/src" "$W/src"
if [ -d "$M/icons" ]; then python3 "$M/icons/make.py" "$W/src"; fi
if [ "$EMU" = emu ] && [ -d "$M/emu" ]; then
  cp "$M"/emu/*.java "$W/src/"
  sed -i 's#// emulator build only#enter(m,MEDIA-20000,EVENT,20000+TRANS); VizEmu.start(m);#' "$W/src/de/audi/atip/statemachine/VizSm.java"
  sed -i "s#/jars/$NAME.jar#/jars/${EMU_JAR:-$NAME.jar}#" "$W"/src/de/audi/tghu/hmi/view/VizWidget.java
  sed -i "s#/eso/hmi/lsd/media-visualizers.demo#/eso/hmi/lsd/${EMU_DEMO:-media-visualizers.demo}#" "$W"/src/krypka/visualizer/VizLevels.java
fi
find "$W/src" -name '*.java' > "$W/list"; sed -i 's/.*/"&"/' "$W/list"
jc --release 8 -g:none -cp "$LSD" -d "$W/c" "@$W/list"
jc -cp "$CP" -d "$W/t" "$R/tools/Finish.java"
$J -cp "$W/t:$CP" Finish "$LSD" "$W/c" $REPLACES
if [ -d "$M/png" ]; then mkdir "$W/c/visualizers"; cp "$M"/png/*.png "$W/c/visualizers/"; fi

OUT=$R/out/sdcard/audi-mhi2-mods/$ID; [ "$EMU" != emu ] || OUT=$R/out/emu
mkdir -p "$OUT"; JAR=$OUT/$NAME.jar
python3 - "$W/c" "$JAR" <<'PY'
import os, sys, zipfile
d, out = sys.argv[1:]
files = sorted(os.path.relpath(os.path.join(r, f), d) for r, _, fs in os.walk(d) for f in fs)
with zipfile.ZipFile(out, 'w') as z:                       # fixed dates: the same sources give the same file
    for f in files: z.writestr(zipfile.ZipInfo(f, (2026, 1, 1, 0, 0, 0)), open(os.path.join(d, f), 'rb').read(), zipfile.ZIP_DEFLATED, 9)
PY
if [ "$EMU" = emu ]; then ls -l "$JAR"; echo "READY for the emulator"; exit 0; fi

# tests: real firmware classes; where a module draws, the native graphics are replaced by stand-ins in test/stub
if [ -d "$M/test/stub" ]; then find "$M/test/stub" -name '*.java' > "$W/list"; sed -i 's/.*/"&"/' "$W/list"; jc -cp "$LSD" -d "$W/s" "@$W/list"; fi
jc -cp "$W/s:$JAR:$LSD" -d "$W/t" "$M"/test/*.java
for t in $TESTS; do
  v=all; case "$t" in *VizTest) v=none;; esac
  $J -Xverify:$v -Dviz.jar="$JAR" -cp "$W/t:$W/s:$JAR:$LSD" "$t" ${SHOTS:-} > "$W/log" 2>&1 || { tail -30 "$W/log"; echo "FAIL $t"; exit 1; }
  grep PASS "$W/log"
done

mkdir -p "$R/out/sdcard/mod"; for n in command custom; do cp "$R/tools/command.sh" "$R/out/sdcard/mod/$n.sh"; done
cp "$R/tools/install.sh" "$M/module.conf" "$OUT/"; sha1sum "$JAR" | cut -d' ' -f1 > "$JAR.sha1"
bash "$R/tools/install-test.sh" "$R/out/sdcard" "$ID"
echo "READY $OUT"; sha256sum "$JAR"
