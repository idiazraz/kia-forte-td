# Kia Forte / Cerato (TD)

Verified wiring pinouts, retrofit guides, custom Android head unit software, and tuning scripts for the 2011 Kia Forte (TD), structured so owners can also use AI coding assistants safely on their own car.

| Front Three-Quarter | Rear Three-Quarter |
| :---: | :---: |
| ![2011 Kia Forte TD front three-quarter render](assets/forte-render/forte_front34.png) | ![2011 Kia Forte TD rear three-quarter render](assets/forte-render/forte_hero.png) |

*Custom 3D renders of the car.*

## Factory Specifications (Malaysia)

Sold by Naza Kia as the Naza Forte, assembled locally. Launched November 2009 with a 4-speed automatic; updated March 2011 with a 6-speed automatic with Shiftronic and paddle shifters (SX), LED mirror indicators and a new grille. Figures are stock, as published at launch.

### Variants and prices (OTR Peninsular, with insurance)

| Variant | 2009 launch (4AT) | March 2011 update (6AT) |
| :--- | :--- | :--- |
| Forte 1.6 EX | RM75,800 | RM78,800 |
| Forte 1.6 SX | RM81,800 | RM85,800 |
| Forte 2.0 SX | RM93,800 | RM97,800 |
| Forte Koup 2.0 (2-door) | not offered | RM115,800 |

### Powertrain

| Item | 1.6 (EX / SX) | 2.0 (SX / Koup) |
| :--- | :--- | :--- |
| Engine | Gamma `G4FC`, 1,591 cc DOHC CVVT inline-4 | Theta II `G4KD`, 1,998 cc DOHC CVVT inline-4 |
| Power | 126 PS @ 6,300 rpm (2009 launch); 122 hp @ 6,200 rpm (2011 launch) | 156 PS @ 6,200 rpm |
| Torque | 157 Nm @ 4,200 rpm (2009); 156 Nm @ 4,200 rpm (2011) | 194 Nm @ 4,300 rpm (2009 sources say 194.2 Nm @ 4,200 rpm) |
| Gearbox | 2009: 4-speed auto. 2011: 6-speed auto with Shiftronic | same as 1.6 |
| 0–100 km/h | not published for the 6AT | 10.5 s (Koup, 6AT) |
| Steering | Hydraulic power steering | 2.0 SX: electric (MDPS). Koup: not published |

The 1.6 output figures differ between the 2009 and 2011 launch reports; Naza stated the engines were unchanged in 2011.

### Equipment by variant

| Item | 1.6 EX | 1.6 SX | 2.0 SX | Koup 2.0 |
| :--- | :--- | :--- | :--- | :--- |
| Wheels / tyres | 2009: 15" steel. 2011: 16" alloy, 205/55R16 | 17" alloy, 215/45R17 | 17" alloy, 215/45R17 | 17" alloy, 215/45R17 |
| Airbags | 2 (front) | 2 (front) | 6 (front, side, curtain) | not published |
| Brakes / stability | ABS | ABS + ESC (EBD, BAS, TCS) | ABS + ESC | ESP |
| Smart key + push start | not published | Yes | Yes | Yes |
| Climate control | not published | Full auto | Full auto | Full auto |
| Rear parking sensors | not published | Yes | Yes | not published |
| Paddle shifters (2011+) | No | Yes | Yes | Yes |
| Bluetooth (2011+) | No | Yes | Yes | Yes |
| Reverse camera, power-fold mirrors (2011+) | No | Yes | Yes | not published |
| Sunroof | not published | not published | not published | Yes |

"No" means the 2011 launch report lists the feature as SX-only. Cells marked "not published" were not in any launch report found.

### Dimensions and capacities (Forte TD owner's manual)

| Item | Sedan (4-door) | Koup (2-door) |
| :--- | :--- | :--- |
| Length × width × height | 4,530 × 1,775 × 1,460 mm | 4,480 × 1,765 × 1,400 mm |
| Wheelbase | 2,650 mm | 2,650 mm |
| Fuel tank | 52 L | 52 L |
| Wheel nut torque | 88–107 Nm | 88–107 Nm |
| Automatic transaxle fluid | SP-III | SP-III |

Dimensions and capacities come from the 2010 Forte owner's manual (export market). Malaysian cars share the body, but kerb weight was not published in the Malaysian launch material, so it is left out.

**Sources:** [paultan.org, Nov 2009 launch](https://paultan.org/2009/11/25/kia-forte-officially-launched-at-the-pavilion-kl/), [paultan.org, Nov 2009 review](https://paultan.org/2009/11/25/kia-forte-here-in-malaysia-amazing-value-for-money/), [MyCen, Naza press release](https://www.mycen.com.my/buzz/251109_new_naza_kia_forte.html), [paultan.org, Mar 2011 6-speed and Koup launch](https://paultan.org/2011/03/03/kia-forte-koup-launched-rm115k-updated-forte-sedan-also-officially-introduced/), [Autoworld, Mar 2011](http://autoworld.com.my/news/2011/03/03/Naza-Kia-officially-launches-Forte-6-Speed-and-Forte-Koup/), [paultan.org, Koup review](https://paultan.org/2012/04/08/kia-forte-koup-full-test-drive-review/), [auto-data.net, Forte TD 2.0 (engine code)](https://www.auto-data.net/en/kia-forte-i-td-2.0-156hp-automatic-4-speed-49978).

### This car

2011 Forte 1.6, 6-speed automatic. Changes from stock are listed under Verified Modifications below.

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
