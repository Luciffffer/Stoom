INSERT INTO matches (
    id,
    started_at,
    ended_at,
    last_move_at
) VALUES (
    '4e6ad91f-bf40-4bdd-952a-a0c74677bcdf',
    '2025-12-09 10:00:00',
    null,
    null
);

INSERT INTO match_players (
    match_id,
    user_id,
    color,
    time_remaining
) VALUES (
    '4e6ad91f-bf40-4bdd-952a-a0c74677bcdf',
    'e97391ca-4ac8-4fdf-afac-f584db8aa888',
    'WHITE',
    900000
);

INSERT INTO match_players (
    match_id,
    user_id,
    color,
    time_remaining
) VALUES (
    '4e6ad91f-bf40-4bdd-952a-a0c74677bcdf',
    'a1f5d6e2-3c4b-4f8e-9f2e-2b7c9d8e1234',
    'BLACK',
    900000
);