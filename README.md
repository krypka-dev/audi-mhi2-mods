# Audi MHI2 Mods

**New features for the factory Audi MMI.**

Analog VU meters, a 31-band spectrum analyzer and a cassette deck on the Media screen. Battery voltage and remaining fuel next to the clock. Everything runs on the original head unit, with the original display and controls. No extra hardware.

Developed and used daily on my own Audi A7 C7.5.

**[Download](../../releases) · [Install](#install) · [Compatibility](#compatibility) · [Feedback](#feedback)**

![License](https://img.shields.io/github/license/krypka-dev/audi-mhi2-mods)
![Firmware](https://img.shields.io/badge/firmware-K3663-blue)
![Status](https://img.shields.io/badge/status-public%20beta-orange)

---

## Media Visualizers

A new **Visualization** key on the Media player screen opens the visualizers. Turn the MMI knob to switch between them.

### Analog VU Meters

Two needles, one for the left and one for the right channel, in the style of vintage hi-fi.

<img src="docs/media/render-vu-meters.gif" alt="Analog VU Meters" width="100%">

### Spectrum Analyzer and Retro Cassette

<table>
  <tr>
    <th width="50%">Spectrum Analyzer</th>
    <th width="50%">Retro Cassette</th>
  </tr>
  <tr>
    <td><img src="docs/media/render-spectrum.gif" alt="Spectrum Analyzer" width="100%"></td>
    <td><img src="docs/media/render-retro-cassette.gif" alt="Retro Cassette" width="100%"></td>
  </tr>
  <tr>
    <td valign="top">31 bands in real time, with peak hold.</td>
    <td valign="top">The reels turn while the track plays, and the tape winds from one reel to the other.</td>
  </tr>
</table>

The needles and the spectrum follow the music with **Bluetooth audio**. Other sources are not verified yet. The cassette needs only the track time.

The clips above are UI renders, made from the same sprites and motion rules as the mod.

<details>
<summary>Real footage from the car</summary>

<table>
  <tr>
    <th width="33%">VU Meters</th>
    <th width="33%">Spectrum</th>
    <th width="33%">Cassette</th>
  </tr>
  <tr>
    <td><img src="docs/media/vu-meters.gif" alt="VU meters in the car" width="100%"></td>
    <td><img src="docs/media/spectrum.gif" alt="Spectrum analyzer in the car" width="100%"></td>
    <td><img src="docs/media/retro-cassette.gif" alt="Cassette in the car" width="100%"></td>
  </tr>
</table>

</details>

## Enhanced Status Bar

Battery voltage and remaining fuel in litres, in the stock status line next to the clock. The value changes colour when it gets low.

![Status bar colours](docs/media/status-bar-colors.png)

| | White | Yellow | Red |
| --- | ---: | ---: | ---: |
| Voltage | above 12.2 V | 12.0 – 12.2 V | below 12.0 V |
| Fuel | above 20 L | 10 – 20 L | below 10 L |

Each value has its own switch in **Setup MMI → Advanced settings**:

![Settings in the emulator](docs/media/status-bar-settings-emulator.gif)

The settings clip and the colour samples are captures from the [qemu-mhi2 emulator](https://github.com/krypka-dev/qemu-mhi2).

---

## Compatibility

| | |
| --- | --- |
| Car | Audi A6 / A7 C7.5 with MIB2 High |
| Firmware | `MHI2_ER_AU57x_K3663` (MU1425) |
| Needed | SD card with [M.I.B. (More Incredible Bash)](https://github.com/Mr-MIBonk/M.I.B._More-Incredible-Bash) |

**How to check your firmware:** open **Setup MMI → Version information** and look at the software version. It must read `MHI2_ER_AU57x_K3663`.

The installer checks the firmware by itself and changes nothing on any other version. Have another version and want these mods? Tell me in [Discussions](../../discussions).

## Install

1. **Make an M.I.B. backup first.** This is a beta and it changes a start script of the unit.
2. Download a package from [Releases](../../releases) and check it against `SHA256SUMS`.
3. Unpack it to the root of the M.I.B. SD card. You get the folders `audi-mhi2-mods` and `mod`. Both mods can sit on the card together.
4. In the car, run the script from the M.I.B. menu:
   - newer M.I.B.: `=>M.I.B.<=` → `advanced_settings` → `run_custom_script` → "Run /mod/custom.sh from m.i.b. SD"
   - M.I.B. 3.6.0 to early 3.7.2: `=>M.I.B.<=` → `advanced_settings` → `run_individual_script` → "Run individual script"
5. Wait for `OK: ... installed`, then restart the MMI.

### Switch a mod off without uninstalling

If anything looks wrong, you do not need a computer. Put an empty file in the root of an SD card or USB stick and restart the MMI with it inserted:

| File | Effect |
| --- | --- |
| `media-visualizers.disable` | starts without Media Visualizers |
| `enhanced-status-bar.disable` | starts without Enhanced Status Bar |
| `audi-mhi2-mods.disable` | starts without both |

### Check or uninstall

Open `mod/custom.sh` and `mod/command.sh` on the card (the same script under two names), set `ACTION=status` or `ACTION=uninstall` in both, and run it the same way.

The script acts on **every mod folder on the card**. To remove only one mod, leave only its folder in `audi-mhi2-mods` on the card before you run it.

### What the installer changes

- one `.jar` in `/mnt/app/eso/hmi/lsd/jars`,
- one marked block in `lsd.sh` that loads it (other mods in `lsd.sh` stay as they are),
- one folder in `/mnt/persist` for settings and the install log.

No firmware file is replaced. The installer stops without changing anything if the firmware is not K3663, if the package is damaged, or if another mod already uses the same firmware classes.

### Known limits

- Enhanced Status Bar and [MIB2-Patcher](https://github.com/tfourj/MIB2-Patcher) stand in for the same firmware classes, so they cannot work together. The installer detects this and stops.
- On another firmware or unit variant the status bar shows dashes instead of values.

## Build from source

```sh
bash build.sh enhanced-status-bar /path/to/lsd.jar
bash build.sh media-visualizers   /path/to/lsd.jar
```

`lsd.jar` is the class archive of your own unit's `lsd.jxe` (K3663), unpacked with `jxe2jar`. It is not part of this repository. You need JDK 17 or newer and Python 3. The first build downloads the ASM library from Maven Central. The result is `out/sdcard`.

## Feedback

Tried it? Tell me how it went in [Discussions](../../discussions), also when everything simply worked. For a bug, please open an [issue](../../issues) with the output of `ACTION=status` and a photo of the screen. I am happy to fix what you find.

## About the project

I started this while exploring what the original infotainment system of my Audi A7 can still do, ten years after it left the factory. The goal is to add to the hardware that is already in the car and keep the original design and controls.

The mods are developed on an MMI emulator and run in my own car.

### Related projects

| Project | Status |
| --- | --- |
| [qemu-mhi2](https://github.com/krypka-dev/qemu-mhi2), the MMI emulator with K3663 support | Available |
| Media Visualizers | Public beta |
| Enhanced Status Bar | Public beta |
| Native wireless CarPlay, no dongle | Running in my car, not released |
| CarPlay map on the instrument cluster | Running in my car, not released |
| Sport display with a 3D view of the car | In development |

Unreleased work is listed as a progress note. No release dates are set.

## Credits

- [MIB2-Patcher](https://github.com/tfourj/MIB2-Patcher) by TfourJ: the way a jar is loaded from `lsd.sh` and the screen-factory approach.
- [opendbc](https://github.com/commaai/opendbc): layout of the fuel signal.
- [M.I.B.](https://github.com/Mr-MIBonk/M.I.B._More-Incredible-Bash): the toolbox the installer runs from.
- [qemu-mhi2](https://github.com/iscle/qemu-mhi2) by iscle: the emulator this work is developed on.

Details are in [NOTICE.md](NOTICE.md).

## Using this work

If you use or share parts of this project, please say where they came from and link back to this repository. If you install it for customers, tell them who made it. This is a request and does not change the license below.

## License

GPL-3.0, see [LICENSE](LICENSE). No warranty: you change your own head unit at your own risk.

No firmware file is part of this repository. Audi is a trademark of AUDI AG. This project is not connected with AUDI AG.
