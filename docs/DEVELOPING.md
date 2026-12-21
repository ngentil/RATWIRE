# Developing Ratwire

```
ratwireride/         Ratwire Ride, the rider's Android app (plain framework Java, minSdk 26)
hardware/            Draft board schematics (KiCad), parts lists, and the moto32 reference design
docs/                Product spec, feature map and their source (docs/spec)
.github/workflows/   build.yml (builds and releases the app), smoke-test.yml
```

The board firmware is shared and lives in [RATCOMMS](https://github.com/ngentil/RATCOMMS/tree/main/firmware), vehicle features included.

## Building

`build.yml` builds, signs and releases the app as `ratwireride-v4.<run>` on every push to `main` that changes it.

## Documents

    pip install reportlab
    python3 docs/spec/build_vehicle.py docs/spec/brand.json docs/Ratwire-Spec.pdf
    python3 docs/spec/feature_map.py docs/spec/features.json docs/Feature-Map.pdf
