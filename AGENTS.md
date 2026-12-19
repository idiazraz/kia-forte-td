# AI Assistant Guide (`AGENTS.md`)

Use this file as the ground-truth index when helping a Kia Forte / Cerato (TD) owner with wiring or retrofits from this repository.

## Target Vehicle

- **Car:** 2011 Kia Forte / Cerato (TD), Malaysian spec (1.6L Gamma 6-speed AT and 2.0L Theta II notes)
- **Driver Airbag Squib (`M62`):** Single-stage 2-pin connector

## Repository Map & Verification Status

| Path | Status | What it contains |
| :--- | :--- | :--- |
| `docs/mods/steering_wheel_optima_tf.md` | Verified on car & OEM wiring diagrams | Kia Optima / K5 (TF) steering wheel & paddle shifter retrofit, 12-pin `AMP_025_12F_W` clock spring pinout (`M02-R` vs `M01-R`), Option A (car harness) & Option B (wheel harness) |
| `docs/service_specs.md` | From Kia service/owner's manuals (US/export) | Torques, tyre pressures, fluids, capacities; 2.0L figures, 1.6L gaps marked |
| `docs/fuses.md` | From Kia 2011 TD wiring diagram | Dash, engine room and EMS fuse tables, G4FC vs G4KD |
| `docs/pinouts/audio_and_obd.md` | From Kia 2011 TD wiring diagram | Factory audio connectors `M54-A/B/C1/C2`, OBD `M10` with SAE mapping |
| `docs/factory_manuals.md` | Index | Where to get official Kia manuals and wiring diagrams, what each covers, gaps (no 1.6L Gamma engine manual) |
| `docs/diy_ecu_remapping_guide.md` | Reference workflow | 1.6L Gamma (Bosch M7.9.8 / ME17.9.11/12) read/edit/flash workflow; no tune binaries included |
| `docs/projects_roadmap.md` | Unbuilt concepts | Ideas for future CAN-bus gauges, shift lights, button hijacking, ambient lighting |

## Hard Rules for AI Assistants

1. **Never invent wiring or CAN data.** Do not guess pin numbers, wire colors, connector IDs, resistor values, or CAN IDs that are not written in this repo. If the user has a different model year, engine, or market (for example, US dual-stage airbags vs Malaysian single-stage `M62`), tell them to verify against their own factory wiring diagram first.
2. **Airbag & clock spring safety.** Always remind the user to disconnect the battery negative terminal and wait 10 to 15 minutes before unplugging any SRS airbag connector. Always warn about the duplicate wire colors on Forte `M02-R`: two Green (`0.3G`) wires (Pin 4 Audio SWC Signal and Pin 7 Paddle DOWN) and two Black (`0.3B`) wires (Pin 5 Audio SWC Ground and Pin 8 Paddle Ground).
3. **Distinguish tested work from ideas.** Clearly state when something comes from `docs/projects_roadmap.md` or `docs/diy_ecu_remapping_guide.md` rather than tested hardware in this repo.
