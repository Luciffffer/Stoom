#!/usr/bin/env python3
"""
ELK Stack Initializer
Laadt: ingest pipelines, transforms, dashboards
Data wordt gegenereerd door aparte data-generator container
"""

import os, sys, time, json, glob, requests

ES = os.getenv("ELASTICSEARCH_HOST", "http://elasticsearch:9200")
KIBANA = os.getenv("KIBANA_HOST", "http://kibana:5601")
ES_USER = os.getenv("ELASTIC_USER")
ES_PASS = os.getenv("ELASTIC_PASSWORD")
AUTH = (ES_USER, ES_PASS) if ES_USER and ES_PASS else None

def log(msg): print(f"[init] {msg}", flush=True)

def wait_for_services():
    log("Wachten op services...")
    for _ in range(60):
        try:
            r = requests.get(f"{ES}/_cluster/health", auth=AUTH, timeout=5)
            if r.ok:
                break
        except: pass
        time.sleep(5)
    else:
        return False

    for _ in range(60):
        try:
            r = requests.get(f"{KIBANA}/api/status", timeout=5)
            if r.ok:
                return True
        except: pass
        time.sleep(5)
    return False

def load_ingest_pipelines(path="/usr/share/elasticsearch/ingest_pipelines"):
    if not os.path.exists(path): return
    log("Laden ingest pipelines...")
    for f in sorted(glob.glob(f"{path}/*.json")):
        name = os.path.basename(f).replace(".json", "")
        with open(f) as file:
            body = json.load(file)
        r = requests.put(f"{ES}/_ingest/pipeline/{name}", auth=AUTH, json=body)
        if r.ok:
            log(f"  ✓ {name}")
        else:
            log(f"  ✗ {name} [{r.status_code}] {r.text[:200]}")

def load_transforms(path="/usr/share/elasticsearch/transforms"):
    if not os.path.exists(path): return
    log("Laden transforms...")
    for f in sorted(glob.glob(f"{path}/*.json")):
        with open(f) as file:
            body = json.load(file)
        tid = body.pop("id", os.path.basename(f).replace(".json", ""))
        for k in ["authorization", "version", "create_time"]: body.pop(k, None)

        # Check of transform bestaat
        if requests.get(f"{ES}/_transform/{tid}", auth=AUTH).ok:
            log(f"  ⊘ {tid} (bestaat al, wordt opnieuw aangemaakt)")
            # Stop de transform
            requests.post(f"{ES}/_transform/{tid}/_stop?force=true&wait_for_completion=true", auth=AUTH)
            # Verwijder de transform
            requests.delete(f"{ES}/_transform/{tid}", auth=AUTH)
            # Wacht even
            time.sleep(2)

        # Maak nieuwe transform aan
        r = requests.put(f"{ES}/_transform/{tid}", auth=AUTH, json=body)
        if r.ok:
            requests.post(f"{ES}/_transform/{tid}/_start", auth=AUTH)
            log(f"  ✓ {tid}")
        else:
            log(f"  ✗ {tid} [{r.status_code}] {r.text[:200]}")

def import_dashboards(path="/usr/share/kibana/saved_objects"):
    if not os.path.exists(path): return
    log("Importeren dashboards...")

    # Import volgorde: data_views eerst (referenties voor dashboards), daarna dashboards
    files = []
    dv_root = os.path.join(path, 'data_views')
    dash_root = os.path.join(path, 'dashboard')
    if os.path.isdir(dv_root):
        for root, _, fs in os.walk(dv_root):
            for f in fs:
                if f.endswith('.ndjson'):
                    files.append(os.path.join(root, f))
    if os.path.isdir(dash_root):
        for root, _, fs in os.walk(dash_root):
            for f in fs:
                if f.endswith('.ndjson'):
                    files.append(os.path.join(root, f))

    # Fallback: alles onder path
    if not files:
        for root, _, fs in os.walk(path):
            for f in fs:
                if f.endswith('.ndjson'):
                    files.append(os.path.join(root, f))

    for full in files:
        f = os.path.basename(full)
        with open(full, 'rb') as file:
            r = requests.post(
                f"{KIBANA}/api/saved_objects/_import?overwrite=true",
                headers={"kbn-xsrf": "true"},
                files={"file": (f, file, "application/ndjson")}
            )
        if r.ok:
            log(f"  ✓ {f}")
        else:
            log(f"  ✗ {f} [{r.status_code}] {r.text[:200]}")

if __name__ == "__main__":
    log("=" * 40)
    if not wait_for_services():
        log("Services niet beschikbaar")
        sys.exit(1)
    time.sleep(5)
    load_ingest_pipelines()
    load_transforms()
    import_dashboards()
    log("=" * 40)
    log("Setup compleet!")
    log("Data generator container zal nu starten...")
    log("=" * 40)
