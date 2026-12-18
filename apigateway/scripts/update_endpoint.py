#!/usr/bin/env python3
import sys
from difflib import get_close_matches
from urllib.parse import urlparse
from utils import (
    ROOT, SERVICES_DIR,
    load_json_file, dump_json_file, ensure_root_defaults
)

VALID_METHODS = {"GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"}

# ---------- prompts ----------
def ask(prompt, default=None, allow_empty=False):
    txt = input(f"{prompt}{f' [{default}]' if default is not None else ''}: ").strip()
    if not txt and default is not None:
        return default
    if not txt and allow_empty:
        return ""
    return txt

def ask_required(prompt):
    while True:
        val = input(f"{prompt}: ").strip()
        if val:
            return val
        print("This field is required. Please enter a value.")

# ---------- service helpers ----------
def hostname_from_url(url: str) -> str:
    if url.startswith("http://") or url.startswith("https://"):
        net = urlparse(url).netloc
        return net.split(":")[0]
    return url.split(":")[0].strip("/")

def known_hostnames() -> set:
    names = set()
    for p in SERVICES_DIR.glob("krakend_*.json"):
        cfg = load_json_file(p)
        if not cfg:
            continue
        for ep in cfg.get("endpoints", []):
            for backend in ep.get("backend", []):
                for h in backend.get("host", []):
                    names.add(hostname_from_url(h))
    return names

def autocorrect_service(service_in: str, known: set, cutoff=0.75) -> str:
    host = hostname_from_url(service_in)
    if host in known:
        return host
    m = get_close_matches(host, list(known), n=1, cutoff=cutoff)
    if m:
        print(f"🔎 Auto-corrected service '{host}' → '{m[0]}'")
        return m[0]
    return host  # no message; just proceed

def load_service_config(service_name: str):
    path = SERVICES_DIR / f"krakend_{service_name}.json"
    cfg = load_json_file(path)
    if cfg is None:
        print(f"❌ Service file not found or unreadable: {path}")
        sys.exit(1)
    ensure_root_defaults(cfg)
    return path, cfg

# ---------- endpoint helpers ----------
def list_matches(cfg: dict, key: str):
    eps = cfg.get("endpoints", [])
    key_lower = key.lower()
    matches = []
    for i, ep in enumerate(eps):
        ep_path = ep.get("endpoint", "")
        if not key or key_lower in ep_path.lower():
            matches.append((i, ep))
    return matches

def show_matches(matches):
    print("\n🔎 Matching endpoints:")
    for idx, (i, ep) in enumerate(matches, start=1):
        ep_path = ep.get("endpoint", "")
        method = ep.get("method", "GET").upper()
        hosts = []
        for b in ep.get("backend", []):
            hosts.extend(b.get("host", []))
        host_summary = ", ".join(sorted(set(hosts))) or "—"
        print(f"  [{idx}] {method:6s} {ep_path}    hosts: {host_summary}")

def choose_index(n: int) -> int:
    while True:
        raw = input(f"Select endpoint [1..{n}] (or q to quit): ").strip().lower()
        if raw in ("q", "quit", "exit"):
            print("👋 Aborted by user.")
            sys.exit(0)
        if raw.isdigit():
            k = int(raw)
            if 1 <= k <= n:
                return k - 1
        print("Please enter a valid number.")

def validate_method(m: str) -> str:
    m = (m or "").upper().strip()
    if m not in VALID_METHODS:
        raise ValueError(f"Invalid HTTP method '{m}'. Choose from {sorted(VALID_METHODS)}")
    return m

def merge_duplicate_after_update(cfg: dict, target_idx: int):
    eps = cfg.get("endpoints", [])
    if target_idx >= len(eps):
        return
    ep = eps[target_idx]
    key = (ep.get("endpoint", ""), ep.get("method", "GET").upper())
    to_merge = []
    for i, other in enumerate(eps):
        if i == target_idx:
            continue
        if (other.get("endpoint", ""), other.get("method", "GET").upper()) == key:
            to_merge.append(i)

    if not to_merge:
        return

    existing_hosts = set()
    ep.setdefault("backend", [])
    for b in ep["backend"]:
        for h in b.get("host", []):
            existing_hosts.add(h)

    for i in reversed(to_merge):
        other = eps[i]
        for b in other.get("backend", []):
            hosts = b.get("host", []) or []
            if any(h in existing_hosts for h in hosts):
                continue
            ep["backend"].append(b)
            for h in hosts:
                existing_hosts.add(h)
        if isinstance(other.get("extra_config"), dict):
            ep.setdefault("extra_config", {})
            for k, v in other["extra_config"].items():
                ep["extra_config"].setdefault(k, v)
        eps.pop(i)

def main():
    print(f"📂 repo root: {ROOT}")
    SERVICES_DIR.mkdir(parents=True, exist_ok=True)

    # 1) Enter and resolve service name (autocorrect applied silently)
    known = known_hostnames()
    if known:
        print("Available services:", ", ".join(sorted(known)))
    service_in = ask_required("Enter your service name")
    service = autocorrect_service(service_in, known) if known else hostname_from_url(service_in)

    path, cfg = load_service_config(service)

    # 2) Filter endpoints
    key = ask("Enter a search key to filter endpoints (press Enter to list all)", allow_empty=True)
    matches = list_matches(cfg, key)
    if not matches:
        print("ℹ️ No endpoints matched that key.")
        sys.exit(0)

    show_matches(matches)
    sel = choose_index(len(matches))
    ep_index, ep_obj = matches[sel]

    current_path = ep_obj.get("endpoint", "")
    current_method = ep_obj.get("method", "GET").upper()
    print(f"\n📝 Selected: {current_method} {current_path}")

    # 3) New values (defaults to current)
    new_path = ask("Enter new endpoint path", default=current_path)
    new_method = validate_method(ask("Enter new HTTP method", default=current_method))

    # 4) Apply update
    changed = False
    if new_path != current_path:
        ep_obj["endpoint"] = new_path
        changed = True
    if new_method != current_method:
        ep_obj["method"] = new_method
        changed = True

    # keep backends in sync
    ep_obj.setdefault("backend", [])
    for b in ep_obj["backend"]:
        if b.get("url_pattern") != new_path:
            b["url_pattern"] = new_path
            changed = True

    if not changed:
        print("ℹ️ No changes detected.")
        sys.exit(0)

    # 5) Merge duplicates if new (endpoint, method) collides
    merge_duplicate_after_update(cfg, ep_index)

    # 6) Save
    dump_json_file(path, cfg)
    print(f"✅ Updated {path.name}: {current_method} {current_path} → {new_method} {new_path}")
   

if __name__ == "__main__":
    main()
