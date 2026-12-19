# Installs the ViPER4Android driver as a vendor override. Undo: v4a_remove.sh
set -e
mount -o rw,remount /vendor
cp /data/local/tmp/libv4a_fx.so /vendor/lib/soundfx/libv4a_fx.so
cp /data/local/tmp/audio_effects.conf.v4a /vendor/etc/audio_effects.conf
chown root:root /vendor/lib/soundfx/libv4a_fx.so /vendor/etc/audio_effects.conf
chmod 644 /vendor/lib/soundfx/libv4a_fx.so /vendor/etc/audio_effects.conf
restorecon /vendor/lib/soundfx/libv4a_fx.so /vendor/etc/audio_effects.conf || true
sync
mount -o ro,remount /vendor
ls -laZ /vendor/lib/soundfx/libv4a_fx.so /vendor/etc/audio_effects.conf
mount | grep " /vendor "
