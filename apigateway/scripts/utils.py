#!/usr/bin/env python3
import json
from pathlib import Path
from typing import Union

# Project root = parent of the scripts folder
ROOT = Path(__file__).resolve().parent.parent
SERVICES_DIR = ROOT / "services"          # per-service JSONs
OUT_PATH = ROOT / "krakend.json"          # merged output (single file)
BACKUP_PATH = ROOT / "krakend.bkp.json"   # single backup next to OUT_PATH

def load_json_file(path: Union[str, Path]):
    p = Path(path)
    try:
        with p.open("r") as f:
            return json.load(f)
    except FileNotFoundError:
        print(f"Error: The file {p} was not found.")
        return None
    except json.JSONDecodeError:
        print(f"Error: The file {p} is not a valid JSON.")
        return None

def dump_json_file(path: Union[str, Path], data: dict):
    p = Path(path)
    p.write_text(json.dumps(data, indent=2))
    print(f"✅ Wrote {p}")

def ensure_root_defaults(cfg: dict):
    cfg.setdefault("$schema", "https://www.krakend.io/schema/v3.json")
    cfg.setdefault("version", 3)
    cfg.setdefault("timeout", "30000ms")
    cfg.setdefault("cache_ttl", "300s")
    cfg.setdefault("output_encoding", "json")
    cfg.setdefault("endpoints", [])

def endpoint_key(ep: dict) -> tuple:
    return (ep.get("endpoint", ""), ep.get("method", "GET").upper())
