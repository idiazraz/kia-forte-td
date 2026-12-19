# Instrument Cluster, EPS (MDPS) & ECM Pinouts (Forte / Cerato TD, 2011)

Source: Kia Cerato (TD) 2011 wiring diagram (`SD313-1`, `SD313-9`, `SD563-1`, `SD940-1`, `SD940-5`).

---

## Instrument Cluster (`M01-A1`, `M01-A2`, `M01-B1`)

| Connector | Pin | Wire | Function |
| :--- | :---: | :--- | :--- |
| `M01-A2` | `1` | `0.5B` | C-CAN High (`JM02` 14) |
| `M01-A2` | `2` | `0.5W` | C-CAN Low (`JM02` 4) |
| `M01-A2` | `3` / `4` / `5` | `0.3L` / `0.3R` / `0.3P` | A/T `P` / `R` / `N` indicator output |
| `M01-A1` | `4` | `0.3Y` | A/T `D` indicator output |
| `M01-A1` | `8` | `0.3Gr/O` | Vehicle Speed `4P Out` (`JM05` → `M10`, Audio, BCM, A/C) |
| `M01-A2` | `9` / `10` | `0.5B` | Ground (`JM04` → `GM21` / `GM11`) |
| `M01-B1` | `4` | `0.5B` | Ground (Analog Type, `JM04` → `GM21`) |
| `M01-A1` | `10` / `11` | `0.3P/B` / `0.3Y` | Airbag indicator power (`A/BAG IND 10A`) / SRS Control (`M61-A` 24) |
| `M01-A2` | `18` | `0.3O` | Ignition ON power (`I/P-C` 3 `CLUSTER 10A`) |
| `M01-A2` | `20` / `19` | `0.3P` / `0.3B/O` | Illumination (+) / Dimmed Illumination (−) (`SD941-1`) |
| `M01-B1` | `10` | `0.3P` | Illumination (+) (`SD941-1`) |
| `M01-A2` | `14` | `0.3Br/W` | Oil Pressure Switch (`E57` / `CHG61` pin 1) |
| `M01-A2` | `1` | `0.3R/O` | Charge Warning (Alternator) |
| `M01-A2` | `11` | `0.3Br/O` | MIL / Check Engine (`CGG-K` 73 / `CHG-K` 92) |
| `M01-B1` | `12` | `0.3B/O` | EPS (MDPS) Warning (`M49`/`M49R` pin 2) |

---

## EPS / MDPS Power Steering (`M49` LHD / `M49R` RHD, `SD563-1`)

| Connector | Pin | Wire | Function |
| :--- | :---: | :--- | :--- |
| `E08` | `1` | `8.0W` | Battery Power (`MDPS 80A` Multi-Fuse) |
| `E07` | `1` | `8.0B` | Ground (`GE13`) |
| `M49` / `M49R` | `4` | `0.5Y/O` | ON/START Input (`I/P-B` 8 `IGN 1-A 15A`) |
| `M49` / `M49R` | `6` / `3` | `0.5B` / `0.5W` | C-CAN High / Low (`JM02` 12 / 2) |
| `M49` / `M49R` | `2` | `0.3B/O` | EPS Indicator (`M01-B1` pin `12`) |

---

## 1.6L Gamma (`G4FC`) ECM — `CGG-K` Key Terminals (`SD313-1`)

| Pin | Color | Description | Pin | Color | Description |
| :---: | :---: | :--- | :---: | :---: | :--- |
| `1` / `2` | `Br` / `W/B` | ETC Motor Input 1 / Input 2 | `51` | `P` | Injector #3 Control |
| `3` / `4` / `77` | `B` | ECM Ground | `52` | `B` | Start Relay Control |
| `5` / `6` | `R` / `P` | Engine Control Relay 'ON' Power | `53` / `31` | `Gr` / `Y/O` | C/Fan Relay Control (High / Low) |
| `7` / `71` | `O` / `R` | O2 Sensor Heater (Up / Down) | `54` / `80` | `Y` / `L` | IMMO Indicator / IMMO Comm Line |
| `8` / `9` | `B` / `L` | Injector #2 / #1 Control | `56` / `78` | `Br` / `W` | CKPS Signal 'A' / 'B' |
| `10` | `L` | RPM Signal (Tacho) | `57` / `79` | `B` / `W` | C-CAN High / Low |
| `15` | `G` | Alternator Load PWM | `59` / `81` | `B` / `W` | CAN 2 High / Low (to `CGGAT` TCM) |
| `17` / `26` | `R` / `B` | CMPS Signal / CMPS Ground | `66` / `87` | `B` / `G` | O2 Sensor Signal (Down / Up) |
| `18` | `R` | ON/START Input | `67` / `69` | `L/O` / `O` | APS.1 / APS.2 Signal (Accelerator) |
| `20` / `23` / `83` | `R/B` / `G` / `B` | MAP Power / Signal / Ground | `73` | `Br` | MIL Indicator |
| `21` / `24` / `88` / `85` | `R` / `Gr` / `O` / `B` | TPS Power / Signal #1 / #2 / Ground | `74` | `Y/O` | Injector #4 Control |
| `22` / `44` / `63` | `L` / `W` / `B/O` | IAT Signal / ECT Signal / ECT Ground | `75` / `76` | `O` / `L` | A/CON Relay / F/Pump Relay *(swapped if W/IMMO)* |
| `28` / `49` / `27` / `50` | `G` / `B` / `W` / `R` | Ignition Coil #1 / #2 / #3 / #4 Control | `91` / `70` | `W` / `G` | Knock Sensor Signal / Ground |
| `34` / `38` / `39` | `G` / `Gr` / `Gr` | Brake Light SW / Brake Test SW / Vehicle Speed | `92` | `W` | OCV Control (CVVT) |

---

## 2.0L Theta II (`G4KD`) ECM — `CHG-A` & `CHG-K` Key Terminals (`SD313-9`)

| Connector | Pin | Color | Description |
| :--- | :---: | :---: | :--- |
| `CHG-A` | `1` / `46` / `16` / `31` | `R`/`L`/`L/O`/`Y` | IGN Coil #1 / #2 / #3 / #4 *(pin order swaps if With IMMO — check `SD313-9`)* |
| `CHG-A` | `29` / `44` / `30` | `G` / `R` / `L` | Brake Light SW / Brake Test SW / Cruise Remote Control SW |
| `CHG-A` | `14` / `15` | `G` / `B` | Alternator (FR) / Cruise Remote Control Ground |
| `CHG-K` | `1` / `3` / `5` | `B` | ECM Ground |
| `CHG-K` | `2` / `4` / `51` / `6` | `R` / `R/B` / `L/O` / `B` | ON/START Input / Relay 'ON' Power / Battery Power |
| `CHG-K` | `25` / `28` / `26` / `27` | `R` / `L` / `P` / `Y` | Injector #1 / #2 / #3 / #4 Control |
| `CHG-K` | `77` / `78` | `B` / `W` | C-CAN High / Low |
| `CHG-K` | `86` / `92` | `L` / `Br/O` | RPM Signal (Tacho) / MIL Indicator |
| `CHG-K` | `89` / `90` | `G/B` / `R` | Cruise IND / Cruise Set IND |
