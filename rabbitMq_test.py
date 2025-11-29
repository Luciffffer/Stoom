#!/usr/bin/env python3
"""
Publisher script om pipeline te testen:
RabbitMQ -> Logstash -> Elasticsearch
"""

import pika
import json
from datetime import datetime

RABBIT_HOST = "localhost"
RABBIT_PORT = 5672
QUEUE = "analytics_queue"
EXCHANGE = "analytics_exchange"
ROUTING_KEY = "analytics"  # Moet matchen met binding in definitions.json

def now_dateTime():

    return datetime.now().isoformat()

def get_connection():
    credentials = pika.PlainCredentials('user', 'password')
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
def send_game_finished_event():
    connection = get_connection()
    channel = connection.channel()

    # Voorbeeld game.finished event
    event = {
        "event_type": "game.finished",
        "timestamp": now_dateTime(),
        "session_id": "88772",
        "game": {
            "id": "uuid-game-1",
            "name": "tic tac toe",
            "genre": "board game"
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
        routing_key=ROUTING_KEY,  # Gebruik "analytics" zoals in definitions.json binding
        body=json.dumps(event),
        properties=pika.BasicProperties(
            content_type="application/json"
        )
    )

    print("✅ Game finished event verzonden:", json.dumps(event, indent=2))
    connection.close()


# ---------------------------------------------------------
# INVALID JSON (bewust fout)
# ---------------------------------------------------------
def send_invalid_json():
    connection = get_connection()
    channel = connection.channel()

    invalid_body = {
    "session_id": "88772",
    "game": {"id": "uuid-game-1", "name": "tic tac toe", "genre": "board game"}
}  # bevat geen timestamp

    channel.basic_publish(
        exchange=EXCHANGE,
        routing_key=ROUTING_KEY,  # Gebruik "analytics" zoals in definitions.json binding
        body=json.dumps(invalid_body) ,
        properties=pika.BasicProperties(
            content_type="application/json"
        )
    )

    print("⚠️  Invalid JSON verzonden:", invalid_body)
    connection.close()


if __name__ == "__main__":
    print("1) Geldig event sturen")
    send_game_finished_event()

    print("\n2) Ongeldig JSON sturen")
    send_invalid_json()

    print("\n🎉 Klaar. Check Logstash en Elasticsearch.")
