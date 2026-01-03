INSERT INTO notifications (id, user_id, type, title, message, related_entity_id, created_at, read)
VALUES
    ('550e8400-e29b-41d4-a716-446655440001', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'FRIEND_REQUEST', 'New Friend Request', 'jiri wants to add you as a friend', '550e8400-e29b-41d4-a716-446655440011', '2025-01-01T10:00:00', false),
    ('550e8400-e29b-41d4-a716-446655440002', '21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'ACHIEVEMENT', 'Achievement Unlocked!', 'You earned the First Win achievement', 'first-win', '2025-01-01T11:00:00', true);