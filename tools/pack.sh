#!/usr/bin/env bash
# bash tools/pack.sh : one archive per module in out/release, from out/sdcard. Unpack it to the root of an M.I.B. SD card.
set -euo pipefail
R=$(cd "$(dirname "$0")/.." && pwd); mkdir -p "$R/out/release"
for m in "$R"/out/sdcard/audi-mhi2-mods/*/; do
  python3 - "$R" "$(basename "$m")" "$(. "$m/module.conf"; echo "$VERSION")" <<'PY'
import os, sys, zipfile
root, mod, version = sys.argv[1:]
card, out = f'{root}/out/sdcard', f'{root}/out/release/{mod}-{version}-K3663.zip'
folder = f'audi-mhi2-mods/{mod}'
files = {f'mod/{n}.sh': f'{card}/mod/{n}.sh' for n in ('command', 'custom')}
files |= {f'{folder}/{f}': f'{card}/{folder}/{f}' for f in sorted(os.listdir(f'{card}/{folder}'))}
files |= {f'{folder}/{f}': f'{root}/{f}' for f in ('LICENSE', 'NOTICE.md')}
with zipfile.ZipFile(out, 'w') as z:
    for name, path in files.items(): z.writestr(zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0)), open(path, 'rb').read(), zipfile.ZIP_DEFLATED, 9)
print(os.path.basename(out), os.path.getsize(out), 'bytes:', ', '.join(files))
PY
done
( cd "$R/out/release" && sha256sum -- *.zip | tee SHA256SUMS )
