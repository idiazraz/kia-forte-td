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
| Forte 2009–2010 service manual, sections 01–16 | US | General info, engine, transaxle, steering, restraint (SRS), body electrical, HVAC | Steering wheel nut 35–45 Nm (08 Steering), airbag (DAB) bolts 8–10 Nm with new bolts (11 Restraint) |
| Forte 2011–2013 service manual, 2.0L and 2.4L | US | Full manual per year and engine | ATF SP-IV for the 6-speed automatic |
| 2.0L / 2.4L Theta II engine manuals | US | Engine, ECM, timing chain, fuel, transaxle | Reference |
| 1.6L CRDi diesel supplement | Export | Diesel only, not sold in Malaysia | Not used |
| 2010 Forte owner's manual | Export | Dimensions, tyres, capacities | README dimensions, fuel tank, wheel nut torque |
| Cerato (TD) 2011 wiring diagram | Export | Full electrical, including clock spring `M02-R` | Steering wheel pinout, [fuses.md](fuses.md), [pinouts/audio_and_obd.md](pinouts/audio_and_obd.md) |
| Optima (TF) 2011 wiring diagram | Export | Full electrical, including clock spring `M01-R` | Steering wheel pinout |

## Gaps

- **No 1.6L Gamma (`G4FC`) petrol engine manual.** The US service manuals only cover the 2.0L and 2.4L. Engine figures for the 1.6L in this repo come from Malaysian launch reports, not a Kia manual.
- **No Malaysian-market service manual.** US and export manuals are used; check anything market-specific (airbags, emissions, trim equipment) against your own car.
