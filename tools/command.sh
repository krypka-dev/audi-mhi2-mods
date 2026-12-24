#!/bin/sh
# Runs from M.I.B. as the user's own script. On the SD card it lies twice, because M.I.B. renamed that file in July 2024:
#   mod/custom.sh    newer M.I.B.: =>M.I.B.<= / advanced_settings / run_custom_script / "Run /mod/custom.sh from m.i.b. SD"
#   mod/command.sh   M.I.B. 3.6.0 to early 3.7.2: =>M.I.B.<= / advanced_settings / run_individual_script / "Run individual script"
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
