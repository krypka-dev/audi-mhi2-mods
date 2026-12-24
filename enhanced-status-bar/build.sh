#!/usr/bin/env bash
# bash enhanced-status-bar/build.sh /path/to/lsd.jar
# lsd.jar: the classes of your own unit's lsd.jxe (K3663), unpacked with jxe2jar. It is not part of this repository.
# Needs JDK 17+, python3, and the first time network access for ASM (Maven Central), or ASM_DIR with asm-9.7.jar and asm-tree-9.7.jar.
set -euo pipefail
H=$(cd "$(dirname "$0")" && pwd); R=$(cd "$H/.." && pwd); LSD=$(realpath "$1"); OUT=$R/out/sdcard
echo "908bf52c4ad2a491ad36fca47bfd0e34dba8402bb80e7ab918699456763019fb  $LSD" | sha256sum -c --quiet || { echo "this lsd.jar is not the one of K3663"; exit 1; }
A=${ASM_DIR:-$R/out/asm}; mkdir -p "$R/out/asm"
for n in asm asm-tree; do
  [ -f "$A/$n-9.7.jar" ] || curl -fsSL -o "$A/$n-9.7.jar" "https://repo1.maven.org/maven2/org/ow2/asm/$n/9.7/$n-9.7.jar"
done
CP=$A/asm-9.7.jar:$A/asm-tree-9.7.jar
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT; mkdir "$W/c" "$W/t" "$W/g"

python3 - "$H/icons" "$W/g/StatusLineIcons.java" <<'PY'
import sys
png = lambda n: ','.join(str(b - 256 if b > 127 else b) for b in open(f'{sys.argv[1]}/{n}.png', 'rb').read())
open(sys.argv[2], 'w').write('package de.audi.tghu.hmi.view; final class StatusLineIcons { '
    + ' '.join('static byte[] %s() { return new byte[]{%s}; }' % (n, png(n)) for n in ('battery', 'fuel')) + ' }')
PY
find "$H/src" "$W/g" -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -nowarn -proc:none -Xlint:none --release 8 -g:none -cp "$LSD" -d "$W/c" 2>&1 | grep -v '^Note:\|^warning:\|^[0-9]* warning' || true
javac -nowarn -proc:none -cp "$CP" -d "$W/t" "$R/tools/Finish.java"
java -cp "$W/t:$CP" Finish "$LSD" "$W/c" de/audi/tghu/system/hmi/Activator de/audi/tghu/settings/hmi/Activator

M=$OUT/audi-mhi2-mods/enhanced-status-bar; rm -rf "$M"; mkdir -p "$M" "$OUT/mod"
python3 - "$W/c" "$M/EnhancedStatusBar.jar" <<'PY'
import os, sys, zipfile
d, out = sys.argv[1:]
files = sorted(os.path.relpath(os.path.join(r, f), d) for r, _, fs in os.walk(d) for f in fs)
with zipfile.ZipFile(out, 'w') as z:                       # fixed dates: the same sources give the same file
    for f in files: z.writestr(zipfile.ZipInfo(f, (2026, 1, 1, 0, 0, 0)), open(os.path.join(d, f), 'rb').read(), zipfile.ZIP_DEFLATED, 9)
PY
J=$M/EnhancedStatusBar.jar
javac -encoding UTF-8 -nowarn -proc:none -Xlint:none -XDignore.symbol.file -cp "$J:$LSD" -d "$W/t" "$H"/test/*.java 2>&1 | grep -v '^Note:' || true
for t in ReaderTest ScreenTest; do java -Xverify:all -cp "$W/t:$J:$LSD" de.audi.tghu.hmi.view.$t | tee "$W/log"; grep -q ^PASS "$W/log"; done

cp "$H/sdcard/install.sh" "$M/"; cp "$R/tools/command.sh" "$OUT/mod/"
( cd "$M" && sha1sum EnhancedStatusBar.jar | cut -d' ' -f1 > EnhancedStatusBar.jar.sha1 )
bash "$H/test/install-test.sh" "$OUT"
echo "READY $OUT"; sha256sum "$J"
