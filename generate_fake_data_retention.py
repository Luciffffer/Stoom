#!/usr/bin/env python3
"""
Fake Data Generator for Player Activity & Retention Dashboard
Generates realistic event patterns for 30 days with 50 users and 7 games
"""

import pika
import json
import random
from datetime import datetime, timedelta
from typing import List, Dict
import uuid


# =============================================================================
# CONFIGURATION
# =============================================================================

RABBIT_HOST = "localhost"
RABBIT_PORT = 5672
RABBIT_USER = "user"
RABBIT_PASSWORD = "password"

# Exchanges
GAME_EXCHANGE = "game.events"
USER_EXCHANGE = "user.events"

# Routing Keys
ROUTING_KEYS = {
    "game.started": "game.started",
    "game.finished": "game.finished",
    "user.login": "user.login",
    "user.logout": "user.logout",
    "user.registered": "user.registered"
}

GAMES = [
    {"id": "tictactoe", "name": "Tic-Tac-Toe", "genre": "board game"},
    {"id": "chess", "name": "Chess", "genre": "board game"},
    {"id": "memory", "name": "Memory Match", "genre": "puzzle"},
    {"id": "sudoku", "name": "Sudoku", "genre": "puzzle"},
    {"id": "trivia", "name": "Trivia Quiz", "genre": "quiz"},
    {"id": "wordguess", "name": "Word Guess", "genre": "word"},
    {"id": "snake", "name": "Snake", "genre": "arcade"}
]

START_DATE = datetime(2025, 10, 1, 0, 0, 0)
END_DATE = datetime(2025, 11, 30, 23, 59, 59)  # 2 maanden: oktober en november

USER_TYPES = {
    "power_user": {"count": 15, "login_freq": 0.8, "games_per_day": 5},
    "regular_player": {"count": 20, "login_freq": 0.5, "games_per_day": 3},
    "occasional_player": {"count": 10, "login_freq": 0.2, "games_per_day": 1},
    "dropped_off": {"count": 5, "login_freq": 0.0, "games_per_day": 0}
}


# =============================================================================
# RABBITMQ CONNECTION
# =============================================================================

def get_connection():
    credentials = pika.PlainCredentials(RABBIT_USER, RABBIT_PASSWORD)
    return pika.BlockingConnection(
        pika.ConnectionParameters(
            host=RABBIT_HOST,
            port=RABBIT_PORT,
            credentials=credentials
        )
    )


def publish_event(channel, exchange: str, routing_key: str, event: Dict):
    channel.basic_publish(
        exchange=exchange,
        routing_key=routing_key,
        body=json.dumps(event),
        properties=pika.BasicProperties(
            content_type="application/json",
            delivery_mode=2
        )
    )


# =============================================================================
# USER GENERATION
# =============================================================================

def generate_users() -> List[Dict]:
    users = []
    
    for user_type, config in USER_TYPES.items():
        for _ in range(config["count"]):
            days_ago = random.randint(0, 60)
            registration_date = END_DATE - timedelta(days=days_ago)
            
            users.append({
                "id": str(uuid.uuid4()),
                "type": user_type,
                "registration_date": registration_date,
                "login_frequency": config["login_freq"],
                "games_per_day": config["games_per_day"],
                "favorite_game": random.choice(GAMES)
            })
    
    return users


def should_login_today(user: Dict, date: datetime) -> bool:
    if user["type"] == "dropped_off":
        days_since_registration = (date - user["registration_date"]).days
        return days_since_registration <= 14 and random.random() < 0.3
    
    if date < user["registration_date"]:
        return False
    
    weekend_boost = 1.2 if date.weekday() >= 5 else 1.0
    
    days_since_registration = (date - user["registration_date"]).days
    new_user_boost = 1.5 if days_since_registration <= 7 else 1.0
    
    probability = user["login_frequency"] * weekend_boost * new_user_boost
    return random.random() < min(probability, 1.0)


# =============================================================================
# EVENT GENERATORS
# =============================================================================

def create_user_registered_event(user: Dict) -> Dict:
    return {
        "event_type": "user.registered",
        "timestamp": user["registration_date"].isoformat() + "Z",
        "user": {"id": user["id"]}
    }


def create_user_login_event(user: Dict, timestamp: datetime) -> Dict:
    return {
        "event_type": "user.login",
        "timestamp": timestamp.isoformat() + "Z",
        "user": {"id": user["id"]}
    }


def create_user_logout_event(user: Dict, timestamp: datetime) -> Dict:
    return {
        "event_type": "user.logged.out",
        "timestamp": timestamp.isoformat() + "Z",
        "user": {"id": user["id"]}
    }


def create_game_started_event(user: Dict, game: Dict, timestamp: datetime, match_id: str, opponent: Dict) -> Dict:
    return {
        "event_type": "game.started",
        "timestamp": timestamp.isoformat() + "Z",
        "match_id": match_id,
        "game": game,
        "users": [
            {"user": {"id": user["id"]}},
            {"user": {"id": opponent["id"]}}
        ]
    }


def create_game_finished_event(user: Dict, game: Dict, start_time: datetime, end_time: datetime, match_id: str, opponent: Dict) -> Dict:
    rand = random.random()
    
    if rand < 0.7:
        user_wins = random.choice([True, False])
        users = [
            {"user": {"id": user["id"]}, "result": "win" if user_wins else "lose"},
            {"user": {"id": opponent["id"]}, "result": "lose" if user_wins else "win"}
        ]
    elif rand < 0.9:
        users = [
            {"user": {"id": user["id"]}, "result": "abandoned"},
            {"user": {"id": opponent["id"]}, "result": "win"}
        ]
    else:
        users = [
            {"user": {"id": user["id"]}, "result": "draw"},
            {"user": {"id": opponent["id"]}, "result": "draw"}
        ]
    
    return {
        "event_type": "game.finished",
        "timestamp": end_time.isoformat() + "Z",
        "match_id": match_id,
        "game": game,
        "start_time": start_time.isoformat() + "Z",
        "end_time": end_time.isoformat() + "Z",
        "users": users
    }


def get_game_duration(game: Dict) -> int:
    durations = {
        "board game": random.randint(300, 1800),
        "puzzle": random.randint(180, 900),
        "quiz": random.randint(120, 600),
        "word": random.randint(180, 720),
        "arcade": random.randint(60, 300)
    }
    return durations.get(game["genre"], 300)


# =============================================================================
# GENERATION LOGIC
# =============================================================================

def generate_all_events():
    print(f"Generating fake data from {START_DATE.date()} to {END_DATE.date()}")
    
    users = generate_users()
    print(f"Created {len(users)} users")
    
    connection = get_connection()
    channel = connection.channel()
    print("Connected to RabbitMQ\n")
    
    stats = {
        "registrations": 0,
        "logins": 0,
        "logouts": 0,
        "games_started": 0,
        "games_finished": 0
    }
    
    # Generate registrations
    for user in users:
        if user["registration_date"] >= START_DATE:
            event = create_user_registered_event(user)
            publish_event(channel, USER_EXCHANGE, ROUTING_KEYS["user.registered"], event)
            stats["registrations"] += 1
    
    # Generate daily activity
    current_date = START_DATE
    day_count = 0
    total_days = (END_DATE - START_DATE).days + 1
    
    while current_date <= END_DATE:
        day_count += 1
        
        # Zorg dat er altijd minstens 3-5 actieve users zijn per dag
        active_users_today = []
        for user in users:
            # Skip als user nog niet geregistreerd is
            if current_date < user["registration_date"]:
                continue
            if should_login_today(user, current_date):
                active_users_today.append(user)
        
        # Als er te weinig actieve users zijn, voeg er random toe
        if len(active_users_today) < 3:
            eligible_users = [u for u in users if current_date >= u["registration_date"]]
            if len(eligible_users) > 0:
                needed = min(3 - len(active_users_today), len(eligible_users))
                additional = random.sample(eligible_users, needed)
                active_users_today.extend(additional)
        
        # Genereer events voor alle actieve users
        for user in active_users_today:
            # Extra check: user moet geregistreerd zijn
            if current_date < user["registration_date"]:
                continue
            
            login_hour = random.randint(8, 23)
            login_minute = random.randint(0, 59)
            login_time = current_date.replace(hour=login_hour, minute=login_minute, second=0)
            
            # Zorg dat login tijd NA registratie is
            if login_time < user["registration_date"]:
                login_time = user["registration_date"] + timedelta(hours=random.randint(1, 12))
            
            login_event = create_user_login_event(user, login_time)
            publish_event(channel, USER_EXCHANGE, ROUTING_KEYS["user.login"], login_event)
            stats["logins"] += 1
            
            num_games = random.randint(1, max(1, user["games_per_day"]))
            current_time = login_time
            
            # Alleen geregistreerde users kunnen als opponent
            eligible_opponents = [u for u in users if u["id"] != user["id"] and current_date >= u["registration_date"]]
            
            for _ in range(num_games):
                # Extra check: game tijd moet NA registratie zijn
                if current_time < user["registration_date"]:
                    current_time = user["registration_date"] + timedelta(hours=random.randint(1, 12))
                
                if len(eligible_opponents) == 0:
                    # Geen opponents beschikbaar, skip deze game
                    break
                
                game = user["favorite_game"] if random.random() < 0.7 else random.choice(GAMES)
                match_id = str(uuid.uuid4())
                game_duration = get_game_duration(game)
                
                # Kies een random opponent uit geregistreerde users
                opponent = random.choice(eligible_opponents)
                
                game_start_event = create_game_started_event(user, game, current_time, match_id, opponent)
                publish_event(channel, GAME_EXCHANGE, ROUTING_KEYS["game.started"], game_start_event)
                stats["games_started"] += 1
                
                game_end_time = current_time + timedelta(seconds=game_duration)
                game_finish_event = create_game_finished_event(user, game, current_time, game_end_time, match_id, opponent)
                publish_event(channel, GAME_EXCHANGE, ROUTING_KEYS["game.finished"], game_finish_event)
                stats["games_finished"] += 1
                
                current_time = game_end_time + timedelta(minutes=random.randint(1, 10))
            
            logout_time = current_time + timedelta(minutes=random.randint(5, 30))
            logout_event = create_user_logout_event(user, logout_time)
            publish_event(channel, USER_EXCHANGE, ROUTING_KEYS["user.logout"], logout_event)
            stats["logouts"] += 1
        
        if day_count % 10 == 0:
            print(f"Processed {day_count}/{total_days} days...")
        
        current_date += timedelta(days=1)
    
    connection.close()
    
    print("\n" + "="*60)
    print("GENERATION COMPLETE")
    print("="*60)
    print(f"Registrations:  {stats['registrations']:>6}")
    print(f"Logins:         {stats['logins']:>6}")
    print(f"Logouts:        {stats['logouts']:>6}")
    print(f"Games Started:  {stats['games_started']:>6}")
    print(f"Games Finished: {stats['games_finished']:>6}")
    print(f"{'-'*60}")
    print(f"Total Events:   {sum(stats.values()):>6}")
    print("="*60)
    print("\nCheck Kibana: http://localhost:5601/app/discover")


# =============================================================================
# RUN
# =============================================================================

if __name__ == "__main__":
    try:
        generate_all_events()
    except KeyboardInterrupt:
        print("\nInterrupted by user")
    except Exception as e:
        print(f"\nError: {e}")
        raise
