# Ratwire

Nathan's vehicle product: **Ratwire Ride** (folder `ratwireride`), the board designs (`hardware`) and the vehicle spec. Moved here from
`ngentil/RATCOMMS` on 22 Dec 2026, with history. Claude writes code here and pushes to `main`; GitHub Actions builds it; the **Ministore** app
on Nathan's phone shows the release (tick this repo under Settings -> Choose repos). README.md is the public face: keep it current and professional.

**This repo is public.** Never commit a key, and don't mention Keystone.

## The split (in rounds, the plan is `docs/RATWIRE-SPLIT.md` in RATCOMMS)

- Round 1 (done): Ride, hardware, docs and spec are here. **This repo is now the one to edit for all of them.** RATCOMMS still holds old copies of these
  folders until round 3: don't edit those.
- Round 2 (not started): a Ratwire setup app (`app.ratwire`) here, vehicle jobs only, using the shared app code from RATCOMMS at a pinned commit.
- Round 3: vehicles come out of the Ratcomms app, only after Nathan has checked round 2 on real boards.
- Until round 2 is out, vehicles are set up with the Ratcomms app.
- **The firmware stays in RATCOMMS, one copy.** Vehicle firmware changes go there.

## Names

**Ratwire** (vehicles), **Ratwire Ride** (rider's app), **RatTX** / **RatRX** (input / output board), **Ghost Start** (secret sequence before the starter),
**Ratlock** (NFC reader module, idea only: don't build it until Nathan says so).

## Ratwire Ride

Application id `app.ratwire.ride`: never change it. Bluetooth only, plain Android framework Java, minSdk 26, targetSdk 34, R8 on. Pairs a phone while the
board's `pair` switch sequence has pairing open (firmware `rideHandle` in RATCOMMS `firmware/src/main.cpp`): `ride_hello` = fresh ECDH session, then sealed
`ride_pair` / `ride_login` (proof = HMAC(secret, "ratwire-ride-1" || session key)) / `ride_transfer` / `ride_phones` / `status` / `info`. The strings
"ratcomms-claim-1", "ratcomms-sas" and "ratwire-ride-1" must match the firmware: never rename them. Phone secrets are sealed with an Android Keystore key
(`Bikes`). Up to 5 phones per board; the `reset` sequence clears them. `Lights` is a copy of the Ratcomms app's: keep the two the same.

`ratwireride/CHANGES.txt`: what changed, in plain English, newest first. With every change, add a block at the top, one line per change Nathan would notice.
Never edit old blocks. Blocks starting `@ 3.231 ...` are pinned to that version.

## Versions and signing

Version **4.<run>**, versionCode **4000 + run**, set in `.github/workflows/build.yml`. It was 3.x / 2000+run in RATCOMMS, so it must stay higher or Android refuses
the update. Signed with the same key as all Nathan's apps, from the `KEYSTORE_BASE64` repo secret; the build stops if it's a different key.

There is no Android SDK in Claude's sandbox: Actions is the compile check. Don't tell Nathan it's ready until the runs are green:

    gh run list --repo ngentil/ratwire --limit 2

Smoke test (opens the app on an emulator): write `.github/smoke/app.txt` (`ratwireride app.ratwire.ride app.ratwire.ride.MainActivity` + a `# timestamp` line), push, look
for `SMOKE: RUNNING` in the run.

## Hardware

Draft KiCad schematics for the RatRX output boards (`rx2` = first prototype, `rx8`), RX only. Decisions and faults are in `hardware/reference/moto32/NOTES.md`: keep it, the
board READMEs and spec section 6 in step.

## Spec and feature map

See `docs/DEVELOPING.md` for the commands. When something is agreed, built or tested, update `roadmap_vehicle.json`, the spec text and `features.json`, and rebuild both PDFs in
the same push. They're laid out for a committee: no "Nathan" or chat wording. Only Nathan marks a feature tested. Until round 3 the Ratcomms app's Feature map shows its own copy of
these rows, so copy a status change to `docs/spec/features.json` in RATCOMMS too.

## Talking to Nathan

He's usually on his phone. Keep replies short, one step at a time, and do the git work yourself. Confirm with him before building new features.
