CREATE SCHEMA IF NOT EXISTS tictactoe;

-- Insert board with empty cells as null
INSERT INTO boards (id, grid_state) VALUES
    ('d3a1c19b-8a86-4b19-9f1b-0f7b7d4c0a12',
     'X,null,null|null,null,null|O,null,null');

-- Insert matc
INSERT INTO matches (id, board_id, match_type, ai_symbol, current_player, turn_started_at, turn_ends_at, is_over, is_draw, winner)
VALUES (
           '36e4d843-2d5f-4b2f-bb3e-59d8a7f1f53c',
           'd3a1c19b-8a86-4b19-9f1b-0f7b7d4c0a12',
           'PVP',
           NULL,
           'a1e5d091-e8f6-4b56-9c21-6b0ecd5c5ea1',
           NOW(),
           NOW() + INTERVAL '30 seconds',
        false,
                false,
                NULL
       );
-- Insert sessions (players)
INSERT INTO sessions (id, user_id, username, symbol) VALUES
                                       ('a1e5d091-e8f6-4b56-9c21-6b0ecd5c5ea1', 'f7b2a5c9-1c22-4d58-8be5-335e3c7d8d79', 'joske', 'X' ),
                                       ('4dce02b4-1c8f-4d41-9c8a-90b0fa2c1cd5', 'b19a97e7-0a24-44a1-b4e4-8ec3073ca2fa', 'bertje', 'O' );

-- Link sessions to match
INSERT INTO match_sessions (match_id, session_id) VALUES
                                                      ('36e4d843-2d5f-4b2f-bb3e-59d8a7f1f53c', 'a1e5d091-e8f6-4b56-9c21-6b0ecd5c5ea1'),
                                                      ('36e4d843-2d5f-4b2f-bb3e-59d8a7f1f53c', '4dce02b4-1c8f-4d41-9c8a-90b0fa2c1cd5');
