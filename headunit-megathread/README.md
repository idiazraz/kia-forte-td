# Chinese Android Headunit Megathread

One page for everything about generic Chinese Android headunits (AKAI, ESSGOO, Pumpkin, Eonon, Joying, no-name, etc. — they're all rebadges).

**Rule #1:** brand names mean nothing. Identify your unit by **chip** + **MCU string** (Settings → About → MCU version).
**Rule #2:** every entry is ✅ confirmed (someone tested it) or ❓ unconfirmed (heard it somewhere). No mixing.
**Rule #3:** no firmware or APK uploads here. Link the official source.

---

## Contents
1. [Identify your unit](#1-identify-your-unit)
2. [Platforms](#2-platforms)
3. [Factory / settings passwords](#3-factory--settings-passwords)
4. [Getting ADB](#4-getting-adb)
5. [Debloat](#5-debloat)
6. [EQ / audio](#6-eq--audio)
7. [Firmware & OTA](#7-firmware--ota)
8. [Unit reports](#8-unit-reports)
9. [Sources](#9-sources)

---

## 1. Identify your unit
Settings → About. Write down:
- **Android version** (may be faked, see §7)
- **MCU version** e.g. `DWE0709-XK_23.12.12_399`
- **Chip / CPU** (if shown; otherwise a CPU-Z style app)

With ADB:
```bash
adb shell getprop ro.build.version.release   # Android version
adb shell getprop ro.board.platform          # chip, e.g. mt8163
adb shell getprop ro.product.model
```

## 2. Platforms

| Chip | Real max Android | Wireless debugging | Notes |
|------|------------------|--------------------|-------|
| MediaTek MT8163 | 9 (some 10) | ❌ (Android 11+ only) | EngineerMode present, mtkclient supported |
| _add yours_ | | | |

### MT8163
- ✅ Android 9, no root (`su` not found) on the AKAI/DWE0709 unit.
- ✅ MediaTek EngineerMode opens via **Activity Launcher** app → `com.mediatek.engineermode`. Connectivity tab: Bluetooth, Connsys patch info, FM receiver, WiFi, WiFi CTIA, WiFi display.
- ✅ EngineerMode → Log and Debugging → **Debug Utils force-closes**.
- ✅ AKAI/DWE0709 runs a **32-bit kernel** (`4.9.117+`, built Dec 2024, `armv7l`) on the 64-bit chip.
- ✅ **mtk-su (CVE-2020-0069) fails** on that unit: `arm/mtk-su -v` → `Failed critical init step 1` (patched or 32-bit kernel not supported).
- ✅ **Reverse-engineered the password check** from a different unit on the same app family ("Bos Mini A1 PRO", `com.hcn.autosetting`, same MT8163/`tb8163p3_bsp` platform) via a full firmware dump. `PasswordFragment.onKeyOKEvent()` in `AutoSetting.apk` checks the entered text against:
  - system prop `ro.sys.factorypwd`, **default `"000000"`** if unset
  - system prop `ro.sys.unlockpwd`, **default `"0000000"`** if unset
  - hardcoded literals also present near the same check: `"8888"`, `"159357"`, `"888880"`, `"888881"` (appear to gate separate branches — installer/customer-specific paths, not necessarily the main factory menu)
  - Neither prop is set in this firmware's `build.prop`/init scripts.
  - ❌ **Tried on DWE0709: `000000`, `159357`, `8888` — none worked.** Root cause: the actual `iget`/`invoke-virtual` calls that do the real comparison are ART "quickened" opcodes (`unused-e8`/`e9`/`e5`/`73` in the dump) — dexdump can't resolve those without the oat's quickening table, which no available tool (jadx/androguard/dexdump) could unquicken. So the literals found are genuine strings in the method, but which one(s) the actual `.equals()` check uses, and in what order, could not actually be confirmed. Treat this whole lead as a dead end unless someone gets a proper unquickened dex (e.g. via `oatdump`, not available via brew/sdkmanager).
- ❓ [mtkclient](https://github.com/bkerler/mtkclient) supports MT8163 via BROM (root/unlock). Requires board access; brick risk. Back up full flash first.

## 3. Factory / settings passwords
Usually entered in **Car settings → Factory**, not Android Settings. Some units lock after too many wrong tries.

| Code | Where | Unit / MCU | Status |
|------|-------|-----------|--------|
| `8888`, `3368`, `1234`, `0000`, `123456`, `1617`, `7890`, `126` | Factory | DWE0709-XK_23.12.12_399 | ✅ **don't** work |
| `000000` | Car setting → factory (touch learning) | ESSGOO MT8163 | ❓ |
| `8288` | Factory | "7010-class" units | ❓ |
| `668811`, `1234567`, `2468`, `5678` | Factory | various | ❓ |
| `1983`, `8861`, `888`, `666666` | Factory | various (Polish forum list, elektroda) | ❓ |
| `1314` | Factory | different unit, unconfirmed on MT8163 | ❓ |
| `000`, `0126`, `0518`, `581`, `1111`, `111111`, `1688`, `2014`, `3711`, `6788`, `111888`, `121212`, `222888`, `7758521`, `7758782`, `66668888`, `7410`, `111333`, `111666`, `222999`, `222666`, `510800`, `20146699` | Factory / various | various (Indonesian FB headunit group list) | ❓ |

## 4. Getting ADB

| Android | Method |
|---------|--------|
| 11+ | Developer options → Wireless debugging → pair (`adb pair ip:port`, then `adb connect ip:port`) |
| ≤10, rooted | Terminal: `su`, `setprop service.adb.tcp.port 5555`, `stop adbd; start adbd`, then `adb connect ip:5555` |
| ≤10, not rooted | Factory settings → USB mode **Device/OTG** → USB-A↔USB-A cable to PC → `adb tcpip 5555` once |
| none of the above | mtkclient (MTK) / vendor tools. Last resort |

Developer options: Settings → About → tap **Build number** ×7 (may ask for a password).

Mac setup:
```bash
brew install android-platform-tools
```

## 5. Debloat
Use `--user 0` uninstall — reversible, no root:
```bash
adb shell pm list packages > packages.txt          # backup list first
adb shell pm uninstall -k --user 0 <package>       # remove
adb shell cmd package install-existing <package>   # undo
```
No ADB? Settings → Apps → app → **Disable**.

**Never remove** anything containing: `canbus`, `mcu`, `launcher`, `bt`, `radio`, `carsetting`, `steering`, `dsp`, `audio`. Those run steering keys, reverse camera, CAN, radio and the built-in EQ.

| Package | What it is | Safe? | Status |
|---------|-----------|-------|--------|
| _add yours_ | | | |

## 6. EQ / audio
- Stock DSP/EQ app is often hidden — check the launcher, Car settings, or Activity Launcher.
- No-root options: Wavelet, Equalizer FX.

## 7. Firmware & OTA
- **"Android 12/13/14" on an old chip is fake** — same old Android with a spoofed version string. MT8163 can't run 14.
- Flashing firmware for a different board/MCU can brick the unit or kill steering/CAN/camera.
- Vendor OTA is the safe path. Incremental OTAs install one at a time, in order — normal.
- Before updating: steady power (engine running), photograph Car settings / CAN model / steering learning, don't touch it mid-install.

## 8. Unit reports
Copy the template, fill what you tested.

```
### <Brand> <model> — <car>
- MCU:
- Chip:
- Android:
- Root:
- ADB method that worked:
- Factory password:
- Notes:
```

### AKAI — Kia Rio UB 2014
- MCU: `DWE0709-XK_23.12.12_399`
- Chip: MT8163
- Android: 9
- Root: ❌ (`su` not found; mtk-su fails at init step 1)
- Kernel: `4.9.117+` 32-bit (`armv7l`), built 19 Dec 2024
- ADB: ❌ not yet. USB debugging toggle exists; no Wireless debugging (Android 9); network ADB port closed.
- Factory password: none of the common ones work (see §3)
- Notes: EngineerMode works via Activity Launcher; Debug Utils crashes. Vendor OTA available (downloads one at a time). Factory-reset was done. Decompiled-password lead (`000000`/`159357`/`8888`) tried and failed — see §2 MT8163 notes on quickened bytecode.

### TS7 (DoFun/TW, AUTOUI-V2) — Kia Forte TD 2011, vertical "Tesla" frame
- Chip: Unisoc SC7731E (`sp7731e_1h10`), 1 GB RAM, 32-bit
- Android: 8.1 (build `V12.1.1_20220815`), MCU after CarChoose flash: `Ts7V.4.6-100-10-A3A39D-260319`
- ADB: ✅ USB debugging, then `adb tcpip 5555` → `adb connect <ip>:5555`. No Wireless debugging (8.1).
- Factory password: ✅ not needed via adb: `adb shell am start -n com.android.settings/.FactorySettings`. Code (from `com.dofun.carsetting`): Factory = stored value, default `123456`; User settings = `8888` / `3368` / `6666`.
- Hidden screens:
  - Panel key learning: `com.tw.keypad/.PanelKeyActivity` (Car settings only links steering wheel)
  - MCU traffic monitor: `com.tw.carchoose/com.tw.mcudebug.MCUActivity` (Save Data → `/sdcard/MCUdebug/_MCUdebug_log.txt`)
  - Car/frame profile: `com.tw.carchoose/.QueryCarActivity` — ⚠️ applying a profile **reflashes the MCU** (keep engine running)
- Frame panel (6-pin): ✅ backlight + all keys reach the MCU as `RX 2e 50 02 <code> 01`, release `2e 50 02 00 00`. Codes: BAND `05`, MODE `04`, NAVI `0a`, MENU `03`, BACK `0c`, left knob `10`/`11`, right knob `12`/`13`, left push `09`, right push `2c`. Android does nothing with them until the MCU panel table maps them.
- ❌ Learning screen enters learn mode (after the MCU flash) but never highlights these keys. ❌ CarChoose `No protocol → Hyundai Kia → K3 → LowConfig` didn't map them.
- Next: Factory → Key update → **Backup panel key** writes `/usb/key_panel.0.tw` (needs USB stick or SD at `/extsd`); patch table, then **Recovery panel key**.
- EQ: ✅ chip reports type 3 → `com.tw.eq` opens `PT2313Activity` (12 sliders: bass 60/80/100/120, mid 500/1k/1.5k/2k, treble 7.5k/10k/12.5k/15k, steps −3…+3). TWUtil id 257: `write(257, 0, mode)` (0 = User, presets ignore band writes), `write(257, 10+band, step+3)`, `write(257, 255)` → state broadcast (byte 0 mode, bytes 11–22 bands). Settings applied (6-speaker: 6.5" front doors, door tweeters, rear parcel shelf; likely JBL): User `+1 +1 0 0 −1 0 0 0 0 +1 0 0` (+2 bass was too boomy — parcel shelf/trunk already reinforces bass), loudness off. Balance/fader: app writes `257:6 = left/right`, `257:7 = front/back` (0–18, 9 = centre) but reads them back swapped — unverified which register is which, tune by ear.
- Function IDs (from `key_config_panel.json`): `01` VOL+, `02` VOL−, `03` MUTE, `04` POWER, `10` HOME, `11` MENU, `12` BACK, `13` NEXT, `14` PLAY/PAUSE, `15` PREV, `20` NAVI, `21` RADIO, `25` MODE, `2e` MEDIA.

## 9. Sources
- [android-headunits.com — PIN codes](https://android-headunits.com/pin-codes-for-android-headunit/)
- [ESSGOO — functional issues (MT8163 factory path)](https://essgoo.com/pages/car-specific-head-unit-functional-issues)
- [Elektroda — multimedia developer passwords](https://www.elektroda.com/qa,7010-multimedia-developer-passwords.html)
- [mtkclient](https://github.com/bkerler/mtkclient)
