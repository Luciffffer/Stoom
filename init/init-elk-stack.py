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

    # Import volgorde: data_views eerst (referenties voor dashboards), daarna dashboards    # Filter: dashboard bestanden mogen alleen dashboard objecten bevatten, geen index-patterns
    
    # Eerst data_views importeren
    dv_root = os.path.join(path, 'data_views')
    if os.path.isdir(dv_root):
        for root, _, fs in os.walk(dv_root):
            for f in fs:
                if f.endswith('.ndjson'):
                    full = os.path.join(root, f)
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
    
    # Dan dashboards importeren (inclusief index-patterns die erin zitten)
    dash_root = os.path.join(path, 'dashboard')
    if os.path.isdir(dash_root):
        for root, _, fs in os.walk(dash_root):
            for f in fs:
                if f.endswith('.ndjson'):
                    full = os.path.join(root, f)
                    # Filter alleen metadata regels eruit, behoud dashboard EN index-pattern objecten
                    filtered_lines = []
                    with open(full, 'r', encoding='utf-8') as file:
                        for line in file:
                            line = line.strip()
                            if not line:
                                continue
                            try:
                                obj = json.loads(line)
                                # Alleen dashboard objecten, GEEN index-patterns (die komen uit data_views/)
                                if obj.get('type') == 'dashboard':
                                    filtered_lines.append(line)
                                elif 'excludedObjects' in obj or 'exportedCount' in obj:
                                    # Skip metadata regels
                                    continue
                            except json.JSONDecodeError:
                                continue
                    
                    # Import als er objecten zijn
                    if filtered_lines:
                        import_content = '\n'.join(filtered_lines)
                        r = requests.post(
                            f"{KIBANA}/api/saved_objects/_import?overwrite=true",
                            headers={"kbn-xsrf": "true"},
                            files={"file": (f, import_content.encode('utf-8'), "application/ndjson")}
                        )
                        if r.ok:
                            # Check response voor eventuele warnings
                            try:
                                resp_data = r.json()
                                if resp_data.get('success') == False or resp_data.get('successCount', 0) == 0:
                                    log(f"  ⚠ {f} (import mogelijk gefaald: {resp_data.get('errors', [])[:1]})")
                                else:
                                    log(f"  ✓ {f}")
                            except:
                                log(f"  ✓ {f}")
                        else:
                            log(f"  ✗ {f} [{r.status_code}] {r.text[:200]}")
                    else:
                        log(f"  ⚠ {f} (geen objecten gevonden)")

    # Fallback: alles onder path (zonder filtering)
    if not os.path.isdir(dv_root) and not os.path.isdir(dash_root):
        for root, _, fs in os.walk(path):
            for f in fs:
                if f.endswith('.ndjson'):
                    full = os.path.join(root, f)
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

def run_data_generator():
    """Run data generator als RUN_GENERATOR=true"""
    if os.getenv("RUN_GENERATOR", "false").lower() != "true":
        log("Data generator overgeslagen (RUN_GENERATOR != true)")
        return False
    
    log("Starten data generator...")
    import subprocess
    result = subprocess.run(["python", "/generate_test_data.py"], capture_output=False)
    if result.returncode == 0:
        log("Data generator voltooid")
        return True
    else:
        log(f"Data generator gefaald met code {result.returncode}")
        return False

if __name__ == "__main__":
    log("=" * 40)
    if not wait_for_services():
        log("Services niet beschikbaar")
        sys.exit(1)
    time.sleep(5)
    
    # 1. Ingest pipelines eerst (nodig voor transforms)
    load_ingest_pipelines()
    
    # 2. Dashboards importeren
    import_dashboards()
    
    # 3. Data genereren (als enabled) - VOOR transforms
    run_data_generator()
    
    # 4. Transforms LAATST laden (zodat ze bestaande data vinden)
    load_transforms()
    
    log("=" * 40)
    log("Setup compleet!")
