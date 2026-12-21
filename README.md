<div align="center">

<img src="docs/img/banner.png" alt="Ratwire: rewire your ride from your phone" width="100%">

**Lights, indicators, horn, start button and accessories, run by two small boards and set up from your phone.**<br>
Motorcycles, cars, utes, trailers and trucks. Pick only the features you want.

[**Download Ratwire Ride**](https://github.com/ngentil/RATWIRE/releases) · [**Features**](#features) · [**The boards**](#the-boards) · [**Product spec**](docs/Ratwire-Spec.pdf)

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

The input board (**RatTX**) reads your switches. The output board (**RatRX**) runs the loads. They talk by cable or encrypted radio.

## Why Ratwire

- **Tick what you want.** Pick a vehicle and its features, and the app tells you which pin to wire.
- **A starter with manners.** It stops after 10 seconds of cranking, or if the link drops, and needs a fresh press after a fault.
- **Brake first.** The brake switch goes ahead of everything else, and the brake light stays on if the link drops mid-stop.
- **Ghost Start.** The starter stays dead until your secret switch sequence is done.
- **Make it yours.** Change flash speed, self-cancel, brake flashes and heater levels from your phone.

## Ratwire Ride

The rider's app. Pair up to 5 phones using the vehicle's own switches, see its lights and switches live, change the timings, and hand
the vehicle over to its next owner.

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

1. **Set up the boards** with the [Ratcomms app](https://github.com/ngentil/RATCOMMS#get-started): choose **Vehicle**, set up the RatTX, then the RatRX.
2. **Install Ratwire Ride** from [Releases](https://github.com/ngentil/RATWIRE/releases).
3. **Do the pairing sequence** on the vehicle's switches and pair your phone.

Ratwire's own setup app is on the way. Until then it uses the Ratcomms app, on the [same development boards](https://github.com/ngentil/RATCOMMS#supported-boards).

## The boards

| Board | State |
|---|---|
| [2-output RatRX](hardware/rx2) | Draft schematic and parts list. The first prototype |
| [8-output RatRX](hardware/rx8) | Draft schematic and parts list. After the first is proven |
| RatTX input board | Planned: 20 protected inputs, sealed, about matchbox size |
| [Ratlock](hardware/ratlock) | Idea: a small card reader that unlocks the starter |

The output boards are designed for 9-36 V and 15-20 A per output. **Drafts only: don't order or build from them.** They started from the
open source [moto32](hardware/reference/moto32) design (MIT licence).

## More

[Product spec](docs/Ratwire-Spec.pdf) · [Feature map](docs/Feature-Map.pdf) · [Developing](docs/DEVELOPING.md) · Part of the [Ratcomms](https://github.com/ngentil/RATCOMMS) family

<div align="center"><sub>© Ratwire. All rights reserved, except where a folder has its own licence.</sub></div>
