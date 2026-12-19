# TS7 Vertical Android Head Unit Guide (2011 Kia Forte TD)

Notes, root tuning, custom apps, and wireless Android Auto fixes tested on a cheap TS7 vertical "Tesla-style" Android head unit installed in a 2011 Kia Forte (TD).

## Hardware & Software

- **Unit:** TS7 (DoFun / TW, `AUTOUI-V2`) vertical frame for Kia Forte TD
- **SoC:** Unisoc SC7731E (`sp7731e_1h10`), 1 GB RAM, 32-bit
- **OS:** Android 8.1 (build `V12.1.1_20220815`)

## ADB & Root Access

1. Enable USB debugging in Android Developer Options, then switch ADB to TCP over USB once:
   ```bash
   adb tcpip 5555
   adb connect <headunit-ip>:5555
   ```
2. Root commands run through Unisoc `cmd_services` over `@cmd_skt` using `headunit-backup/run_root.py`:
   ```bash
   ANDROID_SERIAL=<headunit-ip>:5555 python3 headunit-backup/run_root.py "<cmd>"
   ```
   **Important:** send ONE command per call. Chained lines (`a && b; c`) do not run properly through `cmd_services`.

## Boot Tuning (`forte_tune.sh`)

Files: `headunit-backup/forte_tune.sh`, `headunit-backup/forte_tune.rc`, `headunit-backup/forte_tune_install.sh`.

What it does once per boot after `sys.boot_completed=1`:
- Raises the CPU minimum frequency from 768 MHz to 900 MHz (`scaling_min_freq`) to reduce UI stutter when the interactive governor ramps late.
- Stops the unused stock `z-link` daemon (`stop z-link`), which otherwise spawns `am broadcast` every ~2.3 seconds.
- Runs `sm fstrim` after 60 seconds because idle flash maintenance rarely triggers on a head unit.

Install by pushing `forte_tune.sh` and `forte_tune.rc` to `/data/local/tmp` and running `forte_tune_install.sh` via `run_root.py`.
To undo: run `forte_tune_install.sh undo` as root and reboot.

## SurfaceFlinger GPU Composition Fix

SystemUI's 70x70 half-transparent corner overlay forces GPU composition on every frame. Hiding it via `appops` drops SurfaceFlinger load from ~25% down to ~4% while keeping the volume popup working:

```bash
adb shell appops set com.android.systemui SYSTEM_ALERT_WINDOW ignore
```

To undo:
```bash
adb shell appops set com.android.systemui SYSTEM_ALERT_WINDOW default
```

## Wireless Android Auto Dropouts (Headunit Revived / Open Headunit)

Two separate issues caused audio cutouts and 1 to 2.6 second stalls on wireless Android Auto (`andreknieriem/open-headunit`, AGPL-3.0):

1. **Phone Bluetooth A2DP conflict:** If the phone streams Bluetooth Media audio at the same time as wireless AA, the TW Bluetooth app switches audio source and BT/Wi-Fi coexistence stalls AA for ~1.5 s.
   - **Fix:** Turn off **Media audio** for the head unit in your phone's Bluetooth settings (keep **Calls** enabled).

2. **Wi-Fi Direct multi-channel hopping (MCC time-slicing):** Below Android API 29, Open Headunit defaulted its 2.4 GHz Wi-Fi Direct group to channel 6 even when the head unit's Wi-Fi station was connected to the phone hotspot on another channel (for example, channel 11). On a 2-channel-concurrency chip like the SC7731E, time-slicing between channel 6 and channel 11 caused 1 to 2.6 s whole-link quiet gaps.
   - **Fix:** Patch `headunit-apps/patches/open-headunit-p2p-match-sta-channel.patch` updates `WifiDirectManager` and `WifiP2pOperatingChannelPolicy` so the legacy P2P group follows the associated station channel on 2.4 GHz (channels 1 to 11) and tries a GO-capable station channel first on unpinned 5 GHz.

## Custom Lightweight Apps (`headunit-apps/`)

All custom apps build with plain Android SDK build-tools (no Gradle required):

- **`forte-home/`:** Custom car launcher, persistent dock, media widget, and key service. Built with `forte-home/build.sh`. Passing `MOCK=1 ./build.sh` bundles the emulator `TWUtil` stand-in (`forte-home-mock.apk`) for local testing via `headunit-apps/emu.sh` (never install mock APKs on the car).
- **`forte-audio/`:** Custom 12-band EQ / DSP app talking directly to the PT2313 audio chip via TWUtil ID 257.
- **`panel-keys/`:** Maps the 6-pin vertical frame's physical buttons and rotary knobs (`RX 2e 50 02 <code> 01`) to Android actions.
- **`wifi-ps/`:** Small `app_process` nl80211 helper (`ps.dex`) to inspect and toggle Wi-Fi power save and interface combinations without `iw`.

## Extra Scripts (`headunit-backup/`)

- **`navbar_off.sh`:** Sets `qemu.hw.mainkeys=1` to hide the stock Android navigation bar permanently. Only run this after `forte-home`'s dock is verified working across reboots, since the dock provides Home/Back. Undo: `sh navbar_off.sh undo` and reboot.
- **`v4a_install.sh` / `v4a_remove.sh`:** Installs or removes ViPER4Android driver (`libv4a_fx.so`) and `audio_effects.conf` under `/vendor`.
