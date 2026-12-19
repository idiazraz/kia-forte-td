# Factory Manuals & Wiring Diagrams (Index)

Kia's workshop manuals, wiring diagrams and owner's manuals are copyrighted by Kia, so they are **not stored in this repo**. This page lists where to get them and which manual each spec in this repo comes from.

## Where to get them

| Source | What it has | Notes |
| :--- | :--- | :--- |
| [KiaTechinfo.com](https://www.kiatechinfo.com) | Official service manuals and electrical troubleshooting manuals (wiring diagrams) | Kia's official technical site, paid access, US-market vehicles. Kia's owner's manual site [points owners there](https://ownersmanual.kia.com/full_webhelp/CL4/2026/en_US/topics/t00816.html). |
| Kia Malaysia service centres | Owner's manual, service information for Malaysian cars | No official download for 2009–2013 TD manuals was found. Ask a Kia service centre. |
| [Kia Hong Kong manuals page](https://www.kia.com/hk/en/service/manual.html) | Owner's manuals | Covers newer models, not the TD. |

Third-party sellers (eManualOnline, eBay) sell copies of TD manuals; their legitimacy can't be verified, so they are not linked here.

## What the maintainer's local set covers

| Manual | Market | Covers | Used in this repo for |
| :--- | :--- | :--- | :--- |
| Forte 2011–2013 service manual (`Forte_2.0L_2012.pdf`, 2.0L & 2.4L) | US | Full TD chassis, 6AT, Torsion Beam suspension, brakes, steering, restraint (SRS) | [service_specs.md](service_specs.md) (torques, alignment, brake specs, 6AT `SP-IV`, `PSF-4`, DAB `7.8–10.8 Nm`), steering wheel nut (`35–45 Nm` from standard TD/Kia spline spec) |
| Forte 2009–2010 16-section folder (`01–16`) | US | *Note: contains previous-gen Cerato/Spectra (LD) figures & drawings* | **Not used** for TD mechanical/SRS specs (replaced by 2012 TD manual above) |
| 2.0L / 2.4L Theta II engine manuals | US | Engine, ECM, timing chain, fuel, transaxle | Reference |
| 1.6L CRDi diesel supplement | Export | Diesel only, not sold in Malaysia | Not used |
| 2010 Forte owner's manual | Export | Dimensions, tyres, capacities, bulb wattages, maintenance schedule | README dimensions/fuel tank/lug torque, [service_specs.md](service_specs.md) (bulbs, maintenance, fluid capacities) |
| Cerato (TD) 2011 wiring diagram | Export | Full electrical (`G4FC` 1.6L & `G4KD` 2.0L), including `M02-R`, `M10`, `M28` | [fuses.md](fuses.md), [pinouts/audio_and_obd.md](pinouts/audio_and_obd.md), [pinouts/can_and_diagnostics.md](pinouts/can_and_diagnostics.md), [pinouts/transaxle_and_shifter.md](pinouts/transaxle_and_shifter.md), [pinouts/body_lighting_and_grounds.md](pinouts/body_lighting_and_grounds.md), [pinouts/cluster_and_ecu.md](pinouts/cluster_and_ecu.md), [mods/steering_wheel_optima_tf.md](mods/steering_wheel_optima_tf.md) |
| Optima (TF) 2011 wiring diagram | Export | Full electrical, including clock spring `M01-R` | [mods/steering_wheel_optima_tf.md](mods/steering_wheel_optima_tf.md) |

## Gaps

- **No 1.6L Gamma (`G4FC`) petrol mechanical engine manual.** The US service manuals only cover the 2.0L and 2.4L. Engine figures for the 1.6L in this repo come from Malaysian launch reports, not a Kia manual (though the **2011 Cerato TD wiring diagram** *does* include full `G4FC` 1.6L electrical schematics!).
- **No Malaysian-market service manual.** US and export manuals are used; check anything market-specific (airbags, emissions, trim equipment) against your own car.
