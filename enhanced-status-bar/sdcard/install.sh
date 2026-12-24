#!/bin/sh
# Enhanced Status Bar for Audi MHI2, firmware MHI2_ER_AU57x_K3663 (MU1425).
# install.sh install | uninstall | status
# Changes on the unit: one jar, one marked block in lsd.sh, one folder in /mnt/persist. Other mods in lsd.sh stay as they are.
# The way of loading a jar and of telling the firmware by lsd.jxe follows MIB2-Patcher, Copyright (c) 2026 TfourJ, GPL-3.0.

NAME=EnhancedStatusBar
MARK="#ENHANCED_STATUS_BAR"
FIRMWARE=0b0340deda476160cd63d54ca2e36f316d08c068	# sha1 of the first 64 bytes of lsd.jxe
OFF=enhanced-status-bar.disable						# empty file in the root of a card or stick: the MMI starts without the jar
OFF_ALL=audi-mhi2-mods.disable						# the same for all modules
# Firmware classes this jar needs for itself, in the stock version. A mod that has them too cannot work next to it.
CLASSES="de/audi/tghu/system/hmi/Activator.class de/audi/tghu/settings/hmi/Activator.class
de/audi/tghu/system/hmi/mibhigh3d/SystemScreenFactory.class de/audi/tghu/settings/hmi/mibhigh3d/SettingsScreenFactory.class"

T=${MODS_TEST_ROOT:-}								# tests only
export PATH=/proc/boot:/sbin:/bin:/usr/bin:/usr/sbin:/net/mmx/bin:/net/mmx/usr/bin:/net/mmx/mnt/app/armle/bin:/net/mmx/mnt/app/armle/usr/bin:$PATH
HERE=$(dirname "$0")
APP=$T/net/mmx/mnt/app
LSD=$APP/eso/hmi/lsd/lsd.sh
JARS=$APP/eso/hmi/lsd/jars
JAR=$JARS/$NAME.jar
JXE=$T/net/mmx/ifs/lsd.jxe
DATA=$T/net/mmx/mnt/persist/enhanced-status-bar

# M.I.B. runs this on the RCC, the files are on the MMX: what fails across that link is tried again on the MMX itself
mmx() { "$@" 2> /dev/null || on -f mmx "$@" 2> /dev/null; }
if (print -r -- x) > /dev/null 2>&1; then out() { print -r -- "$1"; }; else out() { printf '%s\n' "$1"; }; fi
say() { echo "$*"; { echo "$*" >> "$DATA/install.log"; } 2> /dev/null; }
rw() { [ -n "$T" ] || mount -uw "$APP" 2> /dev/null; }
ro() { sync; [ -n "$T" ] || mount -ur "$APP" 2> /dev/null; }
die() { mmx rm -f "$LSD.new" "$JAR.new"; ro; say "FAILED: $*"; exit 1; }

sha() {
	for t in sha1sum "$T/net/rcc/usr/bin/sha1sum" "$HERE/../../apps/sbin/sha1sum"; do
		s=$("$t" "$1" 2> /dev/null) || continue
		set -- $s
		echo "$1"
		return 0
	done
	return 1
}
firmware() {
	dd if="$JXE" of="$DATA/id.tmp" bs=64 count=1 2> /dev/null || return 1
	sha "$DATA/id.tmp"
	rm -f "$DATA/id.tmp"
}
# The line that starts the Java VM; our block goes in front of it
is_start() {
	case "$1" in
		'#'*) return 1 ;;
		'$J9'*|*'/j9 '*'$BOOTCLASSPATH'*) return 0 ;;
	esac
	return 1
}
starts() {
	n=0
	while IFS= read -r l || [ -n "$l" ]; do is_start "$l" && n=$((n + 1)); done < "$1"
	echo $n
}
line() { out "$1 $MARK"; }
block() {
	line "ESB_JAR=/eso/hmi/lsd/jars/$NAME.jar; ESB_OFF="
	# a card mounts a few seconds after this point
	line 'for t in 1 2 3 4 5; do [ -d /fs/sda0 ] || [ -d /fs/sdb0 ] || [ -d /fs/usb0_0 ] || sleep 1; done'
	line "for d in /eso/hmi/lsd /fs/sda0 /fs/sdb0 /fs/usb0 /fs/usb0_0; do [ -f \$d/$OFF ] && ESB_OFF=1; [ -f \$d/$OFF_ALL ] && ESB_OFF=1; done"
	line 'if [ -z "$ESB_OFF" ] && [ -f $ESB_JAR ]; then case "$BOOTCLASSPATH" in'
	line '*-Xbootclasspath/p:*) BOOTCLASSPATH="${BOOTCLASSPATH%%-Xbootclasspath/p:*}-Xbootclasspath/p:$ESB_JAR:${BOOTCLASSPATH#*-Xbootclasspath/p:}" ;;'
	line '*) BOOTCLASSPATH="$BOOTCLASSPATH -Xbootclasspath/p:$ESB_JAR" ;;'
	line 'esac; fi'
}
# Writes lsd.sh anew without our lines, with $1 = add plus the current block; one rename puts it in place
rewrite() {
	N=$DATA/lsd.sh.tmp
	put=
	while IFS= read -r l || [ -n "$l" ]; do
		case "$l" in *"$MARK"*) continue ;; esac
		if [ "$1" = add ] && [ -z "$put" ] && is_start "$l"; then block; put=1; fi
		out "$l"
	done < "$LSD" > "$N" || return 1
	[ "$(starts "$N")" = 1 ] || return 1
	if [ "$1" = add ]; then grep -q "$MARK" "$N" || return 1
	else ! grep -q "$MARK" "$N" || return 1; fi
	mmx cp -p "$LSD" "$LSD.new" && mmx cp "$N" "$LSD.new" || return 1		# the first copy is for the rights of the file
	want_lsd=$(sha "$N")
	[ -n "$want_lsd" ] && [ "$(sha "$LSD.new")" = "$want_lsd" ] || return 1
	sync
	mmx mv -f "$LSD.new" "$LSD" || return 1
	rm -f "$N"
}
# Names the jar in $JARS that lsd.sh loads and that has one of our classes
conflict() {
	for j in "$JARS"/*.jar; do
		b=${j##*/}
		[ -f "$j" ] && [ "$b" != "$NAME.jar" ] && grep "$b" "$LSD" 2> /dev/null | grep -qv '^#' || continue
		for c in $CLASSES; do grep -q "$c" "$j" 2> /dev/null && { echo "$b"; return 0; }; done
	done
	return 1
}
check() {
	for f in backup reboot flash; do [ ! -f "$T/net/rcc/dev/shmem/$f.mib" ] || die "M.I.B. is busy ($f), try again later"; done
	[ -f "$LSD" ] || die "$LSD not found"
	[ "$(starts "$LSD")" = 1 ] || die "lsd.sh looks unknown, nothing was changed"
}

install() {
	check
	id=$(firmware)
	[ "$id" = "$FIRMWARE" ] || die "this is not K3663 (MU1425), firmware id ${id:-unknown}. Nothing was changed"
	want=$(cat "$HERE/$NAME.jar.sha1" 2> /dev/null)
	[ -n "$want" ] && [ "$(sha "$HERE/$NAME.jar")" = "$want" ] || die "$NAME.jar on the card is damaged, copy the folder again. Nothing was changed"
	other=$(conflict) && die "$other uses the same firmware classes, both cannot work together. Nothing was changed"
	rw
	[ -f "$DATA/lsd.sh.before" ] || cp "$LSD" "$DATA/lsd.sh.before" 2> /dev/null || die "no room for a copy of lsd.sh. Nothing was changed"
	[ -d "$JARS" ] || mmx mkdir -p "$JARS"
	# first the jar, then the line that loads it
	mmx cp "$HERE/$NAME.jar" "$JAR.new" && [ "$(sha "$JAR.new")" = "$want" ] || die "could not copy the jar, is the unit full? Nothing was changed"
	sync
	mmx mv -f "$JAR.new" "$JAR" || die "could not put the jar in place"
	rewrite add || die "could not change lsd.sh, it is as it was"
	ro
	say "OK: Enhanced Status Bar installed. Restart the MMI. Setup MMI, Advanced settings"
}
uninstall() {
	check
	rw
	# first the line that loads the jar, then the jar
	if grep -q "$MARK" "$LSD"; then rewrite remove || die "could not change lsd.sh, it is as it was"; fi
	mmx rm -f "$JAR" "$JAR.new"
	[ ! -f "$JAR" ] || die "could not remove $JAR, it is not loaded any more"
	rm -f "$DATA/settings.conf" "$DATA/lsd.sh.before"
	ro
	say "OK: Enhanced Status Bar removed. Restart the MMI"
}
status() {
	id=$(firmware)
	[ "$id" = "$FIRMWARE" ] && say "firmware: K3663" || say "firmware: NOT K3663 (id ${id:-unknown})"
	grep -q "$MARK" "$LSD" 2> /dev/null && say "lsd.sh: loads the module" || say "lsd.sh: does not load the module"
	if [ ! -f "$JAR" ]; then say "jar: not installed"
	elif [ "$(sha "$JAR")" = "$(cat "$HERE/$NAME.jar.sha1" 2> /dev/null)" ]; then say "jar: the same as on the card"
	else say "jar: another version than on the card"; fi
	other=$(conflict) && say "conflict: $other"
	for p in car Env; do say "RCC $p: $(sha "$T/net/rcc/bin/$p")"; done
	f=$T/net/mmx/fs/tmpfs/enhanced-status-bar.txt
	[ ! -f "$f" ] || say "reader: $(cat "$f")"
}

mkdir -p "$DATA" 2> /dev/null
[ -d "$DATA" ] || { echo "FAILED: /mnt/persist is not writable"; exit 1; }
say "== $1"
case "$1" in
	install) install ;;
	uninstall) uninstall ;;
	status) status ;;
	*) say "usage: install.sh install | uninstall | status"; exit 2 ;;
esac
