# Kia Optima / K5 (TF) Steering Wheel Retrofit on Kia Forte / Cerato (TD)

Complete installation and clock-spring rewiring guide verified against the factory wiring diagrams:
- **Forte / Cerato (TD) 2011–2012:** `KIA Cerato (TD) 2011 Wiring Diagram.pdf` (p.67, p.85, p.99, p.208, p.209, p.211)
- **Optima / K5 (TF) 2011–2013:** `KIA Optima TF 2011 Wiring Diagram.pdf` (p.82, p.145, p.155, p.219, p.266, p.305, p.311, p.333)

---

## Compatibility & Clock Spring Rule

- **Donor wheel:** Kia Optima / K5 (TF) 2011–2015 (with or without paddle shifters)
- **Target car:** Kia Forte / Cerato (TD) 2011–2012 (1.6L Gamma 6-speed AT & 2.0L Theta II)
- **Clock spring (K5 2011–2013 vs K5 Facelift / Nu):** Either clock spring works **as long as**:
  1. All **12 internal pins / ribbon tracks** are populated (paddle-equipped clock spring — non-paddle versions use the same 12-pin shell but leave internal pins empty).
  2. The **airbag squib connector** is the matching **2-pin single-stage** plug (both Malaysian-spec Forte TD `M62` and non-US Optima TF `M61` use a single-stage 2-pin squib).
- **Why left buttons & paddles don't work out of the box:** Both cars share the exact same 12-pin white female connector (`AMP_025_12F_W`), but Kia rearranged the pinout between Forte (`M02-R`) and Optima/K5 (`M01-R`). Only Illumination (`Pin 2`, `Pin 3`) and Horn (`Pin 6`) match.

---

## Tools & Materials Needed

- **10 mm wrench/socket** (disconnect battery negative terminal)
- **21 mm or 22 mm socket + breaker bar/ratchet** (center steering wheel nut)
- **Flathead screwdriver or Torx bit** (release airbag retaining clips behind wheel)
- **Phillips screwdriver** (remove steering column lower shroud screws)
- **Fine needle / precision pick / depinning tool** (release metal terminals from the 12-pin connector without cutting wires)
- **Multimeter** (verify continuity across clock spring pins before/after)
- **Masking tape & pen** (label duplicate wire colors before moving)
- **Electrical tape / heat shrink** (insulate any unused pins)

---

## Complete 12-Pin Clock Spring Pinout (`AMP_025_12F_W`)

### Connector Orientation

```text
Mating Face (front view, looking into female plug, latch/clip UP):
  +---+---+---+---+---+---+
  | 6 | 5 | 4 | 3 | 2 | 1 |
  +---+---+---+---+---+---+
  |12 |11 |10 | 9 | 8 | 7 |
  +---+---+---+---+---+---+

Wire Side (back view, looking where wires enter, latch/clip UP):
  +---+---+---+---+---+---+
  | 1 | 2 | 3 | 4 | 5 | 6 |
  +---+---+---+---+---+---+
  | 7 | 8 | 9 |10 |11 |12 |
  +---+---+---+---+---+---+
```

### Pin-by-Pin Comparison (Forte `M02-R` vs Optima/K5 `M01-R`)

| Pin | Forte / Cerato TD (`M02-R`) | Forte Wire | Optima / K5 TF (`M01-R`) | K5 Wire | Action / Remap |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **1** | Paddle Shift UP (+) (RH) | `0.3O` (Orange) | Unused / Empty | — | Move Forte Pin 1 → Pin 9 |
| **2** | Illumination (−) | `0.3Gr` (Gray) | Illumination (−) | `0.3Gr` (Gray) | **Keep** (matches) |
| **3** | Illumination (+) | `0.3P` (Pink) | Illumination (+) | `0.3L` (Blue) | **Keep** (matches) |
| **4** | Audio SWC Signal | `0.3G` (Green) | Trip (+) & Cruise (Cluster CAN) | `0.3L/O` | Move Forte Pin 4 → Pin 11 |
| **5** | Audio SWC Ground | `0.3B` (Black) | Trip (−) & Cruise (Cluster CAN) | `0.3Gr` | Move Forte Pin 5 → Pin 12 |
| **6** | Horn (Switched GND) | `0.3R` (Red) | Horn (Switched GND) | `0.3W` (White) | **Keep** (matches) |
| **7** | Paddle Shift DOWN (−) (LH) | `0.3G` (Green) | Paddle Shift Ground | `0.3Y` (Yellow) | Move Forte Pin 7 → Pin 10 |
| **8** | Paddle Shift Ground | `0.3B` (Black) | Active ECO (Cluster) | `0.3R/B` | Move Forte Pin 8 → Pin 7 |
| **9** | Empty | — | Paddle Shift UP (+) *(or Heater SW)* | `0.3L` (Blue) | Receives Forte Pin 1 (`0.3O`) |
| **10** | Empty on 1.6L *(2.0L: Cruise +12V IGN)* | *(2.0L: `0.3R/O`)* | Paddle Shift DOWN (−) *(or Heater IND)* | `0.3G/O` | Receives Forte Pin 7 (`0.3G`) |
| **11** | Empty on 1.6L *(2.0L: Cruise Signal)* | *(2.0L: `0.3L`)* | Audio + BT + Mute Signal | `0.22Br`/`Gr` | Receives Forte Pin 4 (`0.3G`) |
| **12** | Empty on 1.6L *(2.0L: Cruise Ground)* | *(2.0L: `0.3B`)* | Audio + BT + Mute Ground | `0.22G` (Green) | Receives Forte Pin 5 (`0.3B`) |

> **Duplicate Color Warning on Forte `M02-R`:**
> - **Two Green (`0.3G`) wires:** Pin 4 (Audio SWC Signal) and Pin 7 (Paddle Shift DOWN).
> - **Two Black (`0.3B`) wires:** Pin 5 (Audio SWC Ground) and Pin 8 (Paddle Shift Ground).
> Label them with masking tape or move **one wire at a time** so they don't get swapped.

---

## Step-by-Step Installation Guide

### Phase 1: Safety & Removing the Stock Forte Steering Wheel

1. **Park with the front wheels dead straight.**
2. **Disconnect the battery negative (`−`) terminal** using a 10 mm wrench and **wait 10–15 minutes** for the SRS airbag capacitor to discharge.
3. **Release the driver airbag:**
   - Locate the 2 or 3 access holes on the sides/bottom behind the steering wheel.
   - Push a flathead/Torx shaft in to press the spring clips and pop the airbag module forward.
4. **Unplug the airbag & remote connectors:**
   - Lift the locking tab on the yellow/orange 2-pin airbag squib plug and pull straight out.
   - Unplug the 12-pin remote harness plug.
5. **Mark and remove the steering wheel:**
   - Mark the steering shaft spline at 12 o'clock with a marker/paint pen.
   - Loosen the center nut (21/22 mm), **leave it threaded on by 3–4 turns**, and rock/pull the wheel free so it doesn't fly back into your face.
   - Remove the nut and lift off the stock wheel.

### Phase 2: Checking & Installing the K5 Clock Spring

1. **Verify the K5 clock spring has all required pins populated:**
   - Look into both the top and bottom 12-pin sockets, or test continuity with a multimeter on pins **`2, 3, 6, 7, 9, 10, 11, 12`** (and **`1`** if using Option B below).
   - Non-paddle clock springs leave pins `7, 9, 10, 11, 12` disconnected inside the ribbon.
2. **Verify the airbag connector matches:** Confirm the clock spring has the single-stage 2-pin squib plug.
3. **Remove the steering column shrouds** (Phillips screws under/behind the wheel) and unclip the stock Forte clock spring (unplugging the bottom 12-pin `M02-R` and airbag `M62` connectors).
4. **Center the K5 clock spring:**
   - Gently turn the rotor clockwise until it stops (do not force), then count full turns counter-clockwise to full lock.
   - Turn back **half the total turns** (usually ~2.5 turns) so the alignment arrow/window lines up at center.
5. **Clip the K5 clock spring into place** and plug in the bottom airbag plug (`M62`) and 12-pin plug (`M02-R` after re-pinning in Phase 4).

### Phase 3: Mounting the K5 Steering Wheel & Airbag

1. Feed the airbag and 12-pin plugs through the K5 wheel opening and slide the wheel onto the spline aligned with your 12 o'clock mark.
2. Install and torque the center steering nut to 35–45 Nm (factory spec, Forte TD service manual, Steering System).
3. Plug in the top 12-pin steering wheel sub-harness plug until it clicks.
4. Plug in the 2-pin airbag squib connector and push the locking tab completely down until it clicks.
5. Press the K5 airbag module firmly into the wheel until all retaining clips snap home. If the airbag is held by bolts instead of clips, fit **new** mounting bolts and torque them to 8–10 Nm (factory spec, Forte TD service manual, Restraint section).

---

### Phase 4: Rewiring / Re-pinning the 12-Pin Harness

You have two ways to remap the pins. **Option A is recommended**—especially if you already mounted the wheel, and because it avoids `Pin 1` (which is unused on Optima TF and may have no ribbon track inside some K5 clock springs).

#### Option A: Re-pin the Car Main Harness `M02-R` (Recommended & Easiest)

- **No need to remove the airbag or steering wheel**—just open the lower steering column shroud and unplug the white 12-pin female connector (`M02-R`) from the bottom of the clock spring.
- Lift the white secondary terminal lock slightly on the side of the connector, use a fine needle/pick to gently lift each plastic retaining tang inside the front face, and slide the metal pin out from the back.

**For 2.0L Forte with Factory Cruise ONLY:** Before moving anything, depin and individually insulate/tape off existing **Pin 10 (`0.3R/O`, +12V IGN)**, **Pin 11 (`0.3L`)**, and **Pin 12 (`0.3B`)** so they cannot short.

**For 1.6L 6-Speed (and 2.0L after clearing pins 10–12), move these 5 pins in this exact order** (moving 7 first frees slot 7 for 8):

1. **Pin 7 (`0.3G` Green — Paddle DOWN)** → move to **Pin 10**
2. **Pin 8 (`0.3B` Black — Paddle GND)** → move to **Pin 7**
3. **Pin 1 (`0.3O` Orange — Paddle UP)** → move to **Pin 9**
4. **Pin 4 (`0.3G` Green — Audio SIG)** → move to **Pin 11**
5. **Pin 5 (`0.3B` Black — Audio GND)** → move to **Pin 12**

**Leave untouched:**
- **Pin 2** (`0.3Gr` Gray — Illumination −)
- **Pin 3** (`0.3P` Pink — Illumination +)
- **Pin 6** (`0.3R` Red — Horn)

Push the white secondary lock back down until flush, plug `M02-R` back into the bottom of the clock spring, and refit the column shroud.

---

#### Option B: Re-pin the K5 Steering Wheel Sub-Harness (Alternative)

Use this if you want to keep the car's main harness 100% stock. **Important:** Before doing Option B, test with a multimeter that your K5 clock spring actually has continuity on **Pin 1** (top-to-bottom). If Pin 1 is dead/empty inside the clock spring, Paddle UP will not work and you must use Option A.

1. Remove the airbag (battery disconnected + 15 min wait) and unplug the K5 internal wheel harness.
2. Depin and individually tape off K5's original **Pin 4** (Trip/Cruise), **Pin 5** (Trip/Cruise), and **Pin 8** (Active ECO).
3. Move **Pin 7 (`0.3Y` — Paddle GND)** → **Pin 8**
4. Move **Pin 10 (`0.3G/O` — Paddle DOWN)** → **Pin 7**
5. Move **Pin 9 (`0.3L` — Paddle UP)** → **Pin 1**
6. Move **Pin 11 (`0.22Br`/`Gr` — Audio SIG)** → **Pin 4**
7. Move **Pin 12 (`0.22G` — Audio GND)** → **Pin 5**
8. Leave **Pin 2** (ILL−), **Pin 3** (ILL+), and **Pin 6** (Horn) as-is.

---

### Phase 5: Reconnect & Testing Checklist

1. Reconnect the battery negative terminal.
2. **Airbag SRS Check:** Turn ignition ON (don't start yet) — the Airbag light should illuminate for ~6 seconds and turn OFF. If it stays on, re-check the 2-pin squib plug and locking tab.
3. **Horn:** Test horn from all press points on the airbag cover.
4. **Button Backlight (Illumination):** Turn on parking/headlights — all K5 steering wheel button backlights should light up.
5. **Paddle Shifters:** Shift into Sport/Manual gate (`+/-`) while driving or stationary (where gear select allows) and test `+` and `−`.
   - *If `+` shifts down and `−` shifts up:* Swap **Pin 9 and Pin 10** (Option A) or **Pin 1 and Pin 7** (Option B).
6. **Left Audio + Mute + Bluetooth Buttons:**
   - **Android Head Unit:** Open **SWC / Steering Wheel Key Study**, clear old mappings, and re-learn every button (Volume +/−, Seek Up/Down, Mode, Mute, Call/Hangup/Voice all run through the single 2-wire resistive ladder on Pin 11 & Pin 12).
   - **OEM Forte Radio:** Some K5 resistor values differ slightly from Forte TD, so a few buttons may map differently or need resistor matching.
7. **Right-Side Cruise / Trip / Active ECO Buttons:** These are routed to the Optima's Instrument Cluster MCU over CAN and will not function natively on a Forte TD 1.6L. *(Optional: on an Android head unit with a `KEY2` wire, Pins 4 & 5 can be wired to `KEY2` + GND to map custom shortcuts.)*

---

## Troubleshooting Quick Reference

| Symptom | Likely Cause | Fix |
| :--- | :--- | :--- |
| Left audio buttons & paddles dead | Clock spring not re-pinned, or non-paddle clock spring missing internal tracks | Re-pin `M02-R` per Phase 4; check continuity across pins `7, 9, 10, 11, 12` |
| Paddle `+` and `−` reversed | Up/Down signal pins swapped | Swap Pin 9 & Pin 10 (Option A) or Pin 1 & Pin 7 (Option B) |
| Only Paddle UP dead (Option B) | K5 clock spring has no internal track on Pin 1 | Switch to Option A (re-pin car harness `M02-R`) |
| Some audio/BT buttons trigger wrong action | Android HU needs SWC Key Study, or OEM radio resistor mismatch | Re-learn buttons in Android SWC app |
| Airbag light stays ON | Squib locking tab not seated, or clock spring ribbon torn | Disconnect battery, wait 15 min, check 2-pin squib lock & clock spring continuity |
