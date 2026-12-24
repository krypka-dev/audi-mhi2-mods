# Notice

Copyright (c) 2026 Krypka. Free software under the GNU General Public License, version 3 ([LICENSE](LICENSE)), without any warranty.

## Taken from or based on other projects

| Where | Source |
| --- | --- |
| `*/sdcard/install.sh`: loading a jar from a marked block in `lsd.sh`, telling the firmware by the first bytes of `lsd.jxe`, the repeat on the MMX | [MIB2-Patcher](https://github.com/tfourj/MIB2-Patcher), Copyright (c) 2026 TfourJ, GPL-3.0 |
| The two `Activator` classes: the idea of a screen factory that extends the firmware's | the same |
| `CarDataReader`: layout of the fuel signal | `vw_mlb.dbc` of [opendbc](https://github.com/commaai/opendbc) |

## Not covered by the license

The classes named `de.audi.tghu.*.hmi.Activator` stand in for firmware classes of the same name and follow their structure; the firmware
belongs to its owners (Audi, Harman, e.solutions). No firmware file is part of this repository. Audi is a trademark of AUDI AG; this project
is not connected with it.
