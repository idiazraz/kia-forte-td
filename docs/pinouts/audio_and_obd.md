# Factory Audio & Diagnostic Connector Pinouts (Forte / Cerato TD, 2011)

Source: Kia Cerato (TD) 2011 wiring diagram, Audio System SD961-1/-2 and Data Link Details SD200-1 (export market). Wire codes: size in mm², then colour (`B` black, `W` white, `R` red, `Y` yellow, `G` green, `L` blue, `Gr` grey, `P` pink, `O` orange, `Br` brown; `R/O` = red with orange stripe). Verify against your own car before cutting anything.

## Factory audio unit

### `M54-A` power connector

| Pin | Function | Wire | Fed from |
| :---: | :--- | :--- | :--- |
| 1 | Vehicle speed | `0.3Gr/O` | Vehicle speed system |
| 2 | Illumination (+) | `0.3P` | Illumination circuit |
| 3 | Antenna (+) | `0.3Y/O` | Antenna amplifier |
| 4 | Memory power (battery, always on) | `0.85R` | I/P box, AUDIO 15A |
| 6 | ACC/ON input | `0.3Y` | I/P box, D/CLOCK 10A |
| 7 | Illumination (−) | `0.3Gr` | Illumination circuit |
| 8 | Ground | `0.85B` | Ground GM51 |

### `M54-B` speaker connector

| Pin | Speaker | Wire |
| :---: | :--- | :--- |
| 3 | Front left (+) | `0.85W` |
| 7 | Front left (−) | `0.85B` |
| 2 | Front right (+) | `0.85Y` |
| 6 | Front right (−) | `0.85B` |
| 4 | Rear left (+) (4-door/5-door) | `0.85R` |
| 8 | Rear left (−) (4-door/5-door) | `0.85L` |
| 1 | Rear right (+) (4-door/5-door) | `0.85R` |
| 5 | Rear right (−) (4-door/5-door) | `0.85L` |

Each front door speaker has a tweeter wired in parallel with it. The 2-door uses different rear pins; see SD961-2.

### `M54-C1` / `M54-C2`

| Connector | Pin | Function | Wire |
| :--- | :---: | :--- | :--- |
| `M54-C1` | 1 | Hands-free mic (+) | `0.3G` |
| `M54-C1` | 2 | Hands-free mic (−) | `0.3B/O` |
| `M54-C1` | 4 | Tail lamp detect | `0.3B/O` |
| `M54-C2` | 5 | Steering wheel remote signal | `0.3G` |
| `M54-C2` | 6 | Steering wheel remote ground | `0.3B` |
| `M54-C2` | 1 / 2 / 3 / 4 | AUX right / left / ground / detect | `0.3Y` / `0.3W` / `0.3B` / `0.3B` |

The steering wheel remote signal and ground run through clock spring `M02-R` pins 4 (`0.3G`) and 5 (`0.3B`), the same wires moved in the [Optima wheel retrofit](../mods/steering_wheel_optima_tf.md). All audio, mute, hands-free and Bluetooth buttons share that single resistor-ladder pair.

## `M10` data link connector (OBD-II)

Kia numbers this connector differently from the standard OBD-II (SAE J1962) layout. Its numbering is the standard layout mirrored, so the SAE column follows from that: power, ground and CAN land on the standard pins (16, 4/5, 6/14), and the other pins map by the same mirror.

| Kia pin | SAE pin | Function | Wire |
| :---: | :---: | :--- | :--- |
| 3 | 6 | C-CAN High | `0.3B` |
| 11 | 14 | C-CAN Low | `0.3W` |
| 4 | 5 | Ground | `0.5B` (GM11) |
| 5 | 4 | Ground | `0.5B` (GM21) |
| 9 | 16 | Memory power (battery) | `0.5O/B`, ROOM LP 15A |
| 6 | 3 | Vehicle speed | `0.3Gr/O` |
| 12 | 13 | Code save (to BCM) | `0.3Br` |
| 13 | 12 | Body K-line (BCM, smart key module, auto A/C module) | `0.3L` |

This repo has no verified CAN message IDs yet; don't use any from elsewhere without checking them on your own car.
