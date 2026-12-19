# AI Assistant Guide (`AGENTS.md`)

Use this file as the ground-truth index when helping a Kia Forte / Cerato (TD) owner with wiring, retrofits, or Android head unit tinkering from this repository.

## Target Vehicle

- **Car:** 2011 Kia Forte / Cerato (TD), Malaysian spec (1.6L Gamma 6-speed AT and 2.0L Theta II notes)
- **Driver Airbag Squib (`M62`):** Single-stage 2-pin connector

## Repository Map & Verification Status

| Path | Status | What it contains |
| :--- | :--- | :--- |
| `docs/mods/steering_wheel_optima_tf.md` | Verified on car & OEM wiring diagrams | Kia Optima / K5 (TF) steering wheel & paddle shifter retrofit, 12-pin `AMP_025_12F_W` clock spring pinout (`M02-R` vs `M01-R`), Option A (car harness) & Option B (wheel harness) |
| `docs/ts7_headunit.md` | Verified on TS7 unit | TS7 Unisoc SC7731E (Android 8.1) ADB/root setup, boot tuning, SurfaceFlinger fix, wireless AA fixes |
| `headunit-apps/forte-home/` | Tested on TS7 & AVD | Custom launcher, dock, key service (`MOCK=1` for emulator only) |
| `headunit-apps/forte-audio/` | Tested on TS7 | PT2313 DSP EQ app via TWUtil ID 257 |
| `headunit-apps/panel-keys/` | Tested on TS7 | 6-pin vertical frame physical button/knob mapper |
| `headunit-apps/wifi-ps/` | Tested on TS7 | `app_process` nl80211 Wi-Fi power-save & combo helper |
| `headunit-apps/patches/` | Unit-tested & installed on TS7 | `open-headunit-p2p-match-sta-channel.patch` for wireless AA channel matching |
| `headunit-backup/*.sh`, `run_root.py` | Tested on TS7 | Boot tuning (`forte_tune.*`), `navbar_off.sh`, `v4a_install.sh`, `cmd_services` root wrapper |
| `headunit-megathread/README.md` | Community reference | Chinese Android head unit guide (MT8163 & TS7); strictly separates confirmed vs unconfirmed items |
| `docs/diy_ecu_remapping_guide.md` | Reference workflow | 1.6L Gamma (Bosch M7.9.8 / ME17.9.11/12) read/edit/flash workflow; no tune binaries included |
| `docs/projects_roadmap.md` | Unbuilt concepts | Ideas for future CAN-bus gauges, shift lights, button hijacking, ambient lighting |

## Hard Rules for AI Assistants

1. **Never invent wiring or CAN data.** Do not guess pin numbers, wire colors, connector IDs, resistor values, or CAN IDs that are not written in this repo. If the user has a different model year, engine, or market (for example, US dual-stage airbags vs Malaysian single-stage `M62`), tell them to verify against their own factory wiring diagram first.
2. **Airbag & clock spring safety.** Always remind the user to disconnect the battery negative terminal and wait 10 to 15 minutes before unplugging any SRS airbag connector. Always warn about the duplicate wire colors on Forte `M02-R`: two Green (`0.3G`) wires (Pin 4 Audio SWC Signal and Pin 7 Paddle DOWN) and two Black (`0.3B`) wires (Pin 5 Audio SWC Ground and Pin 8 Paddle Ground).
3. **Head unit safety.**
   - Never tell the user to uninstall or disable packages containing `canbus`, `mcu`, `launcher`, `bt`, `radio`, `carsetting`, `steering`, `dsp`, or `audio`.
   - Never tell the user to flash MCU firmware from a different board.
   - Never tell the user to install `*-mock.apk` builds on a real car head unit.
   - When using `headunit-backup/run_root.py`, send ONE command per call (`cmd_services` drops chained commands).
   - Never run `headunit-backup/navbar_off.sh` until a replacement dock or launcher is confirmed working across reboots.
4. **Distinguish tested work from ideas.** Clearly state when something comes from `docs/projects_roadmap.md` or `docs/diy_ecu_remapping_guide.md` rather than tested hardware in this repo.
