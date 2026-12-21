"""The Ratwire app's feature map: the shared features from RATCOMMS plus this repository's own.
Usage: python3 docs/spec/app_features.py shared/docs/spec/features.json docs/spec/features.json out.json"""
import json, sys
shared, own = json.load(open(sys.argv[1])), json.load(open(sys.argv[2]))
mine = {f["id"] for f in own["features"]}
fs = [f for f in shared["features"] if f.get("product", "both") == "both" and f["id"] not in mine] + own["features"]
groups = shared["groups"] + [g for g in own["groups"] if g not in shared["groups"]]
out = {"about": own["about"], "groups": [g for g in groups if any(f["group"] == g for f in fs)], "statuses": shared["statuses"], "features": fs}
json.dump(out, open(sys.argv[3], "w"), indent=1, ensure_ascii=False)
print(len(fs), "features")
