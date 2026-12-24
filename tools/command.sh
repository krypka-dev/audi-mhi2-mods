#!/bin/sh
# Runs from M.I.B. as its individual user script: this file is mod/command.sh on the M.I.B. SD card.
# It runs the installer of every module in the folder audi-mhi2-mods of the card.
# ACTION: install | uninstall | status
ACTION=install

BY_GEM=
[ -n "$VOLUME" ] || { VOLUME=/net/mmx/fs/sda0; BY_GEM=1; }
FOUND=
for s in "$VOLUME"/audi-mhi2-mods/*/install.sh; do
	[ -f "$s" ] || continue
	FOUND=1
	/bin/sh "$s" "$ACTION" < /dev/null
done
[ -n "$FOUND" ] || echo "no module in $VOLUME/audi-mhi2-mods, copy the folder to the root of the SD card"
# GEM closes the output when the script ends
[ -z "$BY_GEM" ] || sleep 10
