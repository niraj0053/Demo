#!/usr/bin/env python3
"""
endpoint_check.py

Compares Swagger/OpenAPI endpoints with Krakend service JSON endpoints.
- Asks for service name and Swagger URL
- Ignores internal Springwolf endpoints by default
- Normalizes paths so leading slashes ("/") don't cause false mismatches
- Works when this script lives in `scripts/` and service JSONs live in `../services/`

Usage:
  python3 check_api_mapping.py
"""

import json
import os
import re
import sys
from typing import Dict, Iterable, List, Set, Tuple

try:
    import requests
except Exception as e:
    print("ERROR: 'requests' is required. Install with: pip install requests")
    sys.exit(1)

# ---- Config ----
EXCLUDE_PREFIXES = ["/springwolf/"]  # skip these swagger paths (prefix-based)
HTTP_METHODS = {"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"}


def services_dir_from_here() -> str:
    """Return the absolute path to ../services relative to this script file."""
    return os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "services"))


def find_service_file(service_name: str) -> str:
    """Find the Krakend service JSON file in ../services/ based on service name."""
    sdir = services_dir_from_here()
    if not os.path.isdir(sdir):
        raise FileNotFoundError(f"Services directory not found: {sdir}")
    for fname in os.listdir(sdir):
        if fname.startswith(f"krakend_{service_name}-service") and fname.endswith(".json"):
            return os.path.join(sdir, fname)
    raise FileNotFoundError(f"No service JSON found for: {service_name} in {sdir}")


def load_json(path: str) -> Dict:
    with open(path, "r", encoding="utf-8") as f:
        return json.load(f)


def fetch_swagger(swagger_url: str) -> Dict:
    """Load swagger either from http(s) or a local file path."""
    if swagger_url.lower().startswith(("http://", "https://")):
        r = requests.get(swagger_url, timeout=30)
        r.raise_for_status()
        return r.json()
    # local file
    if not os.path.exists(swagger_url):
        raise FileNotFoundError(f"Swagger source not found: {swagger_url}")
    return load_json(swagger_url)


def strip_query_fragment(path: str) -> str:
    """Remove any ?query or #fragment from a path."""
    p = path.split("?", 1)[0]
    p = p.split("#", 1)[0]
    return p


def normalize_path(path: str) -> str:
    """
    Normalize API path for robust comparison:
    - Ensure it's a string
    - Trim whitespace
    - Remove query/fragment
    - Collapse multiple slashes
    - Remove *leading* slash for canonical comparison
      (treat '/foo', 'foo', and '/foo/' equivalently)
    - Remove trailing slash (unless path is '/')
    """
    if path is None:
        return ""
    p = str(path).strip()
    p = strip_query_fragment(p)
    # collapse duplicate slashes
    p = re.sub(r"/{2,}", "/", p)
    # remove trailing slash (except if it's exactly "/")
    if len(p) > 1 and p.endswith("/"):
        p = p[:-1]
    # remove leading slash for comparison (this addresses "escape the / from the starting of the api")
    if p.startswith("/"):
        p = p[1:]
    return p


def swagger_endpoints(swagger: Dict) -> Set[str]:
    result: Set[str] = set()
    paths = swagger.get("paths", {})
    for raw_path, methods in paths.items():
        if any(str(raw_path).startswith(prefix) for prefix in EXCLUDE_PREFIXES):
            continue
        canon_path = normalize_path(raw_path)
        if not isinstance(methods, dict):
            continue
        for mkey in methods.keys():
            method = str(mkey).upper()
            if method == "GET":  # 🚫 skip GET
                continue
            if method in HTTP_METHODS:
                result.add(f"{method} {canon_path}")
    return result


def krakend_endpoints(krakend: Dict) -> Set[str]:
    result: Set[str] = set()
    for ep in krakend.get("endpoints", []):
        method = str(ep.get("method", "GET")).upper()
        if method == "GET":  # 🚫 skip GET
            continue
        url = ep.get("endpoint") or ""
        canon_path = normalize_path(url)
        if canon_path:
            result.add(f"{method} {canon_path}")
    return result


def pretty(endpoint_key: str) -> str:
    """Pretty print an endpoint key like 'GET customermgmt/foo' with a leading slash for readability."""
    try:
        method, path = endpoint_key.split(" ", 1)
    except ValueError:
        return endpoint_key
    # re-add leading slash for display
    display_path = "/" + path if not path.startswith("/") else path
    return f"{method} {display_path}"


def main():
    print("API Mapping Checker\n--------------------")
    service_name = input("Enter service name (e.g., customermgmt): ").strip()
    swagger_src = input("Enter Swagger URL or file (e.g., http://localhost:8081/v3/api-docs): ").strip()

    try:
        # Load Krakend service JSON
        service_file = find_service_file(service_name)
        kr_json = load_json(service_file)

        # Load Swagger JSON
        sw_json = fetch_swagger(swagger_src)

        # Build comparable sets
        sw_set = swagger_endpoints(sw_json)
        kr_set = krakend_endpoints(kr_json)

        missing = sorted(sw_set - kr_set)  # in swagger but not in krakend
        extra = sorted(kr_set - sw_set)    # in krakend but not in swagger

        print("\nSummary")
        print("-------")
        print(f"Swagger endpoints (filtered): {len(sw_set)}")
        print(f"Krakend endpoints:           {len(kr_set)}")

        if missing:
            print("\n⚠️  Missing in Krakend (present in Swagger):")
            for ep in missing:
                print(" -", pretty(ep))
        else:
            print("\n✅ All Swagger endpoints are mapped in Krakend JSON.")

        if extra:
            print("\nℹ️ Present in Krakend but not in Swagger:")
            for ep in extra:
                print(" -", pretty(ep))

        print("\nDone.")

    except Exception as e:
        print(f"Error: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()