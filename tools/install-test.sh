#!/usr/bin/env bash
# bash tools/install-test.sh out/sdcard MODULE : the installer on a made-up unit, nothing real is touched
set -euo pipefail
CARD=$(cd "$1" && pwd); ID=$2; . "$CARD/audi-mhi2-mods/$ID/module.conf"; CLASS=${REPLACES%% *}.class; W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
SH=${TEST_SH:-dash}
fail(){ echo "FAIL $1"; cat "$W/log" 2>/dev/null; exit 1; }
unit(){ # a fresh unit
  U=$W/$1; export MODS_TEST_ROOT=$U; A=$U/net/mmx/mnt/app/eso/hmi/lsd; P=$U/net/mmx/mnt/persist
  mkdir -p "$A/jars" "$P" "$U/net/mmx/ifs" "$U/net/rcc/dev/shmem" "$U/net/rcc/bin"
  printf '%s\n' '#!/bin/sh' 'VMOPTIONS="$VMOPTIONS -Xa=\n"' 'BOOTCLASSPATH="$BOOTCLASSPATH:/eso/hmi/lsd/jars/diag.jar"' '' \
    'on -p 12 /ifs/jre/bin/j9 $VMOPTIONS -Xbootclasspath:$BOOTCLASSPATH -jxe:$LSD_DIR/lsd.jxe &' 'echo tail' > "$A/lsd.sh"
  chmod 755 "$A/lsd.sh"; cp "$A/lsd.sh" "$W/stock"; echo diag > "$A/jars/diag.jar"
  [ -z "${STOCK_LSD:-}" ] || cat "$STOCK_LSD" > "$A/lsd.sh"; cp "$A/lsd.sh" "$W/stock"
  cp "$W/k3663.jxe" "$U/net/mmx/ifs/lsd.jxe"; }
card(){ rm -rf "$W/card"; cp -r "$CARD" "$W/card"; M=$W/card/audi-mhi2-mods/$ID
  sed -i "s/^FIRMWARE=[0-9a-f]*/FIRMWARE=$(head -c 64 "$W/k3663.jxe" | sha1sum | cut -d' ' -f1)/" "$M/install.sh"; }
run(){ $SH "$M/install.sh" "$1" > "$W/log" 2>&1; }
no(){ if run "$1"; then fail "must refuse: $2"; fi; grep -q 'FAILED' "$W/log" || fail "no reason: $2"; cmp -s "$A/lsd.sh" "$W/before" || fail "lsd.sh changed: $2"
  [ -z "$(find "$U" -name '*.new')" ] || fail "leftovers: $2"; }
loads(){ # what the VM would get: the block runs with the card folders of the made-up unit
  sed -n '/^BOOTCLASSPATH=/p; /#[A-Z_]*$/p' "$A/lsd.sh" | sed "s#/fs/#$U/net/mmx/fs/#g; s#\\([= ]\\)/eso/#\\1$U/net/mmx/mnt/app/eso/#g; s#sleep 1#:#" > "$W/boot"
  echo 'echo "$BOOTCLASSPATH"' >> "$W/boot"; BOOTCLASSPATH=X $SH "$W/boot" | sed "s#$U/net/mmx/mnt/app##g"; }
head -c 200 /dev/urandom > "$W/k3663.jxe"; card
IN=/eso/hmi/lsd/jars/$NAME.jar

unit plain; run install || fail install
[ "$(loads)" = "X:/eso/hmi/lsd/jars/diag.jar -Xbootclasspath/p:$IN" ] || fail "boot path $(loads)"
[ "$(stat -c %a "$A/lsd.sh")" = 755 ] || fail "rights of lsd.sh"
cp "$A/lsd.sh" "$W/once"; run install || fail again; cmp "$A/lsd.sh" "$W/once" || fail "second install changed lsd.sh"
mkdir -p "$U/net/mmx/fs/sda0"; for f in $ID audi-mhi2-mods; do : > "$U/net/mmx/fs/sda0/$f.disable"
  [ "$(loads)" = "X:/eso/hmi/lsd/jars/diag.jar" ] || fail "switch $f"; rm "$U/net/mmx/fs/sda0/$f.disable"; done
run status || fail status; grep -q 'same as on the card' "$W/log" || fail "status"
rm "$A/jars/$NAME.jar"; [ "$(loads)" = "X:/eso/hmi/lsd/jars/diag.jar" ] || fail "missing jar must not be loaded"
run uninstall || fail uninstall; cmp "$A/lsd.sh" "$W/stock" || fail "lsd.sh is not the stock one"
[ -z "$(find "$A/jars" -name "$NAME*")" ] || fail "jar stayed"
run uninstall || fail "uninstall twice"
echo "PASS install, again, both switches, status, uninstall: lsd.sh is back byte for byte"

# next to other mods, removed in both orders
other(){ sed -i "/\\/j9 /i case \"\$BOOTCLASSPATH\" in *-Xbootclasspath/p:*) BOOTCLASSPATH=\"\$BOOTCLASSPATH:/eso/hmi/lsd/jars/$1.jar\" ;; *) BOOTCLASSPATH=\"\$BOOTCLASSPATH -Xbootclasspath/p:/eso/hmi/lsd/jars/$1.jar\" ;; esac #$1" "$A/lsd.sh"; echo "$2" > "$A/jars/$1.jar"; }
unit both; other VIZ x; cp "$A/lsd.sh" "$W/viz"; run install || fail "next to VIZ"
loads | grep -q "$IN" && loads | grep -q VIZ.jar || fail "both must load: $(loads)"
run uninstall; cmp "$A/lsd.sh" "$W/viz" || fail "the other mod changed"
unit later; run install; other VIZ x; run uninstall || fail "uninstall under VIZ"; loads | grep -q "p:/eso/hmi/lsd/jars/VIZ.jar" || fail "VIZ lost: $(loads)"
echo "PASS another mod before and after ours stays"

unit clash; other MIB2PATCHER $CLASS; cp "$A/lsd.sh" "$W/before"; no install clash; grep -q MIB2PATCHER.jar "$W/log" || fail "names the mod"
unit unused; echo $CLASS > "$A/jars/unused.jar"; run install || fail "a jar that is not loaded is no conflict"
unit fw; echo other > "$U/net/mmx/ifs/lsd.jxe"; cp "$A/lsd.sh" "$W/before"; no install firmware
unit nojxe; rm "$U/net/mmx/ifs/lsd.jxe"; cp "$A/lsd.sh" "$W/before"; no install "no lsd.jxe"
unit busy; : > "$U/net/rcc/dev/shmem/flash.mib"; cp "$A/lsd.sh" "$W/before"; no install busy
unit layout; echo 'echo empty' > "$A/lsd.sh"; cp "$A/lsd.sh" "$W/before"; no install layout
unit bad; echo x >> "$M/$NAME.jar"; cp "$A/lsd.sh" "$W/before"; no install "damaged jar"; [ ! -e "$A/jars/$NAME.jar" ] || fail "damaged jar copied"; card
echo "PASS refuses a clash, another firmware, a busy M.I.B., an unknown lsd.sh, a damaged jar, and changes nothing"

# power cut: the script dies at every mv, cp, rm and sync in turn; lsd.sh must stay whole and the MMI must start
mkdir "$W/bin"
for c in cp mv rm sync; do printf '#!/bin/bash\nn=$(cat "%s/n"); echo $((n+1)) > "%s/n"\n[ $n -lt $(cat "%s/cut") ] || { [ %s = cp ] && head -c 40 "${@: -2:1}" > "${@: -1}"; kill -9 $PPID; exit 1; }\nexec /usr/bin/%s "$@"\n' "$W" "$W" "$W" $c $c > "$W/bin/$c"; done; chmod +x "$W"/bin/*
cuts=0
for act in install uninstall; do for cut in $(seq 0 16); do
  unit "cut-$act-$cut"; [ $act = install ] || run install; cp "$A/lsd.sh" "$W/before"; echo 0 > "$W/n"; echo "$cut" > "$W/cut"
  sed "s#^export PATH=#export PATH=$W/bin:#" "$M/install.sh" > "$M/cut.sh"
  { $SH "$M/cut.sh" $act > "$W/log" 2>&1 && end=1 || end=; } 2> /dev/null; [ -n "$end" ] || cuts=$((cuts+1))
  [ "$(grep -c '/j9 ' "$A/lsd.sh")" = 1 ] && [ "$(tail -1 "$A/lsd.sh")" = 'echo tail' ] || fail "cut $cut in $act: lsd.sh is not whole"
  if loads | grep -q "$IN"; then cmp -s "$M/$NAME.jar" "$A/jars/$NAME.jar" || fail "cut $cut in $act: a broken jar is loaded"; fi
  run install || fail "cut $cut in $act: install afterwards"; run uninstall; cmp "$A/lsd.sh" "$W/stock" || fail "cut $cut in $act: not stock afterwards"
done; done
[ $cuts -ge 8 ] || fail "only $cuts power cuts happened"
echo "PASS $cuts power cuts: lsd.sh whole, no broken jar loaded, install and uninstall work afterwards"

mkdir -p "$W/v"; cp -r "$W/card/." "$W/v/"
for n in command custom; do unit "cmd-$n"; VOLUME=$W/v $SH "$W/v/mod/$n.sh" > "$W/log" 2>&1; grep -q "OK: $TITLE installed" "$W/log" || fail "$n.sh"; done
echo "PASS command.sh and custom.sh as M.I.B. runs them"

# all modules on the card together: install one, the other, the first again, remove the second; every order
MODS=$(cd "$CARD/audi-mhi2-mods" && ls); n=$(echo $MODS | wc -w)
if [ "$n" -ge 2 ]; then
  jar(){ ( . "$W/card/audi-mhi2-mods/$1/module.conf"; echo "/eso/hmi/lsd/jars/$NAME.jar" ); }
  do_(){ $SH "$W/card/audi-mhi2-mods/$1/install.sh" $2 > "$W/log" 2>&1 || fail "$2 $1"; }
  for a in $MODS; do for b in $MODS; do [ $a != $b ] || continue
    for m in $a $b; do sed -i "s/^FIRMWARE=[0-9a-f]*/FIRMWARE=$(head -c 64 "$W/k3663.jxe" | sha1sum | cut -d' ' -f1)/" "$W/card/audi-mhi2-mods/$m/install.sh"; done
    unit "pair-$a-$b"; do_ $a install; do_ $b install; do_ $a install; l=$(loads); case "$l" in *"$(jar $a)"*) ;; *) fail "$a lost";; esac; case "$l" in *"$(jar $b)"*) ;; *) fail "$b lost";; esac
    do_ $b uninstall; l=$(loads); case "$l" in *"$(jar $b)"*) fail "$b still loads";; *"$(jar $a)"*) ;; *) fail "$a lost with $b";; esac
    do_ $a uninstall; cmp "$A/lsd.sh" "$W/stock" || fail "not stock after both"
  done; done
  twice=$(for m in $MODS; do ( . "$CARD/audi-mhi2-mods/$m/module.conf"; python3 -c "import sys,zipfile; print('\n'.join(zipfile.ZipFile(sys.argv[1]).namelist()))" "$CARD/audi-mhi2-mods/$m/$NAME.jar" ); done | sort | uniq -d)
  [ -z "$twice" ] || fail "the same file in two modules: $twice"
  echo "PASS $n modules together: any order, update, remove one, remove both, no class in two jars"
fi
