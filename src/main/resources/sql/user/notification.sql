-- Notifications for siebe (21c3f2fe-5a0e-407a-be8a-d6227ce13d0f)
INSERT INTO notifications (id, user_id, type, title, message, related_entity_id, created_at, read)
VALUES
    -- Friend request from tim (pending) - unread
    ('550e8400-e29b-41d4-a716-446655440001', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'FRIEND_REQUEST', 'Friend Request', 'tim sent you a friend request', '0ed84e73-b26e-4d0f-a967-058d0921325e', '2025-03-22T11:00:00', false),
    
    -- Achievement notifications - mix of read/unread
    ('550e8400-e29b-41d4-a716-446655440002', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'ACHIEVEMENT', 'Achievement Unlocked', 'You earned: First Game (+100 tokens)', 'first-game', '2025-11-29T10:30:00', true),
    ('550e8400-e29b-41d4-a716-446655440003', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'ACHIEVEMENT', 'Achievement Unlocked', 'You earned: First Victory (+100 tokens)', 'first-victory', '2025-11-29T10:35:00', false),
    
    -- Game added notification - read
    ('550e8400-e29b-41d4-a716-446655440004', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'GAME_ADDED', 'Game Added', 'Tic Tac Teen has been added to your library', 'tictactoe', '2025-11-28T14:00:00', true),
    
    -- Lobby invite - unread
    ('550e8400-e29b-41d4-a716-446655440005', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'LOBBY_INVITE', 'Lobby Invite', 'jiri has invited you to join their lobby', 'ABCD1234', '2025-12-01T18:30:00', false);

-- Notifications for jiri (25307410-8a9e-4a34-a846-c14ea1c40fda)
INSERT INTO notifications (id, user_id, type, title, message, related_entity_id, created_at, read)
VALUES
    ('550e8400-e29b-41d4-a716-446655440010', '25307410-8a9e-4a34-a846-c14ea1c40fda', 'ACHIEVEMENT', 'Achievement Unlocked', 'You earned: First Draw (+100 tokens)', 'first-draw', '2025-11-29T10:30:00', true),
    ('550e8400-e29b-41d4-a716-446655440011', '25307410-8a9e-4a34-a846-c14ea1c40fda', 'ACHIEVEMENT', 'Achievement Unlocked', 'You earned: Feet Lover (+100 tokens)', 'feet-lover', '2025-11-30T15:00:00', false);

-- Notifications for tim (c9b44fcb-47c6-4fc3-8bd2-445701d232c7)
INSERT INTO notifications (id, user_id, type, title, message, related_entity_id, created_at, read)
VALUES
    ('550e8400-e29b-41d4-a716-446655440020', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'GAME_ADDED', 'Game Added', 'Tic Tac Teen has been added to your library', 'tictactoe', '2025-11-30T13:53:00', true);