# Chassis Grounds, Lighting & Body Retrofit Pinouts (Forte / Cerato TD, 2011)

Source: Kia Cerato (TD) 2011 wiring diagram (`SD130-1..6`, `SD813-1`, `SD878-1`, `SD926-1`, `SD927-1`, `SD941-1`, `SD968-1`).

---

## Chassis Ground Points (`SD130-1..6`)

| Ground ID | Harness / Zone | Key Circuits Grounded Here |
| :--- | :--- | :--- |
| **`GM11` / `GM21`** | Main Dash (LH / RH) via `JM04` | Instrument Cluster (`M01-A2` 9,10, `M01-B1` 4), OBD-II `M10` (4,5), BCM (`M04-A` 26, `M04-D` 13), PDM (`M12-A` 1,2), Steering Angle (`M30` 1), Clock (`M58` 1), Sport Mode (`M28` 9), Clock Spring (`M02-R` 8), Power Outlets / Cigarette Lighter, ICM Door Lock/Unlock relays (`M08-B` 14), Stop Lamp Relay (`M65` 4), Sunroof / Map / Room / Vanity lamps (`JR01`) |
| **`GM41` / `GM51` / `GM61`** | Main Dash (Center / Audio / SRS) | Audio head unit (`M54-A` 8 `0.85B` on `GM51`), SRS Control Module (`M61-A` 6,23 on `GM61`) |
| **`GE11` / `GE12` / `GE13`** | Engine Bay / Front End | Headlamps, Horn (`E15` on `GE12`), Front Fog Lamps, Cooling Fan |
| **`GF11` / `GF21`** | Floor (Driver / Passenger A-pillar) | Power Windows, Door Lock Switch (`JD01`), Outside Mirror Folding (`D11` 10 via `JD01`) |
| **`GF31` / `GF41` / `GF51` / `GF61` / `GF71`** | Floor / Rear / Trunk | Rear Combination Lamps, Back-Up Lamps (`JF02` → `GF51` on 4DR), Fuel Pump, Rear Defogger, Trunk Opener |
| **`GGG11`–`GGG16`** | Control Harness (1.6L `G4FC`) | ECM (`CGG-K`), TCM (`CGGAT` on `GGG12`), Ignition Coils, Sensors (`GGG15` shared w/ Multipurpose Check `CGG45`) |
| **`GHG11`–`GHG16`** | Control Harness (2.0L `G4KD`) | ECM (`CHG-K`), TCM (`CHGAT` on `GHG12`), Ignition Coils, Sensors (`GHG15`) |

---

## Common DIY & Retrofit Tap Points

### 1. Reverse / Back-Up Lamp Trigger (`SD926-1`) — Reverse Camera / Mirror

| Item | Details |
| :--- | :--- |
| **Fuse** | E/R Box `B/UP LP 10A` (A/T) or `SNSR 3 10A` (`0.85R` / `0.5R` via `EC11` 33 / 29) |
| **Switch** | `CGG54` / `CHG54` (M/T) or `CGG01` / `CHG01` Transaxle Range Switch (A/T) |
| **I/P Junction Box Output (4DR/2DR)** | `I/P-D` pin `13` (`0.3Br/O` → LH `F08` pin `2`) & `I/P-F` pin `14` (`0.3Br` → RH `F09` pin `2`) |
| **I/P Junction Box Output (5DR)** | `I/P-D` pin `15` (`0.5Br/O` via `FR11`/`RR11` 17 → `R28` 2) & `I/P-F` pin `14` (`0.5Br` → `R29` 2) |
| **Cabin Reverse Tap (ECM / Auto Mirror)** | `I/P-D` pin `16` (`0.3Gr` via `MR11`/`MR21` 2 → Electrochromic Mirror `R01` 9); `I/P-F` pin `14` (`0.3Br` → Rear Parking Assist `F22` 10) |
| **Rear Lamp Ground** | `JF02` pin `4` → `1` (`0.5B` → `GF51` on 4DR, `GR11` on 5DR) |

### 2. Dash Illumination (`SD941-1`)

| Item | Connector | Pin | Wire | Notes |
| :--- | :--- | :---: | :---: | :--- |
| **Tail Lamp Relay → Cluster / Switches** | `I/P-F` / `I/P-C` | `22` / `1` | `0.3P` / `0.5P` | Feeds `JM01` (`0.3P`/`0.5L` to Cigarette Lighter `M78` 1, ATM Lever `M80` 2, Seat Warmers, Clock Spring `M02-R` 3) |
| **Rheostat (Dimmer `M27`)** | `M27` | `3` (`ILL+` `0.3P`), `5` (`ILL-` `0.3Gr`), `2` (`GND` `0.3B`) | — | Outputs dimmed `ILL-` (`0.3B/O`) via `JM03` pin `17` to Audio `M54-C1` 4, Clock `M58` 10, Auto A/C `M05-A` 7 |
| **Clock Spring Illumination** | `M02-R` | `3` (`ILL+` `0.3P`), `2` (`ILL-` `0.3Gr`) | — | Backlights steering wheel buttons |

### 3. Stop Lamp Switch (`SD927-1`)

- **Switch (`CGG53` / `CHG53`):**
  - Pin `2` (`0.85R` ← `I/P-B` 15 `STOP LP 15A` via `MC12` 35) → Pin `1` (`0.85P` → Stop Lamp Relay `M65` 2, `0.85W` to Stop Lamps, `0.5G` via `MC22` 22 to ECM/TCM/ABS, `0.5W` via `MF22` 8 to Smart Key `F25-A` 24).
  - Pin `3` (`0.5W` ← `SNSR 3 10A` via `EC11` 29/28) → Pin `4` (`0.5Gr` via `MC12` 26 → BCM `M04-C` 12 `0.5L/O` & ECM/TCM Brake Test Switch).

### 4. Horn (`SD968-1`)

- **E/R Box `HORN 10A`** → **Horn Relay (`E25`)** → Pin `3` (`0.3G/O` → `EM11` 8 → `0.3R` → Clock Spring `M02-R` pin `6` → Steering wheel horn switch to chassis ground). Also spliced (`0.3G/O`) to BCM `M04-D` pin `1` (Horn Relay Control for alarm/lock chirp).

### 5. Power Door Locks (`SD813-1`) & Outside Mirror Folding (`SD878-1`)

- **Door Lock / Unlock (`ICM Relay Box M08-B`, `DR LOCK 20A` `I/P-A` 6):**
  - BCM `M04-D` pin `15` (`0.3Y/O` Lock Relay Control) & pin `5` (`0.3O` Unlock Relay Control) → `M08-B` pins `11` & `10`.
  - Driver door lock switch (`D01`/`D12`) → `FD11` `4`/`34` → `MF12` `25`/`39` → BCM `M04-A` pin `4` (`0.3G` Lock) & pin `17` (`0.3Y` Unlock).
  - Door lock actuators driven from `M08-B` pins `5`/`16` (`0.85Gr`/`0.85Gr/O`) & `4`/`15` (`0.85G`).
- **Power-Folding Mirrors (`D11` Switch, `ROOM LP 10A` `I/P-F` 8 → `FD11` 21 → `D11` 11 `0.5R`):**
  - `D11` pin `8` (`0.5L`, Unfold) & pin `9` (`0.5O`, Fold) → Driver Mirror `D10` pins `5` / `6`, and via `FD11` (`2`/`11`) → `FD21` (`22`/`23`) → Passenger Mirror `D30` pins `5` / `6`.
  - Ground: `D11` pin `10` (`0.5B`) → `JD01` (`4`/`8`) → `FD11` `27` → `GF11` (LHD) / `GF21` (RHD).
