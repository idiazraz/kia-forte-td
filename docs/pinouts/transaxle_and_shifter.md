# Automatic Transaxle (6AT), Shifter & Paddle Shift Pinouts (Forte / Cerato TD, 2011)

Source: Kia Cerato (TD) 2011 wiring diagram, Automatic Transaxle Control System (`SD450-1`, `SD450-2`, `SD450-5`, `SD450-6`) and Shift Lock System (`SD452-1`).

---

## Sport Mode Switch (`M28`) & Paddle Shifter (`M02-R`)

Both the console Shiftronic gate (`M28`) and the steering wheel paddles (`M02-R`) are **direct ground-switched inputs** (no resistor ladder) wired in parallel to the TCM (`CGGAT` 1.6L / `CHGAT` 2.0L) via **`MC22`** and grounded at **`JM04` → `GM21`**:

| Function | `M28` (Shifter) | `M02-R` (Clock Spring) | `MC22` Inline | `CGGAT` (1.6L TCM) | `CHGAT` (2.0L TCM) | Wire Color (Cabin → TCM) |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Select Switch (Sport gate)** | Pin `6` | — | Pin `10` | Pin `61` | Pin `38` | `0.3Br` → `0.5R` (1.6) / `0.5Br` (2.0) |
| **Up Shift (+)** | Pin `7` | Pin `1` (`0.3O`) | Pin `19` | Pin `16` | Pin `37` | `0.3O` → `0.5O` |
| **Down Shift (−)** | Pin `5` | Pin `7` (`0.3G`) | Pin `20` | Pin `17` | Pin `36` | `0.3G` → `0.5G` |
| **Ground** | Pin `9` | Pin `8` (`0.3B`) | — | — | — | `0.3B` → `JM04` pin `6` → `GM21` |

> **Paddle Shifter Retrofit Note:** Because `M02-R` pins `1`, `7`, and `8` are already spliced directly to `M28` (`7`, `5`, `9`) in the factory dash harness, adding paddles on a 2011+ 6AT car only requires re-pinning `M02-R` (see [Optima wheel retrofit](../mods/steering_wheel_optima_tf.md)).

---

## TCM Power, Ground & Transaxle Range Switch (`CGGAT` / `CHGAT`)

| Function | `CGGAT` (1.6L) | `CHGAT` (2.0L) | Fed From / Notes |
| :--- | :---: | :---: | :--- |
| **Battery Power** | Pins `1`, `2` (`1.25P`, `1.25R/B`) | Pins `49`, `50` (`0.85R`) | E/R Box `ECU 1 15A` (`E/R-CGG2` / `E/R-CHG2` pin `20`) |
| **Ground** | Pins `4`, `5` (`1.25B`) | Pins `34`, `35` (`0.85B`) | `GGG12` (1.6L) / `GHG12` (2.0L) |
| **C-CAN High / Low** | Pins `87` / `65` (`0.5B` / `0.5W`) | Uses `CHG-K` ECM | `SD200-3` / `JM02` |
| **Range Switch S2 / S1 / S3 / S4** | `13` / `23` / `21` / `22` | `25` / `40` / `26` / `27` | `CGG01` / `CHG01` pins `4, 8, 7, 9`; `P/N` start switch on `3, 1` (`SNSR 3 10A`) |

---

## ATM Lever Illumination (`M80`) & Shift Lock (`M28` / `M44`)

### ATM Lever Indicator (`M80`, `SD450-2` / `SD450-6`)

| `M80` Pin | Wire | Function |
| :---: | :--- | :--- |
| `1` | `0.3Gr` | Illumination (−) (`SD941-1`) |
| `2` | `0.3L` | Illumination (+) (`SD941-1`) |
| `3` | `0.3Y` | +12V IGN (`I/P-B` pin `21` `A/CON 10A` → `JM03` `11/14` → `MM12` `21`) |
| `4` | `0.3R/B` | `P` indicator (from Cluster `M01-A2` pin `3` & BCM `M04-C` pin `5`) |
| `5` | `0.3R` | `R` indicator (from Cluster `M01-A2` pin `4`) |
| `6` | `0.3O` | `N` indicator (from Cluster `M01-A2` pin `5` & BCM `M04-C` pin `11`) |
| `7` | `0.3W` | `D` indicator (from Cluster `M01-A1` pin `4` & BCM `M04-C` pin `10`) |
| `10` | `0.3B/W` | Ground (`MM12` `17` → `JM04` `18` → `GM21`) |

### Shift Lock & Key Interlock (`M28` & `M44`, `SD452-1`)

- **Shift Lock Solenoid (`M28`):** Pin `11` (`0.5Y/O` via `MC12` pin `35` ← `I/P-B` pin `15` `STOP LP 15A`), Pin `10` (`0.5Br` → BCM `M04-D` pin `21`).
- **Parking Position Switch (`M28`):** Pin `3` (`0.3R/B` via `MF22` pin `1` → Smart Key `F25-A` pin `15`, or `0.3G` → BCM `M04-A` pin `11`), Pin `4` (`0.3B` → `JM04` pin `6` → `GM21`).
- **Key Solenoid (`M44`, W/O Smart Key):** Pin `2` (`0.5Y` ← `I/P-B` pin `15` `STOP LP 15A`), Pin `1` (`0.5L` → BCM `M04-D` pin `9`).
