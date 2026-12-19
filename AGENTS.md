# AI Assistant Guide (`AGENTS.md`)

Use this file as the ground-truth index when helping a Kia Forte / Cerato (TD) owner with wiring, maintenance, or retrofits from this repository.

## Target Vehicle

- **Car:** 2011–2012 Kia Forte / Cerato (TD), Malaysian spec (1.6L Gamma `G4FC` 6-speed AT and 2.0L Theta II `G4KD` notes)
- **Driver Airbag Squib (`M62`):** Single-stage 2-pin connector

## Quick Lookup Routing (Where to Look First)

| If the user asks about... | Open this file |
| :--- | :--- |
| **Optima / K5 steering wheel & paddle retrofit** | `docs/mods/steering_wheel_optima_tf.md` (+ `docs/mods/Kia_Optima_K5_Steering_Wheel_Install_Guide_Forte_TD.pdf`) |
| **Torques, alignment, brakes, fluids, bulbs, maintenance** | `docs/service_specs.md` |
| **Fuses & relays (I/P dash, engine room, EMS)** | `docs/fuses.md` |
| **Head unit / speakers / steering remote / OBD-II (`M10`)** | `docs/pinouts/audio_and_obd.md` |
| **C-CAN, CAN-2, Body K-Line, Vehicle Speed (`4P Out`)** | `docs/pinouts/can_and_diagnostics.md` |
| **6AT (`CGGAT`/`CHGAT`), Shiftronic (`M28`), Paddles, Shift Lock** | `docs/pinouts/transaxle_and_shifter.md` |
| **Chassis grounds, reverse camera trigger, lighting, door locks, mirrors** | `docs/pinouts/body_lighting_and_grounds.md` |
| **Instrument cluster, MDPS/EPS, 1.6L (`CGG-K`) & 2.0L (`CHG-A`/`CHG-K`) ECM** | `docs/pinouts/cluster_and_ecu.md` |
| **Manual sources, coverage & gaps** | `docs/factory_manuals.md` |

## Kia Wire Color Code Legend

Format is `<size in mm²><Color>` or `<size><Base>/<Stripe>` (example: `0.3Gr/O` = `0.3 mm²` Gray wire with Orange stripe).

| Code | Color | Code | Color |
| :--- | :--- | :--- | :--- |
| `B` | Black | `L` | Blue |
| `W` | White | `Gr` | Gray |
| `R` | Red | `P` | Pink |
| `Y` | Yellow | `O` | Orange |
| `G` | Green | `Br` | Brown |

## Repository Map & Verification Status

| Path | Status | What it contains |
| :--- | :--- | :--- |
| `docs/mods/steering_wheel_optima_tf.md` | Verified on car & OEM wiring diagrams | Kia Optima / K5 (TF) steering wheel & paddle shifter retrofit, 12-pin `AMP_025_12F_W` clock spring pinout (`M02-R` vs `M01-R`), Option A & Option B |
| `docs/mods/Kia_Optima_K5_Steering_Wheel_Install_Guide_Forte_TD.pdf` | From 2012 Forte TD manual & OEM wiring | Print-ready 6-page A4 installation & re-pinning guide (2012 Forte TD figures + custom wiring diagrams) |
| `docs/service_specs.md` | From 2012 TD service manual & 2010 owner's manual | Torques (Torsion Beam rear, TD brakes, 6AT `SP-IV`, `PSF-4`, DAB `7.8–10.8 Nm`), alignment, bulbs, maintenance; 1.6L mechanical gaps marked |
| `docs/fuses.md` | From Kia 2011 TD wiring diagram | Dash, engine room and EMS fuse tables, `G4FC` vs `G4KD` |
| `docs/pinouts/audio_and_obd.md` | From Kia 2011 TD wiring diagram | Factory audio connectors `M54-A/B/C1/C2`, OBD `M10` with SAE mapping |
| `docs/pinouts/can_and_diagnostics.md` | From Kia 2011 TD wiring diagram | C-CAN (`JM02`, `120 Ω` in `I/P-C`), CAN-2, Body K-Line (`JM04`), `4P Out` speed signal (`JM05`) |
| `docs/pinouts/transaxle_and_shifter.md` | From Kia 2011 TD wiring diagram | 1.6L `CGGAT` & 2.0L `CHGAT` 6AT, `M28` Shiftronic & paddle wiring, `M80` lever ill., Shift Lock |
| `docs/pinouts/body_lighting_and_grounds.md` | From Kia 2011 TD wiring diagram | Chassis grounds (`SD130`), reverse lamp trigger (`SD926`), illumination, stop switch, horn, door locks, folding mirrors |
| `docs/pinouts/cluster_and_ecu.md` | From Kia 2011 TD wiring diagram | Cluster (`M01-A1/A2/B1`), MDPS (`M49`/`M49R`), 1.6L `CGG-K` & 2.0L `CHG-A`/`CHG-K` ECM terminals |
| `docs/factory_manuals.md` | Index | Official manual sources, 2009 LD vs 2012 TD warning, and coverage gaps |
| `docs/diy_ecu_remapping_guide.md` | Reference workflow | 1.6L Gamma (Bosch M7.9.8 / ME17.9.11/12) read/edit/flash workflow; no tune binaries included |
| `docs/projects_roadmap.md` | Unbuilt concepts | Ideas for future CAN-bus gauges, shift lights, button hijacking, ambient lighting |

## Hard Rules for AI Assistants

1. **Never invent wiring or CAN data.** Do not guess pin numbers, wire colors, connector IDs, resistor values, or CAN IDs that are not written in this repo. If the user has a different model year, engine, or market (for example, US dual-stage airbags vs Malaysian single-stage `M62`), tell them to verify against their own factory wiring diagram first.
2. **Airbag & clock spring safety.** Always remind the user to disconnect the battery negative terminal and wait 10 to 15 minutes before unplugging any SRS airbag connector. Always warn about the duplicate wire colors on Forte `M02-R`: two Green (`0.3G`) wires (Pin 4 Audio SWC Signal and Pin 7 Paddle DOWN) and two Black (`0.3B`) wires (Pin 5 Audio SWC Ground and Pin 8 Paddle Ground).
3. **Distinguish tested work from ideas.** Clearly state when something comes from `docs/projects_roadmap.md` or `docs/diy_ecu_remapping_guide.md` rather than tested hardware in this repo.
4. **Ignore older 2009–2010 LD-era specs.** The `2009–2010` 16-section manual archive contains previous-gen Cerato/Spectra (LD) drawings and multi-link rear suspension figures; always use the 2011–2013 TD figures in `docs/service_specs.md`.
