# Audi MHI2 Mods

Small, factory-looking additions for the Audi MMI (MIB2 High) of the A6 / A7 C7.5.
No extra hardware, no replaced head unit: each mod is one file that the stock interface loads at start, and it can be removed again.

**Firmware:** `MHI2_ER_AU57x_K3663` (MU1425) only. The installer checks this and changes nothing on any other version.

**Status:** `0.1.0-beta`, the first public build. Both mods run in my own A7. Feedback and bug reports are very welcome, see [Feedback](#feedback).

| Mod | What it adds |
| --- | --- |
| [Media Visualizers](#media-visualizers) | VU meters, a spectrum analyzer and a cassette on the Media screen |
| [Enhanced Status Bar](#enhanced-status-bar) | Battery voltage and fuel in litres next to the clock |

---

## Media Visualizers

A new **Visualization** key on the Media player screen opens three pictures. Turn the MMI knob to switch between them.

| VU meter | Spectrum | Cassette |
| --- | --- | --- |
| ![VU meters in the car](docs/media/vu-meters.gif) | ![Spectrum analyzer in the car](docs/media/spectrum.gif) | ![Cassette in the car](docs/media/retro-cassette.gif) |
| ![VU meters, UI render](docs/media/render-vu-meters.gif) | ![Spectrum, UI render](docs/media/render-spectrum.gif) | ![Cassette, UI render](docs/media/render-retro-cassette.gif) |

Top row: filmed in the car. Bottom row: UI renders made from the same sprites and motion rules as the mod (track text and fonts differ from the car).

- **VU meter:** two analog needles, left and right channel.
- **Spectrum:** 31 bands with peak hold.
- **Cassette:** the reels turn while the track plays, and the tape moves from one reel to the other with the track position.
- The needles and the spectrum follow the music with **Bluetooth audio**. Other sources are not verified yet. The cassette needs only the track time.

## Enhanced Status Bar

Battery voltage and remaining fuel in litres, in the stock status line next to the clock.

![Status bar colours](docs/media/status-bar-colors.png)

| | White | Yellow | Red |
| --- | --- | --- | --- |
| Voltage | above 12.2 V | 12.2 V and below | below 12.0 V |
| Fuel | above 20 L | 20 L and below | below 10 L |

Each value has its own switch in **Setup MMI → Advanced settings**:

![Settings in the emulator](docs/media/status-bar-settings-emulator.gif)

The settings clip and the colour samples are captures from the [qemu-mhi2 emulator](https://github.com/krypka-dev/qemu-mhi2).

---

## Install

You need an SD card with [M.I.B. (More Incredible Bash)](https://github.com/Mr-MIBonk/M.I.B._More-Incredible-Bash) and a unit on K3663.

1. **Make an M.I.B. backup first.** This is a beta and it changes a start script of the unit.
2. Download a package from [Releases](../../releases) and check it against `SHA256SUMS`.
3. Unpack it to the root of the M.I.B. SD card. You get the folders `audi-mhi2-mods` and `mod`. Both mods can sit on the card together.
4. In the car, run the script from the M.I.B. menu:
   - newer M.I.B.: `=>M.I.B.<=` → `advanced_settings` → `run_custom_script` → "Run /mod/custom.sh from m.i.b. SD"
   - M.I.B. 3.6.0 to early 3.7.2: `=>M.I.B.<=` → `advanced_settings` → `run_individual_script` → "Run individual script"
5. Wait for `OK: ... installed`, then restart the MMI.

To check or remove a mod, open `mod/custom.sh` and `mod/command.sh` on the card (the same script under two names), set `ACTION=status` or `ACTION=uninstall` in both, and run it the same way.

### What the installer changes

- one `.jar` in `/mnt/app/eso/hmi/lsd/jars`,
- one marked block in `lsd.sh` that loads it (other mods in `lsd.sh` stay as they are),
- one folder in `/mnt/persist` for settings and the install log.

No firmware file is replaced. The installer stops without changing anything if the firmware is not K3663, if the package is damaged, or if another mod already uses the same firmware classes.

### Switch a mod off without uninstalling

Put an empty file in the root of an SD card or USB stick and restart the MMI with it inserted:

| File | Effect |
| --- | --- |
| `media-visualizers.disable` | starts without Media Visualizers |
| `enhanced-status-bar.disable` | starts without Enhanced Status Bar |
| `audi-mhi2-mods.disable` | starts without both |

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

Tried it? Please open an [issue](../../issues) and tell me how it went, also when everything simply worked. For a bug, add the output of `ACTION=status` and a photo of the screen. I am happy to fix what you find.

Ideas for the next mods are welcome too.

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
