# Developing Ratwire

```
ratwire/             The Ratwire app: its start screen, the rider's side, name and icon (plain framework Java, minSdk 26)
shared/              ngentil/RATCOMMS at a pinned commit (git submodule): the rest of the app's code
hardware/            Draft board schematics (KiCad), parts lists, and the moto32 reference design
docs/                Product spec, feature map and their source (docs/spec)
.github/workflows/   build.yml (builds and releases the app), smoke-test.yml
```

The board firmware is shared and lives in [RATCOMMS](https://github.com/ngentil/RATCOMMS/tree/main/firmware), vehicle features included.

## Building

Clone with `git clone --recurse-submodules`.

`build.yml` builds, signs and releases the app as `ratwire-v4.<run>` on every push to `main` that changes it. It carries the newest board firmware from RATCOMMS.

To take newer shared code: `git -C shared fetch && git -C shared checkout <commit>`, then commit `shared`.

## Documents

    pip install reportlab
    python3 docs/spec/build_vehicle.py docs/spec/brand.json docs/Ratwire-Spec.pdf
    python3 docs/spec/feature_map.py docs/spec/features.json docs/Feature-Map.pdf
