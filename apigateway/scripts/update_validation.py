#!/usr/bin/env python3
from utils import OUT_PATH, BACKUP_PATH, load_json_file, dump_json_file

# Desired validation/cel block
NEW_VALIDATION_CEL = [
    {
        "check_expr": (
            "req_headers['X-Geolocation-Latitude'].size() > 0 && "
            "req_headers['X-Geolocation-Longitude'].size() > 0 && "
            "req_headers['X-Client-Id'].size() > 0"
        )
    }
]

def main():
    cfg = load_json_file(OUT_PATH)
    if cfg is None:
        print(f"❌ Cannot read {OUT_PATH}")
        return

    updated = False
    endpoints = cfg.get("endpoints", [])
    for ep in endpoints:
        ec = ep.get("extra_config")
        if isinstance(ec, dict) and "validation/cel" in ec:
            ec["validation/cel"] = NEW_VALIDATION_CEL
            updated = True

    if not updated:
        print(f"ℹ️ No validation/cel found to update in: {OUT_PATH}")
        return

    # Single backup next to krakend.json
    old = load_json_file(OUT_PATH)
    if old is not None:
        dump_json_file(BACKUP_PATH, old)
        print(f"📂 Backup created: {BACKUP_PATH}")

    dump_json_file(OUT_PATH, cfg)
    print(f"✅ Updated: {OUT_PATH}")

if __name__ == "__main__":
    main()
