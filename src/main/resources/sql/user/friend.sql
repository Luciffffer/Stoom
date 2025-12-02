INSERT INTO friendships (id, useraid, userbid, established_at) VALUES
                                                                   ('3c8bd5f2-6c4c-4d97-9bfa-1c4df5cb3e49', '82145678-82c2-46af-8c04-ff13185b32b2', '65e09ee6-63a1-4a83-9145-588d137bbede', '2024-11-10 14:22:31.123456'), -- jiri and siebe
                                                                   ('a8dc18b7-8e0c-4e0c-8d26-642c3db7f8f4', '82145678-82c2-46af-8c04-ff13185b32b2', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', '2024-11-12 09:18:44.654321'), -- jiri and nichola
                                                                   ('f5bbd2a2-f0cb-4a46-a6cd-5cceb5a7ef08', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'f3121e63-4b94-4c76-9b43-9925df0b7657', '2025-01-03 08:55:12.918273'), -- tim and mohamed
                                                                   ('b1e74371-8f64-48cd-a95a-2c845105a1b4', '82145678-82c2-46af-8c04-ff13185b32b2', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', '2025-02-15 19:01:55.112233'), -- jiri and tim
                                                                   ('d6ab49f2-9631-4d63-a2ac-76d77cc5c14d', '65e09ee6-63a1-4a83-9145-588d137bbede', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', '2025-02-17 11:44:03.327722'), -- siebe and nichola
                                                                   ('0fb7b4d2-9e48-418f-9df3-32df4759e90d', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'f3121e63-4b94-4c76-9b43-9925df0b7657', '2025-03-05 10:30:22.554400'); -- nichola and mohamed


INSERT INTO friend_requests (id, sender_user_id, receiver_user_id, status, sent_at, responded_at) VALUES
                                                                                                      ('3c8bd5f2-6c4c-4d97-9bfa-1c4df5cb3e49', '82145678-82c2-46af-8c04-ff13185b32b2', '65e09ee6-63a1-4a83-9145-588d137bbede', 'ACCEPTED', '2024-11-10 14:22:31.123456', '2024-11-10 14:22:31.123456'), -- jiri -> siebe
                                                                                                      ('a8dc18b7-8e0c-4e0c-8d26-642c3db7f8f4', '82145678-82c2-46af-8c04-ff13185b32b2', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'ACCEPTED', '2024-11-12 09:18:44.654321', '2024-11-12 09:18:44.654321'), -- jiri -> nichola
                                                                                                      ('f5bbd2a2-f0cb-4a46-a6cd-5cceb5a7ef08', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'f3121e63-4b94-4c76-9b43-9925df0b7657', 'ACCEPTED', '2025-01-03 08:55:12.918273', '2025-01-03 08:55:12.918273'), -- tim -> mohamed
                                                                                                      ('b1e74371-8f64-48cd-a95a-2c845105a1b4', '82145678-82c2-46af-8c04-ff13185b32b2', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'ACCEPTED', '2025-02-15 19:01:55.112233', '2025-02-15 19:01:55.112233'), -- jiri -> tim
                                                                                                      ('d6ab49f2-9631-4d63-a2ac-76d77cc5c14d', '65e09ee6-63a1-4a83-9145-588d137bbede', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'ACCEPTED', '2025-02-17 11:44:03.327722', '2025-02-17 11:44:03.327722'), -- siebe -> nichola
                                                                                                      ('0fb7b4d2-9e48-418f-9df3-32df4759e90d', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'f3121e63-4b94-4c76-9b43-9925df0b7657', 'ACCEPTED', '2025-03-05 10:30:22.554400', '2025-03-05 10:30:22.554400'); -- nichola -> mohamed

-- REJECTED FRIEND REQUESTS
INSERT INTO friend_requests (id, sender_user_id, receiver_user_id, status, sent_at, responded_at) VALUES
                                                                                                      ('1d58c9f0-2a3b-4c1d-9e6f-7b0e8c4d5f2a', '82145678-82c2-46af-8c04-ff13185b32b2', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'REJECTED', '2024-11-15 10:00:00.000000', '2024-11-16 11:30:00.000000'), -- SENDER: jiri -> RECEIVER: tim (afgewezen)
                                                                                                      ('6a7f1e2b-3c4d-5e6f-7a8b-9c0d1e2f3a4b', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', '65e09ee6-63a1-4a83-9145-588d137bbede', 'REJECTED', '2025-01-20 15:45:00.000000', '2025-01-21 09:10:00.000000'), -- SENDER: nichola -> RECEIVER: siebe (afgewezen)
                                                                                                      ('8b9c0d1e-2f3a-4b5c-6d7e-8f9a0b1c2d3e', 'f3121e63-4b94-4c76-9b43-9925df0b7657', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'REJECTED', '2025-03-10 12:05:00.000000', '2025-03-10 12:05:01.000000'); -- SENDER: mohamed -> RECEIVER: tim (afgewezen)

-- PENDING FRIEND REQUESTS
INSERT INTO friend_requests (id, sender_user_id, receiver_user_id, status, sent_at) VALUES
                                                                                        ('f8e7d6c5-b4a3-210e-9d8c-7b6a5f4e3d2c', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'f3121e63-4b94-4c76-9b43-9925df0b7657', 'PENDING', '2025-03-22 10:00:00.000000'), -- SENDER: tim -> RECEIVER: mohamed (openstaand)
                                                                                        ('a1b2c3d4-e5f6-7890-1234-567890a1b2c3', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'PENDING', '2025-03-22 11:00:00.000000'), -- SENDER: tim -> RECEIVER: nichola (openstaand)
                                                                                        ('6959f044-d9a7-4099-b393-6713eb698adc',  'b2f3e1a4-d67a-41b9-ae24-341ae7f56af9','82145678-82c2-46af-8c04-ff13185b32b2', 'PENDING', '2025-03-22 11:00:00.000000'), -- SENDER: tim -> RECEIVER: nichola (openstaand)
                                                                                        ('571ee46b-7e9a-4c70-b153-2b91059f473d',  '82145678-82c2-46af-8c04-ff13185b32b2','f3121e63-4b94-4c76-9b43-9925df0b7657', 'PENDING', '2025-03-22 11:00:00.000000'), -- SENDER: jiri -> RECEIVER: nichola (openstaand)
                                                                                        ('0ed84e73-b26e-4d0f-a967-058d0921325e', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', '65e09ee6-63a1-4a83-9145-588d137bbede', 'PENDING', '2025-03-22 11:00:00.000000'), -- SENDER: tim -> RECEIVER: siebe (openstaand)
                                                                                        ('af739797-2023-4606-b484-2d1984489cc3', '65e09ee6-63a1-4a83-9145-588d137bbede', 'f3121e63-4b94-4c76-9b43-9925df0b7657', 'PENDING', '2025-03-22 10:00:00.000000'); -- SENDER: siebe -> RECEIVER: mohamed (openstaand)


