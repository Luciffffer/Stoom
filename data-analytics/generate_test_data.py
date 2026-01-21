#!/usr/bin/env python3
"""
Data Generator voor Gaming Platform
Genereert realistische events voor analytics
"""

import pika
import json
import random
import uuid
import os
from datetime import datetime, timedelta
from typing import List, Dict
from collections import defaultdict

# =============================================================================
# CONFIGURATIE
# =============================================================================

RABBIT_HOST = os.getenv("RABBIT_HOST", "localhost")
RABBIT_PORT = int(os.getenv("RABBIT_PORT", "5672"))
RABBIT_USER = os.getenv("RABBIT_USER", "user")
RABBIT_PASSWORD = os.getenv("RABBIT_PASSWORD", "password")

GAME_EXCHANGE = "game.events"
USER_EXCHANGE = "user.events"
PLATFORM_EXCHANGE = "platform.events"

# Games met genre als array
GAMES = [
    {"id": "tictactoe", "name": "Tic Tac Teen", "genre": ["board game", "easy"]},
    {"id": "chess", "name": "Chess", "genre": ["board game", "hard"]},
    {"id": "sudoku", "name": "Sudoku", "genre": ["puzzle", "medium"]},
]

# Achievement IDs
ACHIEVEMENTS = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10"]

START_DATE = datetime(2025, 1, 1)
END_DATE = datetime(2025, 12, 31)

# Vakantieperiodes (hoge activiteit)
VACATIONS = [
    # Zomervakantie
    (datetime(2025, 8, 1), datetime(2025, 8, 31)),
    # Kerst periode
    (datetime(2025, 12, 1), datetime(2025, 12, 31))
]

# =============================================================================
# GEBRUIKER TYPES
# =============================================================================

USER_TYPES = {
    "loyale_spelers": {
        "count": 200,
        "base_retention": 0.80,
    },
    "geen_geduld": {
        "count": 300,
        "base_retention": 0.60,
        "drops_after": 7
    },
    "opgevers": {
        "count": 400,
        "base_retention": 0.10,
        "drops_after": 3
    },
    "vakantie_genieters": {
        "count": 100,
        "base_retention": 0.05,
        "vacation_boost": 20.0
    }
}

# =============================================================================
# RETENTION CURVE + SEASONAL PATTERNS
# =============================================================================

def get_retention_multiplier(days_since_registration: int) -> float:
    if days_since_registration <= 4:
        return 1.5
    elif days_since_registration <= 20:
        progress = (days_since_registration - 4) / 16.0
        return 1.5 - (0.7 * progress)
    elif days_since_registration <= 30:
        progress = (days_since_registration - 20) / 10.0
        return 0.8 + (0.2 * progress)
    else:
        return 1.0

def get_seasonal_multiplier(date: datetime) -> float:
    month = date.month
    day = date.day

    # Januari: Examenperiode (lage activiteit)
    if month == 1:
        return 0.6

    # Februari: Post-examen herstel
    elif month == 2:
        # Van 0.8x begin februari naar 1.2x eind februari
        progress = day / 28.0
        return 0.8 + (0.4 * progress)

    # Maart: Post-examen boost
    elif month == 3:
        return 1.3

    # April: Nog steeds actief
    elif month == 4:
        # Van 1.3x begin april naar 1.0x eind april
        progress = day / 30.0
        return 1.3 - (0.3 * progress)

    # Mei: Start examenperiode (dalend)
    elif month == 5:
        # Van 1.0x begin mei naar 0.15x eind mei
        progress = day / 31.0
        return 1.0 - (0.85 * progress)

    # Juni: Volop examens (extreem laag)
    elif month == 6:
        return 0.08

    # Juli: Einde examens maar nog steeds laag
    elif month == 7:
        return 0.12

    # Augustus: Zomervakantie (wordt afgehandeld door is_vacation)
    # September: Terug naar school (normaal)
    elif month == 9:
        return 1.0

    # Oktober-November: Herfst stabiel (normaal)
    elif month in [10, 11]:
        return 1.0

    # December: Kerstvakantie (wordt afgehandeld door is_vacation)
    else:
        return 1.0

def is_vacation(date: datetime) -> bool:
    return any(start <= date <= end for start, end in VACATIONS)

# =============================================================================
# RABBITMQ
# =============================================================================

def get_connection():
    credentials = pika.PlainCredentials(RABBIT_USER, RABBIT_PASSWORD)
    return pika.BlockingConnection(
        pika.ConnectionParameters(host=RABBIT_HOST, port=RABBIT_PORT, credentials=credentials)
    )

def declare_topology(channel):
    # declare fanout topic exchanges and durable queue, bind routing keys we use
    channel.exchange_declare(exchange=GAME_EXCHANGE, exchange_type='topic', durable=True)
    channel.exchange_declare(exchange=USER_EXCHANGE, exchange_type='topic', durable=True)
    channel.exchange_declare(exchange=PLATFORM_EXCHANGE, exchange_type='topic', durable=True)
    channel.queue_declare(queue='analytics.queue', durable=True)
    # bind all used routing keys to the queue so Logstash can consume a single queue
    routing_keys = [
        'user.registered', 'user.login', 'user.logged.out', 'friend.added',
        'game.started', 'game.finished', 'achievement.unlocked',
        'platform.gamepage.visit', 'platform.payment'
    ]
    for rk in routing_keys:
        channel.queue_bind(queue='analytics.queue', exchange=GAME_EXCHANGE, routing_key=rk)
        channel.queue_bind(queue='analytics.queue', exchange=USER_EXCHANGE, routing_key=rk)
        channel.queue_bind(queue='analytics.queue', exchange=PLATFORM_EXCHANGE, routing_key=rk)

def publish_event(channel, exchange: str, routing_key: str, event: Dict):
    channel.basic_publish(
        exchange=exchange,
        routing_key=routing_key,
        body=json.dumps(event),
        properties=pika.BasicProperties(content_type="application/json", delivery_mode=2)
    )

# =============================================================================
# DATA GENERATIE
# =============================================================================

def get_registration_weight(date: datetime) -> float:
    weights = {1: 0.5, 2: 1.5, 3: 1.5, 4: 1.5, 5: 0.5, 6: 0.5, 7: 0.5,
               8: 2.0, 9: 1.3, 10: 1.0, 11: 1.0, 12: 1.8}
    return weights.get(date.month, 1.0)

def generate_users() -> List[Dict]:
    users = []

    # Pre-calculate weighted dates voor registraties
    weighted_dates = []
    for day in range((END_DATE - START_DATE).days + 1):
        reg_date = START_DATE + timedelta(days=day)
        weight = get_registration_weight(reg_date)
        weighted_dates.extend([reg_date] * int(weight * 10))

    for user_type, config in USER_TYPES.items():
        for _ in range(config["count"]):
            users.append({
                "id": str(uuid.uuid4()),
                "type": user_type,
                "config": config,
                "registration_date": random.choice(weighted_dates),
                "friends": [],
                "visited_games": [],
                "owned_games": []
            })

    return users

def should_play_today(user: Dict, date: datetime) -> bool:
    if date < user["registration_date"]:
        return False

    config = user["config"]
    days_since_reg = (date - user["registration_date"]).days

    # Users die al hebben "gedropped"
    if "drops_after" in config and days_since_reg > config["drops_after"]:
        if is_vacation(date):
            return random.random() < 0.75
        # Tijdens examens: bijna niemand actief
        if date.month in [5, 6, 7]:
            return random.random() < 0.02
        return random.random() < 0.12

    # Bereken probability op basis van retention curve en seizoen
    probability = config["base_retention"]
    probability *= get_retention_multiplier(days_since_reg)
    probability *= get_seasonal_multiplier(date)

    # Vacation boost
    if is_vacation(date):
        if "vacation_boost" in config:
            probability *= config["vacation_boost"]
        else:
            probability *= 4.0
        probability = max(probability, 0.75)

    # Weekend boost
    if date.weekday() >= 5:
        probability *= 2.5

    # Minimale baseline per user type
    baseline = {"loyale_spelers": 0.35, "geen_geduld": 0.15}.get(user["type"], 0.10)

    # Tijdens examens: veel lagere baseline
    if date.month == 6:
        baseline *= 0.15
    elif date.month in [5, 7]:
        baseline *= 0.25

    probability = max(probability, baseline)

    return random.random() < min(probability, 1.0)

def generate_session(user: Dict, date: datetime, channel, opponent_cache: Dict):
    # Login
    login_time = date.replace(
        hour=random.randint(10, 22),
        minute=random.randint(0, 59),
        second=random.randint(0, 59)
    )

    publish_event(channel, USER_EXCHANGE, "user.login", {
        "event_type": "user.login",
        "timestamp": login_time.isoformat() + "Z",
        "user": {"id": user["id"]}
    })

    current_time = login_time

    # Gamepage bezoeken (browsing)
    if not user["owned_games"] or random.random() < 0.3:
        for _ in range(random.randint(1, 4)):
            game = random.choice(GAMES)
            if game["id"] not in user["visited_games"]:
                user["visited_games"].append(game["id"])

            publish_event(channel, PLATFORM_EXCHANGE, "platform.gamepage.visit", {
                "event_type": "gamepage.visit",
                "timestamp": current_time.isoformat() + "Z",
                "user": {"id": user["id"]},
                "game": game
            })
            current_time += timedelta(minutes=random.randint(2, 10))

    # Game kopen
    if user["visited_games"] and (not user["owned_games"] or random.random() < 0.2):
        available = [gid for gid in user["visited_games"] if gid not in user["owned_games"]]
        if not available:
            available = user["visited_games"]

        if available and random.random() < 0.5:
            game_id = random.choice(available)
            game = next((g for g in GAMES if g["id"] == game_id), None)

            if game and game_id not in user["owned_games"]:
                user["owned_games"].append(game_id)
                publish_event(channel, PLATFORM_EXCHANGE, "platform.payment", {
                    "event_type": "payment.made",
                    "timestamp": current_time.isoformat() + "Z",
                    "user": {"id": user["id"]},
                    "game": game,
                    "amount": round(random.uniform(2.99, 9.99), 2)
                })
                current_time += timedelta(minutes=random.randint(1, 5))

    # Games spelen
    games_played = 0
    if user["owned_games"]:
        # Tijdens examens: minder games per sessie
        max_games = 2 if date.month in [5, 6, 7] else 4
        for _ in range(random.randint(1, max_games)):
            game_id = random.choice(user["owned_games"])
            game = next((g for g in GAMES if g["id"] == game_id), None)

            if not game or not opponent_cache.get(game_id):
                continue

            opponent = random.choice(opponent_cache[game_id])
            match_id = str(uuid.uuid4())

            # Game started
            publish_event(channel, GAME_EXCHANGE, "game.started", {
                "event_type": "game.started",
                "timestamp": current_time.isoformat() + "Z",
                "match_id": match_id,
                "game": game,
                "users": [{"user": {"id": user["id"]}}, {"user": {"id": opponent["id"]}}]
            })

            # Game finished
            game_duration = random.randint(200, 900)
            end_time = current_time + timedelta(seconds=game_duration)

            rand = random.random()
            if rand < 0.7:
                user_result = random.choice(["win", "lose"])
                opponent_result = "lose" if user_result == "win" else "win"
            elif rand < 0.9:
                user_result = opponent_result = "draw"
            else:
                user_result, opponent_result = "abandoned", "win"

            publish_event(channel, GAME_EXCHANGE, "game.finished", {
                "event_type": "game.finished",
                "timestamp": end_time.isoformat() + "Z",
                "match_id": match_id,
                "game": game,
                "start_time": current_time.isoformat() + "Z",
                "end_time": end_time.isoformat() + "Z",
                "users": [
                    {"user": {"id": user["id"]}, "result": user_result},
                    {"user": {"id": opponent["id"]}, "result": opponent_result}
                ]
            })

            # Achievement (10% kans)
            if random.random() < 0.1:
                publish_event(channel, GAME_EXCHANGE, "achievement.unlocked", {
                    "event_type": "achievement.unlocked",
                    "timestamp": end_time.isoformat() + "Z",
                    "user": {"id": user["id"]},
                    "game": game,
                    "achievement_id": random.choice(ACHIEVEMENTS)
                })

            current_time = end_time + timedelta(minutes=random.randint(2, 5))
            games_played += 1

    # Friend toevoegen
    if random.random() < 0.15 and len(user["friends"]) < 10:
        all_potential = [u for opponents in opponent_cache.values() for u in opponents]
        potential = [u for u in all_potential if u["id"] != user["id"] and u["id"] not in user["friends"]]

        if potential:
            friend = random.choice(potential)
            user["friends"].append(friend["id"])
            publish_event(channel, USER_EXCHANGE, "friend.added", {
                "event_type": "friend.added",
                "timestamp": current_time.isoformat() + "Z",
                "user": {"id": user["id"]},
                "friend_id": friend["id"]
            })

    # Logout
    logout_time = current_time + timedelta(minutes=random.randint(5, 30))
    publish_event(channel, USER_EXCHANGE, "user.logout", {
        "event_type": "user.logged.out",
        "timestamp": logout_time.isoformat() + "Z",
        "user": {"id": user["id"]}
    })

    return games_played

def main():
    print("Data generator starten...")
    
    users = generate_users()
    print(f"{len(users)} gebruikers aangemaakt")

    connection = get_connection()
    channel = connection.channel()
    print("Verbonden met RabbitMQ")

    declare_topology(channel)

    # User registraties
    for user in users:
        publish_event(channel, USER_EXCHANGE, "user.registered", {
            "event_type": "user.registered",
            "timestamp": user["registration_date"].isoformat() + "Z",
            "user": {"id": user["id"]}
        })
    print(f"{len(users)} registraties verstuurd")

    # Dagelijkse activiteit genereren
    total_games = 0
    current = START_DATE

    while current <= END_DATE:
        # Bepaal actieve users voor deze dag
        active_users = [u for u in users if should_play_today(u, current)]

        if not active_users:
            current += timedelta(days=1)
            continue

        # Maak opponent lookup per game (voor snelheid)
        opponent_cache = defaultdict(list)
        for u in active_users:
            for game_id in u["owned_games"]:
                opponent_cache[game_id].append(u)

        # Genereer sessies voor alle actieve users
        for user in active_users:
            user_opponent_cache = {
                game_id: [opp for opp in opponents if opp["id"] != user["id"]]
                for game_id, opponents in opponent_cache.items()
            }
            total_games += generate_session(user, current, channel, user_opponent_cache)

        # Voortgang tonen
        if (current - START_DATE).days % 30 == 0:
            print(f"{current.strftime('%B')}: {len(active_users)} actieve gebruikers")

        current += timedelta(days=1)

    connection.close()
    print(f"\nKlaar! {total_games} games gegenereerd")

if __name__ == "__main__":
    print("=" * 70)
    print("DATA GENERATOR - Gaming Platform")
    print("=" * 70)
    print(f"RabbitMQ: {RABBIT_HOST}:{RABBIT_PORT}")
    print(f"Periode: {START_DATE.strftime('%Y-%m-%d')} tot {END_DATE.strftime('%Y-%m-%d')}")
    print("=" * 70)
    print()

    try:
        main()
        print()
        print("=" * 70)
        print("✓ Data generatie succesvol!")
        print("=" * 70)
    except KeyboardInterrupt:
        print("\n✗ Gestopt door gebruiker")
    except Exception as e:
        print(f"\n✗ Fout: {e}")
        raise
