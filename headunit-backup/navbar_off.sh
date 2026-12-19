# Removes the stock navbar for good (Android 8.1 re-shows an immersive-hidden navbar whenever the
# keyboard is up). qemu.hw.mainkeys=1 makes the window manager report "no navigation bar". Run as root,
# then reboot. Only do this once the Forte dock reliably comes back after boot: it is the only home/back.
# The car already sets qemu.hw.mainkeys=0 somewhere, so flip it wherever it is set.
# Undo: sh navbar_off.sh undo   (then reboot)
V=1; [ "$1" = undo ] && V=0
mount -o rw,remount /system; mount -o rw,remount /vendor
for f in /system/build.prop /vendor/build.prop /system/etc/prop.default /default.prop; do
  [ -f $f ] && grep -q '^qemu.hw.mainkeys=' $f && sed -i "s/^qemu.hw.mainkeys=.*/qemu.hw.mainkeys=$V/" $f && echo "set in $f"
done
grep -q '^qemu.hw.mainkeys=' /system/build.prop /vendor/build.prop 2>/dev/null || echo "qemu.hw.mainkeys=$V" >> /vendor/build.prop
# If an init script sets it at runtime, the build.prop edit loses; report so it can be patched too.
grep -rn 'mainkeys' /system/etc/init /vendor/etc/init /*.rc 2>/dev/null
mount -o ro,remount /vendor; mount -o ro,remount /system
grep -rh '^qemu.hw.mainkeys' /system/build.prop /vendor/build.prop
