# CAN Bus, K-Line & Vehicle Speed Signal (Forte / Cerato TD, 2011)

Source: Kia Cerato (TD) 2011 wiring diagram, Data Link Details (`SD200-1`, `SD200-2`, `SD200-3`) and Vehicle Speed System (`SD436-1`).

---

## C-CAN Bus Topology (500 kbps Powertrain Bus)

All C-CAN High (`B` Black) and C-CAN Low (`W` White) lines meet at **Joint Connector `JM02`** (dash) and pass through **`EC11`** / **`MF22`** / **`FC11`** into the engine bay. The **120 Ω terminating resistor** is inside the **I/P Junction Box (`I/P-C` pins 5 & 4)**.

| Module | Connector | C-CAN High (`B`) | C-CAN Low (`W`) | Notes |
| :--- | :--- | :---: | :---: | :--- |
| **OBD-II Data Link** | `M10` | Pin `3` (SAE `6`, `0.3B`) | Pin `11` (SAE `14`, `0.3W`) | `JM02` pins 18 / 8 |
| **I/P Junction Box (120 Ω Term)** | `I/P-C` | Pin `5` (`0.5B`) | Pin `4` (`0.5W`) | `JM02` pins 11 / 1 |
| **Instrument Cluster** | `M01-A2` | Pin `1` (`0.5B`) | Pin `2` (`0.5W`) | `JM02` pins 14 / 4 |
| **EPS / MDPS Control Module** | `M49` (LHD) / `M49R` (RHD) | Pin `6` (`0.5B`) | Pin `3` (`0.5W`) | `JM02` pins 12 / 2 |
| **SRS Control Module** | `M61-A` | Pin `10` (`0.5B`) | Pin `11` (`0.5W`) | `JM02` pins 17 / 7 |
| **Steering Angle Sensor** | `M30` | Pin `3` (`0.5B`) | Pin `4` (`0.5W`) | With ESP; `JM02` pins 15 / 5 |
| **Auto A/C Control Module** | `M05-A` | Pin `19` (`0.5B`) | Pin `20` (`0.5W`) | With Auto A/C; `JM02` pins 19 / 9 |
| **ECM (`G4FC` 1.6L)** | `CGG-K` | Pin `57` (`0.5B`) | Pin `79` (`0.5W`) | Via `EC11` 37 / 36 |
| **ECM (`G4KD` 2.0L)** | `CHG-K` | Pin `77` (`0.5B`) | Pin `78` (`0.5W`) | Via `EC11` 37 / 36 |
| **TCM (`G4FC` 1.6L 6AT)** | `CGGAT` | Pin `87` (`0.5B`) | Pin `65` (`0.5W`) | `G4FC` only |
| **ABS Control Module** | `CGG41` (`1.6`) / `CHG41` (`2.0`) | Pin `26` (`0.5B`) | Pin `14` (`0.5W`) | W/O ESP |
| **ESP Control Module** | `CGG42` (`1.6`) / `CHG42` (`2.0`) | Pin `26` (`0.5B`) | Pin `14` (`0.5W`) | With ESP |

### Dedicated `CAN 2` Link (1.6L `G4FC` ECM ↔ TCM)

| Module | Connector | CAN 2 High (`0.5B`) | CAN 2 Low (`0.5W`) | Also wired to |
| :--- | :--- | :---: | :---: | :--- |
| **ECM (`G4FC` 1.6L)** | `CGG-K` | Pin `59` | Pin `81` | Engine bay Multipurpose Check `CGG45` pins 6 / 14 |
| **TCM (`G4FC` 1.6L)** | `CGGAT` | Pin `86` | Pin `85` | — |

---

## Body K-Line & Code Save (`M10` Diagnostic Lines)

The Body K-Line (`0.3L` Blue / `0.3L/O` Blue-Orange) joins at **Joint Connector `JM04` (pins 11, 12, 13)**:

| Module | Connector | Pin | Wire | Function |
| :--- | :--- | :---: | :---: | :--- |
| **OBD-II Data Link** | `M10` | `13` (SAE `12`) | `0.3L` | Body K-Line (`JM04` pin 11) |
| **OBD-II Data Link** | `M10` | `12` (SAE `13`) | `0.3Br` | Code Save → `BCM M04-B` pin `16` |
| **BCM** | `M04-B` | `15` | `0.3L` | Body K-Line (`JM04` pin 12) |
| **A/C Control Module** | `M05-B` | `6` | `0.3L/O` | Body K-Line (Auto A/C, `JM04` pin 13) |
| **Smart Key Control Module** | `F25-A` | `22` | `0.3L/O` | Body K-Line (via `MF22` pin 6 → `JM04` pin 13) |
| **Multipurpose Check (`CGG45`/`CHG45`)** | `CGG45` / `CHG45` | `19` | `0.3Gr` / `0.3L` | Body K-Line (via `MC12` pin 7) |

---

## Vehicle Speed Signal (`4P Out`, `SD436-1`)

The Instrument Cluster (`M01-A1` pin `8`, `0.3Gr/O` Gray/Orange) outputs the **4-pulse vehicle speed signal** to **Joint Connector `JM05`** (and `M10` OBD-II pin `6` / SAE pin `3`):

| Destination | Connector | Pin | Wire |
| :--- | :--- | :---: | :--- |
| **Instrument Cluster (Source)** | `M01-A1` | `8` | `0.3Gr/O` |
| **OBD-II Data Link** | `M10` | `6` (SAE `3`) | `0.3Gr/O` |
| **Factory Audio Head Unit** | `M54-A` | `1` | `0.3Gr/O` |
| **BCM** | `M04-B` | `8` | `0.3Gr` |
| **Digital Clock** | `M58` | `9` | `0.3Gr/O` |
| **A/C Control Module (Auto / Manual)** | `M05-B` / `M06-A` | `5` / `13` | `0.5Gr/O` / `0.3Gr/O` |
| **PDM (With Smart Key)** | `M12-B` | `14` | `0.3Gr/O` |
