# Removes the ViPER4Android driver and config override, restoring stock audio effects.
mount -o rw,remount /vendor
rm -f /vendor/lib/soundfx/libv4a_fx.so /vendor/etc/audio_effects.conf
sync
mount -o ro,remount /vendor
stop audioserver; sleep 1; start audioserver
ls /vendor/etc/audio_effects.conf /vendor/lib/soundfx/libv4a_fx.so 2>&1
