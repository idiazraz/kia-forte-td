#!/bin/sh
# Boots the TS7 AVD (768x1024 mdpi, API 27) with the car's real Dalvik heap limits.
exec ~/Library/Android/sdk/emulator/emulator -avd TS7 -cores 4 -no-snapshot -no-boot-anim \
  -prop dalvik.vm.heapgrowthlimit=128m -prop dalvik.vm.heapsize=256m -prop dalvik.vm.heapstartsize=8m "$@"
