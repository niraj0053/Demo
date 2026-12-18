#!/usr/bin/env python3
import json
from glob import glob
from pathlib import Path
from utils import (
    ROOT, SERVICES_DIR, OUT_PATH, BACKUP_PATH,
    load_json_file, dump_json_file, ensure_root_defaults, endpoint_key
)

# ---- Root template (added when missing). 'name' is FORCED to "eWallet" below. ----
ROOT_TEMPLATE = {
    "$schema": "https://www.krakend.io/schema/v3.json",
    "version": 3,
    "name": "eWallet",
    "timeout": "30000ms",
    "cache_ttl": "300s",
    "output_encoding": "json",
    "echo_endpoint": True,
    "tls": {
        "public_key": "/etc/krakend/certificates/cert.pem",
        "private_key": "/etc/krakend/certificates/private_key.pem",
        "max_version": "TLS13",
        "min_version": "TLS12"
    },
    "extra_config": {
        "telemetry/logging": {
            "level": "DEBUG",
            "@comment": "Prefix should always be inside [] to keep the grok expression working",
            "prefix": "[KRAKEND]",
            "syslog": False,
            "stdout": True
        },
        "telemetry/gelf": {
            "address": "logstash:12201",
            "enable_tcp": False
        },
        "security/http": {
            "sts_seconds": 63072000,
            "sts_include_subdomains": True,
            "content_type_nosniff": True,
            "content_security_policy": "default-src 'self';"
        },
        "router": {
            "hide_version_header": True
        }
    }
}

def apply_root_template(cfg: dict):
    """Apply template defaults without overwriting existing values, except 'name' which is forced."""
    # Force the name to eWallet
    cfg["name"] = "eWallet"

    # Scalars (only if missing)
    for key in ("$schema", "version", "timeout", "cache_ttl", "output_encoding", "echo_endpoint"):
        cfg.setdefault(key, ROOT_TEMPLATE[key])
    # TLS: set as a whole if missing
    cfg.setdefault("tls", ROOT_TEMPLATE["tls"])
    # extra_config: shallow merge—add blocks that are missing
    cfg.setdefault("extra_config", {})
    for k, v in ROOT_TEMPLATE["extra_config"].items():
        cfg["extra_config"].setdefault(k, v)

def merge_extra_config(dst_cfg: dict, src_cfg: dict):
    if not isinstance(src_cfg, dict):
        return
    dst_cfg.setdefault("extra_config", {})
    for k, v in src_cfg.items():
        dst_cfg["extra_config"].setdefault(k, v)

def merge_backends(dst_ep: dict, src_ep: dict):
    dst_ep.setdefault("backend", [])
    existing_hosts = {h for b in dst_ep["backend"] for h in b.get("host", [])}
    for b in src_ep.get("backend", []):
        hosts = b.get("host", [])
        if any(h in existing_hosts for h in hosts):
            continue
        dst_ep["backend"].append(b)
        for h in hosts:
            existing_hosts.add(h)

def collect_service_files(services_dir: Path):
    return [Path(p) for p in glob(str(services_dir / "krakend_*.json"))]

def build_base_config():
    """
    If an existing krakend.json is valid, start from it silently.
    If it's missing or invalid, start from a fresh skeleton.
    Then apply root template (forcing name="eWallet").
    """
    if OUT_PATH.exists():
        try:
            base = json.loads(OUT_PATH.read_text())
            ensure_root_defaults(base)
            apply_root_template(base)
            return base
        except Exception:
            pass  # invalid JSON -> fall back to fresh
    base = {
        "$schema": "https://www.krakend.io/schema/v3.json",
        "version": 3,
        "name": "eWallet",  # initial; will be set again by apply_root_template
        "timeout": "30000ms",
        "cache_ttl": "300s",
        "output_encoding": "json",
        "endpoints": []
    }
    ensure_root_defaults(base)
    apply_root_template(base)
    return base

def main():
    if not SERVICES_DIR.exists():
        print(f"❌ services directory not found: {SERVICES_DIR}")
        return

    combined = build_base_config()
    ensure_root_defaults(combined)
    apply_root_template(combined)  # ensure enforced name + defaults

    # Index existing endpoints
    idx = {endpoint_key(ep): ep for ep in combined.get("endpoints", [])}

    files = collect_service_files(SERVICES_DIR)
    if not files:
        print(f"ℹ️ No service files found in {SERVICES_DIR}")
        return

    print(f"📦 Merging from service files (root: {ROOT})")
    for p in sorted(files):
        print(f"  - {p.name}")
        cfg = load_json_file(p)
        if cfg is None:
            print(f"   ⚠️ Skipping {p.name}: unreadable JSON")
            continue

        for ep in cfg.get("endpoints", []):
            key = endpoint_key(ep)
            if key in idx:
                dst = idx[key]
                merge_extra_config(dst, ep.get("extra_config", {}))
                merge_backends(dst, ep)
                # carry over common fields if missing
                for fld in ("output_encoding", "input_headers", "input_query_strings"):
                    if fld in ep and fld not in dst:
                        dst[fld] = ep[fld]
            else:
                combined["endpoints"].append(ep)
                idx[key] = ep

    # Sort for readability
    combined["endpoints"].sort(key=lambda e: (e.get("endpoint", ""), e.get("method", "GET")))

    # Single backup next to krakend.json — copy bytes (works even if old file was invalid)
    if OUT_PATH.exists():
        BACKUP_PATH.write_text(OUT_PATH.read_text())
        print(f"🗄️ Previous config saved as {BACKUP_PATH}")

    # Final enforcement (just in case): force name
    combined["name"] = "eWallet"

    # Write merged output
    dump_json_file(OUT_PATH, combined)

if __name__ == "__main__":
    main()
