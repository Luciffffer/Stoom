#!/usr/bin/env python3
"""
Publisher script om pipeline te testen:
RabbitMQ -> Logstash -> Elasticsearch
"""

import pika
import json
import sys
import time
import os
from datetime import datetime

try:
    import requests
except ImportError:
    print("requests module niet gevonden. Installeer met: pip install requests")
    requests = None

RABBIT_HOST = os.getenv("RABBIT_HOST", "localhost")
RABBIT_PORT = int(os.getenv("RABBIT_PORT", "5672"))
RABBIT_USER = os.getenv("RABBIT_USER", "user")
RABBIT_PASSWORD = os.getenv("RABBIT_PASSWORD", "password")
ES_HOST = os.getenv("ELASTICSEARCH_HOST", "http://localhost:9200")
ES_USER = os.getenv("ELASTIC_USER")
ES_PASSWORD = os.getenv("ELASTIC_PASSWORD")

QUEUE = "analytics_queue"
EXCHANGE = "game.events"
ROUTING_KEY = "game.finished"

ES_AUTH = (ES_USER, ES_PASSWORD) if ES_USER and ES_PASSWORD else None

def now_dateTime():

    return datetime.now().isoformat()

def get_connection():
    credentials = pika.PlainCredentials(RABBIT_USER, RABBIT_PASSWORD)
    return pika.BlockingConnection(
        pika.ConnectionParameters(
            host=RABBIT_HOST,
            port=RABBIT_PORT,
            credentials=credentials
        )
    )


# ---------------------------------------------------------
# VALID EVENT
# ---------------------------------------------------------
def send_game_finished_event(session_id=None):
    connection = get_connection()
    channel = connection.channel()

    # Gebruik unieke session_id voor verificatie
    if session_id is None:
        session_id = f"test-{int(time.time())}"

    # Voorbeeld game.finished event
    event = {
        "event_type": "game.finished",
        "timestamp": now_dateTime(),
        "session_id": session_id,
        "game": {
            "id": "uuid-game-1",
            "name": "Tic Tac Teen",
            "genre": ["board game", "easy"]
        },
        "start_time": now_dateTime(),
        "end_time": now_dateTime(),
        "users": [
            { "user": { "id": "uuid-001" }, "result": "win" },
            { "user": { "id": "uuid-002" }, "result": "lose" }
        ]
    }

    channel.basic_publish(
        exchange=EXCHANGE,
        routing_key=ROUTING_KEY,
        body=json.dumps(event),
        properties=pika.BasicProperties(
            content_type="application/json"
        )
    )

    print("Game finished event verzonden:", json.dumps(event, indent=2))
    connection.close()
    return session_id


# ---------------------------------------------------------
# INVALID JSON (bewust fout)
# ---------------------------------------------------------
def send_invalid_json():
    connection = get_connection()
    channel = connection.channel()

    invalid_body = {
    "session_id": "88772",
    "game": {"id": "uuid-game-1", "name": "chess", "genre": ["board game", "hard"]}
}  # bevat geen timestamp

    channel.basic_publish(
        exchange=EXCHANGE,
        routing_key=ROUTING_KEY,
        body=json.dumps(invalid_body) ,
        properties=pika.BasicProperties(
            content_type="application/json"
        )
    )

    print("[WARN] Invalid JSON verzonden:", invalid_body)
    connection.close()


def verify_event_in_elasticsearch(session_id, max_wait=60):
    """Verify dat event in Elasticsearch is aangekomen"""
    if not requests:
        print("[WARN] Kan Elasticsearch niet checken (requests module ontbreekt)")
        return False
    
    print(f"\n3) Wachten tot event in Elasticsearch verschijnt (max {max_wait}s)...")
    
    start_time = time.time()
    while time.time() - start_time < max_wait:
        try:
            query = {
                "query": {
                    "match": {
                        "session_id": session_id
                    }
                }
            }
            
            response = requests.post(
                f"{ES_HOST}/_search",
                json=query,
                headers={"Content-Type": "application/json"},
                auth=ES_AUTH,
                timeout=5
            )
            
            if response.status_code == 200:
                data = response.json()
                hits = data.get("hits", {}).get("hits", [])
                
                if hits:
                    elapsed = int(time.time() - start_time)
                    print(f"[PASS] Event gevonden in Elasticsearch na {elapsed}s!")
                    event = hits[0]["_source"]
                    print(f"   Index: {hits[0]['_index']}")
                    print(f"   Event type: {event.get('event_type')}")
                    if "@timestamp" in event:
                        print(f"   Pipeline verwerkt: [OK] (@timestamp aanwezig)")
                    return True
            
            time.sleep(2)
            print(".", end="", flush=True)
            
        except Exception as e:
            print(f"\n[WARN] Fout bij checken Elasticsearch: {e}")
            time.sleep(2)
    
    print(f"\n[FAIL] Event NIET gevonden in Elasticsearch na {max_wait}s")
    return False


if __name__ == "__main__":
    # Check of we in test mode draaien (voor CI/CD)
    test_mode = "--verify" in sys.argv or os.getenv("CI") == "true"
    
    print("=" * 60)
    print("RABBITMQ PIPELINE TEST")
    print("=" * 60)
    
    print("\n1) Geldig event sturen")
    session_id = send_game_finished_event()

    print("\n2) Ongeldig JSON sturen")
    send_invalid_json()

    # In test mode: verificeer dat event doorkomt
    if test_mode:
        if verify_event_in_elasticsearch(session_id):
            print("\n" + "=" * 60)
            print("[PASS] INTEGRATION TEST GESLAAGD")
            print("=" * 60)
            sys.exit(0)
        else:
            print("\n" + "=" * 60)
            print("[FAIL] INTEGRATION TEST GEFAALD")
            print("=" * 60)
            sys.exit(1)
    else:
        print("\nKlaar. Check Logstash en Elasticsearch.")
        print("Tip: Gebruik --verify om automatisch te checken of event aankomt")
