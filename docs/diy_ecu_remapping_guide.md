# 🛠️ DIY ECU Remapping & Flashing Guide: Kia Forte (TD) 1.6 Gamma (G4FC)

A complete step-by-step roadmap to backing up, analyzing, and tuning your 1.6L Gamma ECU at home.

---

## 💻 1. The Hardware & Software Setup

### Hardware Needed (~RM100 total):
- **Tactrix Openport 2.0 (J2534 Pass-Thru Cable):** Gold PCB revision (available on Shopee for ~RM80–RM120).
- **Windows Laptop:** Running Windows 10/11.
- **Battery Charger / Tender (Crucial!):** Voltage must never drop below 12.0V while flashing, otherwise the ECU can fail mid-write.

### Software Stack:
1. **Flasher (Read/Write the ROM):** **PCMFlash** (Module 19 for Bosch M7.9.8, or Module 36 for Bosch ME17.9.11/12).
2. **Map Editor (View & Modify Tables):** **TunerPro** (Free/open-source) or **WinOLS**.
3. **Definition File (XDF / Damos):** Maps the raw binary hex addresses to human-readable tables (RPM vs Load vs Target).
4. **Data Logger (Verify On the Road):** Your existing **ELM327** or the Openport via **ScanXL / Torque Pro** to monitor Knock, AFR, and Ignition Timing advance.

---

## 🔄 2. The 5-Step DIY Remap Workflow

```
[1. Full OBD Backup] ──> [2. Save Stock File Safely] ──> [3. Open in TunerPro]
                                                                  │
                                                        Edit Ignition / Fuel / VVT
                                                                  │
[5. Real-Time Road Logging] <── [4. Flash Mod File via OBD (Checksum Corrected)]
```

### Step 1: Read & Stock Backup (The Safety Net)
1. Hook up the battery tender to your Forte.
2. Plug Tactrix into OBD-II, turn ignition to **ON** (Engine OFF).
3. Open PCMFlash, select your ECU type, and hit **Read**.
4. Save the raw dump as `Forte_1.6_Stock_Original.bin` in multiple cloud/USB backups. 
   > *Golden Rule: As long as you have the original clean factory dump, you can always revert back to stock if anything runs weird.*

### Step 2: Key Tables You Can Modify on 1.6 Gamma

On a naturally aspirated (NA) 1.6L Gamma engine, the power gains come from sharpening the engine's breathing and timing:

1. **Drive-By-Wire Throttle Map (Eliminate Pedal Lag):**
   - Factory tunes have a "spongy" dead zone for fuel economy.
   - You can map pedal position to throttle plate angle 1:1, giving instant, cable-like throttle response.
2. **Ignition Advance (Spark Timing):**
   - Factory maps are tuned conservatively for low-octane fuel worldwide.
   - If you run **RON 95 or RON 97**, you can add 2° to 4° of ignition advance in mid-to-high load zones, unlocking noticeable punch and throttle pickup.
3. **Dual-CVVT Cam Phasing:**
   - Optimize intake/exhaust valve overlap at 2,500 – 4,500 RPM to fill the infamous Gamma mid-range torque dip.
4. **Target AFR (Air/Fuel Ratio) under Wide Open Throttle (WOT):**
   - Stock runs excessively rich at high RPM (often dipping down into high 11s / low 12s) to protect the catalytic converter.
   - Leaning it out safely toward ~12.8–13.0:1 on NA petrol frees up free top-end horsepower.
5. **Rev Limiter & Idle Speed:**
   - Smooth out rough idle by bumping idle from ~650 RPM to 750 RPM (great if you have slight vibration with A/C on).
   - Bump rev limit slightly (e.g. 6,500 ➔ 6,800 RPM).

---

## ⚠️ 3. Golden Safety Rules for Beginners
- **Checksum Correction:** Always ensure your flashing software (PCMFlash does this automatically) calculates the checksum before hitting Write. If the checksum is incorrect, the ECU will reject the boot.
- **Log For Knock (Detonation):** After flashing a map with added ignition timing, take a test drive while logging with your ELM327. Look at **Ignition Retard / Knock Count**. If the ECU pulls timing, dial back 1 degree.
- **Incremental Steps:** Never add 10 degrees of timing or overhaul all tables at once. Change one variable (e.g., throttle response curve), flash, test, and feel the difference.
