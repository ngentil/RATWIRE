# Ratwire

Nathan's vehicle product: the **Ratwire** app (folder `ratwire`), the board designs (`hardware`) and the vehicle spec. Claude writes code here and pushes to `main`; GitHub Actions
builds it; the **Ministore** app on Nathan's phone shows the release (tick this repo under Settings -> Choose repos). README.md is the public face: keep it current and professional.

**This repo is public.** Never commit a key, and don't mention Keystone.

## The split (in rounds, the plan is `docs/RATWIRE-SPLIT.md` in RATCOMMS)

- Round 1 (done): hardware, docs and spec are here. **This repo is now the one to edit for all of them.** RATCOMMS still holds old copies of these
  folders until round 3: don't edit those.
- Round 2 (built 22 Dec 2026, waiting on bench checks): the Ratwire app (`app.ratwire`), for setting up and for riders. One app is enough (Nathan): the old separate rider app is retired and removed.
- Round 3: vehicles come out of the Ratcomms app, only after Nathan has checked round 2 on real boards.
- **The firmware stays in RATCOMMS, one copy.** Vehicle firmware changes go there.

## Names

**Ratwire** (vehicles), **RatTX** / **RatRX** (input / output board), **Ghost Start** (secret sequence before the starter),
**Ratlock** (NFC reader module, idea only: don't build it until Nathan says so).

## The app

- **Mostly shared code.** `shared` is a git submodule: ngentil/RATCOMMS at a pinned commit. `ratwire/build.gradle` compiles `shared/ratcomms/src/main` with this folder's `Product` and
  `Front` in place of its `src/product`. Read `shared/CLAUDE.md` for how that code works. Fix shared code in RATCOMMS, push there, then move `shared` to that commit here. Never copy it.
  The namespace is `app.ratcomms` (the shared code's); the application id is `app.ratwire`: never change it.
- `ratwire/src/main/AndroidManifest.xml` is its own copy: a permission or component added to the shared one is needed here too. Icon `ic_ratwire`.
- `Front`: the first screen is the vehicle type (Nathan, 22 Dec 2026: "open it and there's your vehicle", not "your bike"). Each type: phones paired with it, Pair this phone, Set up the
  boards. The setup screens need the **Setup tools** switch (`setup_tools`), off to start with. It stops accidents, it isn't a lock.
- `Rider` (the rider's side), `RideSession`, `Vehicles` (secrets sealed with an Android Keystore key): firmware `rideHandle` in RATCOMMS. `ride_hello` = fresh ECDH session, then sealed
  `ride_pair` / `ride_login` (proof = HMAC(secret, "ratwire-ride-1" || session key)) / `ride_rules` / `ride_tune` / `ride_transfer` / `ride_phones` / `status` / `info`. Never rename those strings. Each board is
  paired separately: RX has lights and timings, TX has switches. Needs firmware 0.38.1, or a paired TX or RX closes Bluetooth 10 minutes after power-up.
- The build adds the newest `ratcomms-fw-b*` firmware from RATCOMMS and the feature list (`docs/spec/app_features.py`: shared features plus this repo's own).

`ratwire/CHANGES.txt`: what changed, in plain English, newest first. With every change, add a block at the top, one line per change Nathan would notice. Never edit old blocks. The first
line of a block must be new text.

## Versions and signing

Version **4.<run>**, versionCode **4000 + run**, set in `.github/workflows/build.yml`. Signed with the same key as all Nathan's apps, from the `KEYSTORE_BASE64` repo secret; the build stops if it's a different key.

There is no Android SDK in Claude's sandbox: Actions is the compile check. Don't tell Nathan it's ready until the runs are green:

    gh run list --repo ngentil/ratwire --limit 2

Smoke test (opens the app on an emulator): write `.github/smoke/app.txt` (`ratwire app.ratwire app.ratcomms.MainActivity` + a `# timestamp` line), push, look
for `SMOKE: RUNNING` in the run.

## Hardware

**The wire** (Nathan, 22 Dec 2026): setup is done over radio; the last step has TX and RX test the wire between them (`Setup.wire`, shared code, firmware 0.39.0). Vehicles may run on
radio only, but only past the red hold-to-accept warning at the end, with its liability line. Today the test covers the bench cable; LIN and CAN join it when there are boards.

**Web flasher**: RATCOMMS `flasher/`, built here as `Ratwire-Flasher.html` (on every app release) and at `/flash/` on the website (`pages.yml`, Pages source: GitHub Actions).

Draft KiCad schematics for the RatRX output boards (`rx2` = first prototype, `rx8`), RX only. Decisions and faults are in `hardware/reference/moto32/NOTES.md`: keep it, the
board READMEs and spec section 6 in step.

## Spec and feature map

See `docs/DEVELOPING.md` for the commands. When something is agreed, built or tested, update `roadmap_vehicle.json`, the spec text and `features.json`, and rebuild both PDFs in
the same push. They're laid out for a committee: no "Nathan" or chat wording. Only Nathan marks a feature tested. Until round 3 the Ratcomms app's Feature map shows its own copy of
these rows, so copy a status change to `docs/spec/features.json` in RATCOMMS too.

## Talking to Nathan

He's usually on his phone. Keep replies short, one step at a time, and do the git work yourself. Confirm with him before building new features.

## Licence

AGPL-3.0-or-later (Nathan's choice, 23 Dec 2026). Check the licence of any code or library before adding it: it has to fit with that. `hardware/reference/moto32` stays MIT.
