# Run as root (run_root.py) after pushing forte_tune.sh and forte_tune.rc to /data/local/tmp.
mount -o rw,remount /vendor
if [ "$1" = undo ]; then rm -f /vendor/bin/forte_tune.sh /vendor/etc/init/forte_tune.rc
else
  cp /data/local/tmp/forte_tune.sh /vendor/bin/forte_tune.sh; chmod 755 /vendor/bin/forte_tune.sh; chcon u:object_r:vendor_file:s0 /vendor/bin/forte_tune.sh
  cp /data/local/tmp/forte_tune.rc /vendor/etc/init/forte_tune.rc; chmod 644 /vendor/etc/init/forte_tune.rc; chcon u:object_r:vendor_configs_file:s0 /vendor/etc/init/forte_tune.rc
fi
mount -o ro,remount /vendor
ls -lZ /vendor/bin/forte_tune.sh /vendor/etc/init/forte_tune.rc
