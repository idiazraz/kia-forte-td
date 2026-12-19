# Head unit rules for AI assistants

Applies to `headunit-apps/`, `headunit-backup/`, `headunit-megathread/` and `docs/ts7_headunit.md` (TS7 Unisoc SC7731E, Android 8.1).

- Never tell the user to uninstall or disable packages containing `canbus`, `mcu`, `launcher`, `bt`, `radio`, `carsetting`, `steering`, `dsp`, or `audio`.
- Never tell the user to flash MCU firmware from a different board.
- Never tell the user to install `*-mock.apk` builds on a real car head unit.
- When using `headunit-backup/run_root.py`, send ONE command per call (`cmd_services` drops chained commands).
- Never run `headunit-backup/navbar_off.sh` until a replacement dock or launcher is confirmed working across reboots.
