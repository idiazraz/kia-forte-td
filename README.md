# Kia Forte / Cerato (TD)

Verified wiring pinouts, retrofit guides, custom Android head unit software, and tuning scripts for the 2011 Kia Forte (TD), structured so owners can also use AI coding assistants safely on their own car.

| Front Three-Quarter | Rear Three-Quarter |
| :---: | :---: |
| ![2011 Kia Forte TD front three-quarter render](assets/forte-render/forte_front34.png) | ![2011 Kia Forte TD rear three-quarter render](assets/forte-render/forte_hero.png) |

*Custom 3D renders of the build. `car.png` is also bundled in `headunit-apps/forte-home/assets/` for the launcher UI.*

## Vehicle Specifications

| Item | Specification |
| :--- | :--- |
| **Model** | 2011 Kia Forte / Cerato (TD), Malaysian spec |
| **Engine** | 1.6L Gamma (`G4FC`) Dual-CVVT inline-4 *(steering wheel pinout also documents 2.0L Theta II differences)* |
| **Transmission** | 6-speed automatic with manual Sport gate (`+/-`) |
| **ECU** | Bosch M7.9.8 / ME17.9.11/12 |
| **Driver Airbag (`M62`)** | Single-stage 2-pin squib connector |
| **Clock Spring Connector** | 12-pin `AMP_025_12F_W` (car harness `M02-R`, remapped to Optima TF `M01-R`) |
| **Steering Wheel** | Retrofitted Kia Optima / K5 (TF) wheel with functional paddle shifters, audio, and Bluetooth buttons |
| **Head Unit** | TS7 (DoFun / TW, `AUTOUI-V2`) vertical "Tesla-style" Android 8.1 unit (Unisoc SC7731E `sp7731e_1h10`, 1 GB RAM, 32-bit) |
| **Audio Hardware** | PT2313 12-band DSP (TWUtil ID 257) driving a 6-speaker setup (6.5" front doors, door tweeters, rear parcel shelf) |

## Verified Modifications

### 1. Kia Optima / K5 (TF) Steering Wheel & Paddle Shifter Retrofit

- **Status:** Tested on car and verified against factory 2011 Forte TD and 2011 Optima TF wiring diagrams.
- **Guide:** [docs/mods/steering_wheel_optima_tf.md](docs/mods/steering_wheel_optima_tf.md)
- **Original Forum Thread:** [ForteForums Guide](https://www.forteforums.com/threads/guide-installing-kia-optima-steering-wheel-on-forte-lx-ex-and-enabling-paddle-shift.112364/)

Covers the full 12-pin `AMP_025_12F_W` pinout comparison (`M02-R` vs `M01-R`), Option A (re-pinning 5 wires on the car harness without pulling the steering wheel) vs Option B (re-pinning the wheel sub-harness), 2.0L cruise pin clearance notes, and duplicate Green (`0.3G`) / Black (`0.3B`) wire warnings.

### 2. TS7 Vertical Android Head Unit Overhaul

- **Status:** Tested on TS7 Unisoc SC7731E (Android 8.1).
- **Guide:** [docs/ts7_headunit.md](docs/ts7_headunit.md)

| Component | What It Does |
| :--- | :--- |
| `headunit-apps/forte-home/` | Custom car launcher, persistent dock, media controls, and key service |
| `headunit-apps/forte-audio/` | Custom 12-band EQ / DSP app talking directly to the PT2313 chip (TWUtil ID 257) |
| `headunit-apps/panel-keys/` | Maps the 6-pin vertical frame physical buttons and rotary knobs (`RX 2e 50 02 <code> 01`) |
| `headunit-apps/wifi-ps/` | `app_process` nl80211 CLI (`ps.dex`) to inspect/toggle Wi-Fi power save and channel combos without `iw` |
| `headunit-apps/patches/` | `open-headunit-p2p-match-sta-channel.patch` for [Open Headunit](https://github.com/andreknieriem/open-headunit) (AGPL-3.0) to stop 2.4 GHz Wi-Fi Direct channel hopping and audio cutouts |
| `headunit-backup/forte_tune.*` | Root boot hook raising CPU min frequency to 900 MHz, stopping the unused `z-link` daemon, and running `sm fstrim` |
| `headunit-backup/run_root.py` | ADB root wrapper for Unisoc `cmd_services` over `@cmd_skt` (one command per call) |
| `headunit-backup/navbar_off.sh`, `v4a_*.sh` | Optional stock navigation bar removal (`qemu.hw.mainkeys=1`) and ViPER4Android vendor install/remove scripts |

Key system fixes documented in [docs/ts7_headunit.md](docs/ts7_headunit.md):
- **Wireless Android Auto stability:** Disabling Bluetooth Media audio on the phone (keeping Calls enabled) stops TW BT A2DP source switching, and the Open Headunit patch pins the legacy 2.4 GHz Wi-Fi Direct group to the hotspot STA channel instead of time-slicing against channel 6.
- **SurfaceFlinger GPU load:** Hiding SystemUI's 70x70 half-transparent corner overlay via `appops` drops SurfaceFlinger load from ~25% down to ~4% while keeping the volume popup working.

## Reference Guides & Unbuilt Roadmap

These files are reference material and future ideas, separate from the tested hardware above:

- **[headunit-megathread/README.md](headunit-megathread/README.md):** Generic Chinese Android head unit reference (MT8163 and TS7), strictly separating confirmed findings from unconfirmed items.
- **[docs/diy_ecu_remapping_guide.md](docs/diy_ecu_remapping_guide.md):** Reference workflow for reading, editing, and flashing 1.6L Gamma (Bosch M7.9.8 / ME17.9.11/12) ECUs with Tactrix Openport 2.0, PCMFlash, and TunerPro. No tune binaries included.
- **[docs/projects_roadmap.md](docs/projects_roadmap.md):** Unbuilt concepts for future work (ESP32 C-CAN vent OLED gauge, progressive shift light, unused steering wheel button triggers, ambient lighting).

## Building the Head Unit Apps

All custom Android apps build directly with plain Android SDK build-tools (no Gradle required):

```bash
cd headunit-apps/forte-home
./build.sh
```

The same `./build.sh` workflow applies to `forte-audio/`, `panel-keys/`, and `wifi-ps/`. For local Android emulator testing via `headunit-apps/emu.sh`, pass `MOCK=1 ./build.sh` to bundle the `TWUtil` stand-in (`*-mock.apk`). Never install `*-mock.apk` builds on a real car head unit.

## Using This Repository with AI Assistants

Clone or load this repository into ChatGPT, Claude, Codex, Cursor, or Antigravity and point it to **[AGENTS.md](AGENTS.md)** first.

`AGENTS.md` defines the vehicle profile, maps which files are verified on hardware vs unbuilt ideas, and enforces hard safety rules so an AI assistant will not invent pinouts, wire colors, or unsafe head unit commands.

## Repository Structure

```text
.
├── AGENTS.md
├── README.md
├── assets/
│   └── forte-render/
│       ├── forte_front34.png
│       └── forte_hero.png
├── docs/
│   ├── diy_ecu_remapping_guide.md
│   ├── mods/
│   │   └── steering_wheel_optima_tf.md
│   ├── projects_roadmap.md
│   └── ts7_headunit.md
├── headunit-apps/
│   ├── emu.sh
│   ├── forte-audio/
│   ├── forte-home/
│   ├── mock/
│   ├── panel-keys/
│   ├── patches/
│   │   └── open-headunit-p2p-match-sta-channel.patch
│   └── wifi-ps/
├── headunit-backup/
│   ├── audio_effects.conf.v4a
│   ├── forte_tune.rc
│   ├── forte_tune.sh
│   ├── forte_tune_install.sh
│   ├── navbar_off.sh
│   ├── run_root.py
│   ├── v4a_install.sh
│   └── v4a_remove.sh
└── headunit-megathread/
    └── README.md
```

## Safety & Credits

- **SRS Airbag Safety:** Always disconnect the negative battery terminal and wait 10 to 15 minutes before unplugging any airbag connector. Verify model year and regional differences (such as US dual-stage airbags vs Malaysian single-stage `M62`) against your factory wiring diagram.
- **Head Unit Safety:** Back up your head unit before modifying `/vendor` or system packages, and never flash MCU firmware from a different board.
- **Credits:** The wireless Android Auto Wi-Fi Direct channel-matching patch is built against [andreknieriem/open-headunit](https://github.com/andreknieriem/open-headunit) (AGPL-3.0).
