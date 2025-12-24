#!/usr/bin/env python3
"""
ELK Init - Lokale Test Versie
Run: python init-elk-stack-local.py
"""

import os, sys, time, json, glob, requests

ES = "http://localhost:9200"
KIBANA = "http://localhost:5601"
# Security uitgeschakeld: geen authenticatie nodig

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PIPELINES = os.path.join(BASE, "elasticsearch", "ingest_pipelines")
TRANSFORMS = os.path.join(BASE, "elasticsearch", "transforms")
DASHBOARDS = os.path.join(BASE, "kibana", "saved_objects")

def log(msg): print(f"[init] {msg}", flush=True)

def wait():
    log("Checking services...")
    try:
        if not requests.get(f"{ES}/_cluster/health", timeout=5).ok:
            log("✗ Elasticsearch niet bereikbaar"); return False
        log("✓ Elasticsearch OK")

        max_wait = 60
        waited = 0
        while waited < max_wait:
            try:
                if requests.get(f"{KIBANA}/api/status", timeout=5).ok:
                    log("✓ Kibana OK")
                    return True
            except:
                pass
            time.sleep(2)
            waited += 2
            if waited % 10 == 0:
                log(f"  Wachten op Kibana... ({waited}s)")

        log("⚠️  Kibana nog niet ready, maar doorgaan...")
        return True
    except Exception as e:
        log(f"✗ Error: {e}"); return False

def load_pipelines():
    if not os.path.exists(PIPELINES): return
    log(f"Pipelines: {PIPELINES}")
    for f in glob.glob(f"{PIPELINES}/*.json"):
        name = os.path.basename(f).replace(".json", "")
        body = json.load(open(f))
        r = requests.put(f"{ES}/_ingest/pipeline/{name}", json=body)
        log(f"  {'✓' if r.ok else '✗'} {name}")

def load_transforms():
    if not os.path.exists(TRANSFORMS): return
    log(f"Transforms: {TRANSFORMS}")
    for f in glob.glob(f"{TRANSFORMS}/*.json"):
        body = json.load(open(f))
        tid = body.pop("id", os.path.basename(f).replace(".json", ""))
        for k in ["authorization", "version", "create_time"]: body.pop(k, None)

        if requests.get(f"{ES}/_transform/{tid}").ok:
            log(f"  ⊘ {tid} (exists)")
            requests.post(f"{ES}/_transform/{tid}/_start")
            continue

        r = requests.put(f"{ES}/_transform/{tid}", json=body)
        if r.ok:
            requests.post(f"{ES}/_transform/{tid}/_start")
        log(f"  {'✓' if r.ok else '✗'} {tid}")

def load_dashboards():
    if not os.path.exists(DASHBOARDS): return
    log(f"Dashboards: {DASHBOARDS}")
    for root, _, files in os.walk(DASHBOARDS):
        for f in files:
            if not f.endswith('.ndjson'): continue
            with open(os.path.join(root, f), 'rb') as file:
                r = requests.post(f"{KIBANA}/api/saved_objects/_import?overwrite=true",
                    headers={"kbn-xsrf": "true"},
                    files={"file": (f, file, "application/ndjson")})
            log(f"  {'✓' if r.ok else '✗'} {f}")

def generate_data():
    """Run generate_test_data.py om events te genereren"""
    import subprocess

    generator_script = os.path.join(BASE, "generate_test_data.py")

    if not os.path.exists(generator_script):
        log("✗ generate_test_data.py niet gevonden")
        return False

    log("Starten data generator...")
    log("  Dit kan enkele minuten duren...")

    try:
        # Run generator script
        result = subprocess.run(
            [sys.executable, generator_script],
            cwd=BASE,
            capture_output=True,
            text=True,
            timeout=600  # 10 minuten timeout
        )

        if result.returncode == 0:
            log("✓ Data generator succesvol afgerond")
            # Toon laatste regels van output
            output_lines = result.stdout.strip().split('\n')
            for line in output_lines[-5:]:  # Laatste 5 regels
                if line.strip():
                    log(f"  {line}")
            return True
        else:
            log(f"✗ Data generator gefaald (exit code: {result.returncode})")
            if result.stderr:
                log(f"  Error: {result.stderr[:200]}")
            return False

    except subprocess.TimeoutExpired:
        log("✗ Data generator timeout (>10 min)")
        return False
    except Exception as e:
        log(f"✗ Fout bij runnen generator: {e}")
        return False


if __name__ == "__main__":
    log("=" * 40)
    if not wait(): sys.exit(1)
    load_pipelines()
    load_transforms()
    load_dashboards()
    generate_data()
    log("=" * 40)
    log("Done!")
