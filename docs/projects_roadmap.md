# 🚀 Kia Forte (TD) "Cool Shit" Project Roadmap

A curated list of custom retrofits, CAN-bus hacks, automation, and electronics builds tailored specifically to the **Kia Forte / Cerato (TD)** platform.

---

## 🏎️ 1. Connected Cockpit & CAN-Bus Hacking

### A. Vent-Integrated OLED / Circular LCD Gauge
- **Concept:** Replace one of the circular dashboard A/C vents or create a stealth 3D-printed pod housing a 1.28" or 1.69" round LCD (Waveshare / GC9A01) powered by an **ESP32**.
- **Data via C-CAN (500 kbps):**
  - Real-time **Transmission Fluid Temp (OTS)** – *critical for spirited driving / 6AT longevity*
  - Exact **Engine Coolant Temp (°C)** (replaces the vague dashboard needle)
  - **Live Gear Indicator** (P, R, N, D, 1–6 in Sport Mode)
  - **Intake Air Temp (IAT)** & **Throttle Position %**
- **Hardware:** ESP32-C3 / S3 + SN65HVD230 / MCP2515 CAN transceiver + Round SPI Display.

### B. Dynamic F1-Style Shift Light & Performance Timer
- **Concept:** A stealth addressable RGB LED bar (WS2812B / NeoPixel) tucked along the top rim of the instrument cluster or windshield base.
- **Features:**
  - Progressive green ➔ yellow ➔ flashing red shift warning at user-set RPM.
  - Automatic **0–100 km/h (0–60 mph) Drag Timer** calculated directly from CAN wheel speed sensors (zero GPS lag).
  - Launch Control RPM staging indicator.

---

## ⚡ 2. Transmission & Steering Wheel Enhancements

### A. Functional Optima TF Paddle Shifters to Shifter Gate
- **Concept:** Wire the Optima TF wheel's paddle shifters into the Forte TD's transmission control.
- **Execution:**
  - Route Clock Spring Pin 7 (GND), Pin 9 (Up Shift), Pin 10 (Down Shift) from the Optima wheel down the steering column harness.
  - Tap into the Forte's center console Sport-Mode shifter gate (`M28` connector / microswitches).
  - *Result:* Full manual paddle shifting while keeping hands glued to the steering wheel!

### B. OEM Button Hijacker (Accessory Trigger)
- **Concept:** The Optima TF wheel has buttons like **Active ECO**, **MUTE**, or **VOICE**. If unused or unmapped by your stereo, tap that button circuit to trigger custom hardware!
- **Ideas:**
  - Valved exhaust cutout toggle (Quiet ↔ Straight-pipe)
  - Garage door opener / gate remote trigger
  - Dashcam emergency event recording snapshot
  - Horn tone switch or high-beam auxiliary pod lights

---

## 💡 3. Lighting & Convenience Automation

### A. RPM-Reactive or Drive-Mode Ambient Lighting
- **Concept:** Addressable diffuse LED strips (side-firing optical fiber or silicon COB) along the dash and door cards.
- **Logic:**
  - Normal cruise: Subtle icy blue or OEM red matching the Forte's dash backlighting.
  - Hard acceleration / high RPM: Transitions dynamically to bright crimson red.
  - Turn signal / hazard synchronization or door-open warning glow.

### B. Smart Mirror & Window Automation
- **Auto-Folding Mirrors on Lock/Unlock:** Add a small controller tapping into the door lock actuator pulse and ACC to fold mirrors automatically when locking the car.
- **Global Window Roll-Up:** Automatically close all open windows and sunroof when the car is locked from the key fob.

### C. Dynamic Welcome / Puddle Lighting
- Exterior ground puddle lights under side mirrors that illuminate when approaching the car or unlocking.

---

## 📱 4. Interior Tech & Audio Modernization

### A. Steering-Angle Dynamic Reverse Camera Lines
- Tap the factory Steering Wheel Angle Sensor (SAS) over CAN bus to inject active dynamic curved guidelines into your aftermarket reverse camera display as you turn the wheel.

### B. Stealth Qi Fast Wireless Charging Cubby
- 3D-print a custom-molded tray under the climate control panel with embedded MagSafe / 15W Qi wireless charging coils.

### C. Digital Exhaust Valve Controller (Valvetronic)
- Wireless or steering-button controlled exhaust flap with an automated "Neighbour Mode" (always closes below 2,000 RPM or between 10 PM and 7 AM).
