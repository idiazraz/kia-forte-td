#!/system/bin/sh
# Forte boot tuning, run once per boot by /vendor/etc/init/forte_tune.rc (root, cmd_services domain).
# Undo: remove both files (see forte_tune_install.sh undo) and reboot.
until [ "$(getprop sys.boot_completed)" = 1 ]; do sleep 2; done
# CPU floor 768 -> 900 MHz (all 4 cores share policy0): less jank when the interactive governor ramps late.
# ponytail: fixed floor; tune interactive's hispeed/target_loads if heat or stutter says so.
echo 900000 > /sys/devices/system/cpu/cpu0/cpufreq/scaling_min_freq
# z-link (factory wireless CarPlay/AA daemon) spawns `am broadcast` every ~2.3 s to wake com.zjinnova.zlink,
# which is disabled; pure CPU waste. Headunit Revived does wireless AA itself. Undo: delete this line.
stop z-link
# Idle maintenance (which trims flash) rarely runs on a head unit; trim once per boot instead.
sleep 60; sm fstrim
