<div align="center">

<img src="docs/img/rat.svg" alt="A gnarly rat" height="96"><br>
<img src="docs/img/banner.png" alt="Ratwire: rewire your ride from your phone" width="100%">

**Lights, indicators, horn, start button and accessories, run by two small boards and set up from your phone.**<br>
Motorcycles, cars, utes, trailers and trucks. Pick only the features you want.

[<img src="https://img.shields.io/badge/Download-Ratwire.apk-D9A35B?style=for-the-badge&labelColor=121214" alt="Download Ratwire.apk" height="44">](https://github.com/ngentil/RATWIRE/releases/latest/download/Ratwire.apk)<br>
<sub>Always the newest build. [Older builds](https://github.com/ngentil/RATWIRE/releases)</sub>

[**Features**](#features) · [**The boards**](#the-boards) · [**Product spec**](docs/Ratwire-Spec.pdf)

![App](https://img.shields.io/badge/app-Android%208%2B-D9A35B?labelColor=121214)
![Encryption](https://img.shields.io/badge/encryption-AES--256--GCM-D9A35B?labelColor=121214)
![Boards](https://img.shields.io/badge/boards-draft%20design-D9A35B?labelColor=121214)
![Status](https://img.shields.io/badge/status-in%20development-6CCB7F?labelColor=121214)

</div>

> [!WARNING]
> **Ratwire is a prototype and hasn't been tried on a vehicle yet.** Bench test only. Don't rely on it for brake lights, headlights
> or starting on the road.

## How it works

<img src="docs/img/how.png" alt="A RatTX board reads the switches and tells a RatRX board, which switches the lights, horn and starter" width="100%">

The input board (**RatTX**) reads your switches. The output board (**RatRX**) runs the loads. A wire between them is best,
and setup tests it in both directions. You can run on radio only, once you've read and accepted the warning.

## Why Ratwire

- **Tick what you want.** Pick a vehicle and its features, and the app tells you which pin to wire.
- **A starter with manners.** It stops after 10 seconds of cranking, or if the cable link drops, and needs a fresh press after a fault.
- **Brake first.** The brake switch goes ahead of everything else, and the brake light stays on if the link drops mid-stop.
- **Ghost Start.** The starter stays dead until your secret switch sequence is done.
- **Make it yours.** Change flash speed, self-cancel, brake flashes and heater levels from your phone.

## One app

Open Ratwire and pick your vehicle type.

- **Riding it?** Pair up to 5 phones using the vehicle's own switches. See its lights and switches live, change the timings, and hand
  it over to its next owner.
- **Wiring it?** Turn on the setup tools. The app installs the firmware, tells you which pin to wire, and tests each one as you go.

**Rather flash from a computer?** Download [Ratwire-Flasher.html](https://github.com/ngentil/RATWIRE/releases/latest/download/Ratwire-Flasher.html) and
open it in Chrome or Edge. It works over USB with no internet. Setup still happens on the phone.

## Features

| Area | Features |
|---|---|
| **Lights** | Indicators with self-cancel, hazards, headlight on with ignition, high beam, flash-to-pass, daytime running lights, tail light, brake light (with optional attention flashes), aux / spot lights, fog lights, light bar, follow-me-home, reverse lights, reverse camera, interior light |
| **Controls** | Horn, ignition / main power relay, push-button start, start only with clutch in or in neutral, kill switch, side-stand cut-out |
| **Body** | Central locking, welcome lights on unlock, boot release, power window |
| **Comfort** | Heated grips, heated seat, USB / accessory power with ignition |
| **4WD & camping** | Camp lights, camp mode, winch, air compressor, diff lock |
| **Trailer** | Trailer lights, trailer reverse lights, breakaway alarm, interior light on the door |
| **Security** | Hidden kill switch with a secret code |
| **Truck** | Beacons, work lights, reverse alarm, air horn, exhaust brake, PTO, headboard light bar |
| **Custom** | Your own features on any vehicle type: a switch, an output and what it does, as many as the board has pins for |

## Get started

You need an Android phone (8 or later), two [supported boards](https://github.com/ngentil/RATCOMMS#supported-boards) and a USB data cable.

1. **Install the app:** [download Ratwire.apk](https://github.com/ngentil/RATWIRE/releases/latest/download/Ratwire.apk) on your phone and open it.
2. **Pick your vehicle type**, then **Set up the boards**. Set up the RatTX first, then the RatRX.
3. **Record a pairing sequence** under Security.
4. **Pair your phone:** back on the first screen, pick the vehicle type, then **Pair this phone**.

## The boards

| Board | State |
|---|---|
| [2-output RatRX](hardware/rx2) | Draft schematic and parts list. The first prototype |
| [8-output RatRX](hardware/rx8) | Draft schematic and parts list. After the first is proven |
| RatTX input board | Planned: 20 protected inputs, sealed, about matchbox size |
| [Ratlock](hardware/ratlock) | Idea: a small card reader that unlocks the starter |

The output boards are designed for 9-36 V and 15-20 A per output. **Drafts only: don't order or build from them.** They started from the
open source [moto32](hardware/reference/moto32) design (MIT licence).

## Licence

Copyright (C) 2025-2026 ngentil. [GNU AGPL, version 3](LICENSE) or later (`AGPL-3.0-or-later`).

You can use, change and sell it. If you pass it on, or run a changed version as a service, you have to share your source under the same licence.
It comes with no warranty.

The app and firmware code in `shared` comes from [Ratcomms](https://github.com/ngentil/RATCOMMS), under the same licence. Other people's work keeps its own: the
[moto32](hardware/reference/moto32) design (MIT), the Gradle wrapper (Apache 2.0), and the libraries the builds download.

## More

[Product spec](docs/Ratwire-Spec.pdf) · [Feature map](docs/Feature-Map.pdf) · [Developing](docs/DEVELOPING.md) · Part of the [Ratcomms](https://github.com/ngentil/RATCOMMS) family

<div align="center"><sub>© Ratwire. Licensed under the <a href="LICENSE">GNU AGPL 3.0 or later</a>, except where a folder has its own licence.</sub></div>
