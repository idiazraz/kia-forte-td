# kia-forte-td

my 2011 kia forte (td) mods, verified wiring pinouts, and custom android head unit stuff

i'm no software engineer and most of the head unit code here was vibe coded with ai, so i cleaned it up into one repo in case other forte owners want to feed it to ai (chatgpt, claude, codex, whatever) to help mod or troubleshoot their own ride

## what's in here

- **kia optima / k5 (tf) steering wheel + paddle shifter retrofit**
  - full 12-pin clock spring (`AMP_025_12F_W`) repin guide verified against both factory wiring diagrams: [docs/mods/steering_wheel_optima_tf.md](docs/mods/steering_wheel_optima_tf.md)
  - original writeup on forteforums: https://www.forteforums.com/threads/guide-installing-kia-optima-steering-wheel-on-forte-lx-ex-and-enabling-paddle-shift.112364/
- **ts7 "tesla-style" vertical android head unit** (unisoc sc7731e, 1gb ram, android 8.1)
  - setup, root tuning, surfaceflinger gpu fix, and wireless android auto dropout fixes: [docs/ts7_headunit.md](docs/ts7_headunit.md)
  - custom lightweight launcher + dock (`headunit-apps/forte-home/`), pt2313 dsp eq (`headunit-apps/forte-audio/`), physical frame button mapper (`headunit-apps/panel-keys/`), and nl80211 wifi-ps helper (`headunit-apps/wifi-ps/`)
  - root boot tuning & helper scripts (`headunit-backup/`)
  - patch for [open-headunit](https://github.com/andreknieriem/open-headunit) (agpl-3.0) so wireless aa's p2p group stays on the phone hotspot's wifi channel instead of hopping: `headunit-apps/patches/open-headunit-p2p-match-sta-channel.patch`
- **generic chinese android head unit megathread**
  - notes from poking at mt8163 and ts7 units: [headunit-megathread/README.md](headunit-megathread/README.md)
- **other notes & unbuilt ideas**
  - 1.6 gamma diy ecu remap workflow notes: [docs/diy_ecu_remapping_guide.md](docs/diy_ecu_remapping_guide.md)
  - future can-bus / gauge / lighting ideas: [docs/projects_roadmap.md](docs/projects_roadmap.md)

## using this repo with ai

clone or download this repo and point your ai tool at [AGENTS.md](AGENTS.md) first

it lists which pinouts and scripts are actually tested on a 2011 malaysian-spec forte td vs what is still an unbuilt idea, plus the safety rules so the ai doesn't hallucinate wrong wires or brick your head unit

## disclaimer

diy at your own risk. always disconnect the battery negative terminal and wait 10-15 minutes before touching airbag connectors, and back up your head unit before modifying anything in `/vendor`
