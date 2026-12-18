#!/usr/bin/env python3
from difflib import get_close_matches
from urllib.parse import urlparse
from utils import (
    ROOT, SERVICES_DIR,
    load_json_file, dump_json_file, ensure_root_defaults
)

VALID_METHODS = {"GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"}
DEFAULT_PORT = "8080"
DEFAULT_SCHEME = "http"

DEFAULT_EXTRA_CONFIG = {
    "auth/validator": {
        "alg": "RS256",
        "jwk_url": "http://keycloak:8080/realms/ewallet/protocol/openid-connect/certs",
        "disable_jwk_security": True
    },
    "validation/cel": [
        {
            "check_expr": (
                "req_headers['X-Geolocation-Latitude'].size() > 0 && "
                "req_headers['X-Geolocation-Longitude'].size() > 0 && "
                "req_headers['X-Client-Id'].size() > 0"
            )
        }
    ],
    "qos/ratelimit/router": {
        "client_max_rate": 100,
        "client_capacity": 100,
        "every": "1m",
        "strategy": "header",
        "key": "X-Original-Forwarded-For"
    }
}

def ask(prompt, default=None):
    s = input(f"{prompt}{f' [{default}]' if default else ''}: ").strip()
    return s or (default if default is not None else "")

def hostname_from_url(url: str) -> str:
    if url.startswith("http://") or url.startswith("https://"):
        net = urlparse(url).netloc
        return net.split(":")[0]
    return url.split(":")[0].strip("/")

def to_host_url(service_or_url: str) -> str:
    host = hostname_from_url(service_or_url.strip())
    return f"{DEFAULT_SCHEME}://{host}:{DEFAULT_PORT}"

def known_hostnames() -> set:
    names = set()
    for p in (SERVICES_DIR.glob("krakend_*.json")):
        cfg = load_json_file(p)
        if cfg is None:
            continue
        for ep in cfg.get("endpoints", []):
            for b in ep.get("backend", []):
                for h in b.get("host", []):
                    names.add(hostname_from_url(h))
    return names

def autocorrect(service_input: str, known: set, cutoff=0.75) -> str:
    host = hostname_from_url(service_input)
    if host in known:
        return host
    m = get_close_matches(host, list(known), n=1, cutoff=cutoff)
    if m:
        print(f"🔎 Auto-corrected '{host}' → '{m[0]}'")
        return m[0]
    print(f"ℹ️ No close match for '{host}'. Using as-is.")
    return host

def load_or_create_service_file(service: str):
    SERVICES_DIR.mkdir(parents=True, exist_ok=True)
    path = SERVICES_DIR / f"krakend_{service}.json"
    cfg = load_json_file(path)
    if cfg is None:
        cfg = {
            "$schema": "https://www.krakend.io/schema/v3.json",
            "version": 3,
            "name": service,
            "timeout": "30000ms",
            "cache_ttl": "300s",
            "output_encoding": "json",
            "endpoints": []
        }
    ensure_root_defaults(cfg)
    return path, cfg

def find_endpoint(cfg: dict, endpoint: str, method: str):
    for i, ep in enumerate(cfg.get("endpoints", [])):
        if ep.get("endpoint") == endpoint and ep.get("method", "GET").upper() == method.upper():
            return i, ep
    return None, None

def get_available_services():
    """Get list of available services from the services directory"""
    services = []
    for path in SERVICES_DIR.glob("krakend_*.json"):
        # Extract service name from filename (remove krakend_ prefix and .json suffix)
        service_name = path.stem.replace("krakend_", "")
        services.append(service_name)
    return sorted(services)

def main():
    print(f"📂 repo root: {ROOT}")
    known = known_hostnames()
    available_services = get_available_services()
    
    if available_services:
        print("📌 Available services:")
        for i, service in enumerate(available_services, 1):
            print(f"  {i}. {service}")
        print()
    
    if known:
        print("📌 Known service hostnames:", ", ".join(sorted(known)))

    # Ask for service name first
    service_in = ask("Service name (from the list above or enter a new one)")
    service = autocorrect(service_in, known) if known else hostname_from_url(service_in)
    host_url = to_host_url(service)
    
    # Then ask for endpoint
    endpoint = ask("Endpoint (e.g. /customermgmt/person/contactInformation)")
    
    # Finally ask for HTTP method
    method = ask("HTTP method", "GET").upper()
    if method not in VALID_METHODS:
        raise ValueError(f"Invalid method: {method}")

    path, cfg = load_or_create_service_file(service)

    new_backend = {"url_pattern": endpoint, "encoding": "no-op", "host": [host_url]}

    idx, existing = find_endpoint(cfg, endpoint, method)
    if existing:
        existing.setdefault("extra_config", {})
        for k, v in DEFAULT_EXTRA_CONFIG.items():
            existing["extra_config"].setdefault(k, v)
        existing_hosts = {h for b in existing.get("backend", []) for h in b.get("host", [])}
        if host_url not in existing_hosts:
            existing.setdefault("backend", []).append(new_backend)
            print("🔁 Existing endpoint — appended backend.")
        else:
            print("ℹ️ Endpoint already has this backend.")
    else:
        cfg["endpoints"].append({
            "endpoint": endpoint,
            "method": method,
            "output_encoding": "no-op",
            "input_headers": ["*"],
            "extra_config": DEFAULT_EXTRA_CONFIG.copy(),
            "backend": [new_backend]
        })
        print("🆕 Added new endpoint.")

    dump_json_file(path, cfg)

if __name__ == "__main__":
    main()
