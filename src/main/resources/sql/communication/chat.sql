INSERT INTO conversations (id, created, type) VALUES
                                                  ('11111111-1111-1111-1111-111111111111', NOW(), 'DIRECT'), -- Jiri & Siebe
                                                  ('22222222-2222-2222-2222-222222222222', NOW(), 'DIRECT'); -- Jiri & Tim


INSERT INTO conversation_participants (conversation_id, user_id) VALUES
                                                                     -- Conversation Jiri & Siebe
                                                                     ('11111111-1111-1111-1111-111111111111', '25307410-8a9e-4a34-a846-c14ea1c40fda'), -- Jiri
                                                                     ('11111111-1111-1111-1111-111111111111', '65e09ee6-63a1-4a83-9145-588d137bbede'), -- Siebe

                                                                     -- Conversation Jiri & Tim
                                                                     ('22222222-2222-2222-2222-222222222222', '25307410-8a9e-4a34-a846-c14ea1c40fda'), -- Jiri
                                                                     ('22222222-2222-2222-2222-222222222222', 'c9b44fcb-47c6-4fc3-8bd2-445701d232c7'); -- Tim


INSERT INTO messages (id, conversation_id, sender_user_id, sent_at, content) VALUES
                                                                                 -- === 6 Days Ago (Start of week) ===
                                                                                 ('aaaaaaa4-aaaa-aaaa-aaaa-aaaaaaaaaaa4', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '6 days',
                                                                                  'Hebben we de tickets voor de conferentie al?'),

                                                                                 ('aaaaaaa5-aaaa-aaaa-aaaa-aaaaaaaaaaa5', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '5 days 20 hours',
                                                                                  'Nog niet, ik ga dat morgenochtend direct regelen.'),

                                                                                 -- === 2 Days Ago (Burst: Same exact timestamp) ===
                                                                                 ('aaaaaaa6-aaaa-aaaa-aaaa-aaaaaaaaaaa6', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '2 days',
                                                                                  'Is de server down?'),

                                                                                 ('aaaaaaa7-aaaa-aaaa-aaaa-aaaaaaaaaaa7', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '2 days',
                                                                                  'Ah wacht, mijn VPN stond nog aan. Nevermind.'),

                                                                                 ('aaaaaaa8-aaaa-aaaa-aaaa-aaaaaaaaaaa8', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '1 day 23 hours 55 minutes',
                                                                                  'Haha, paniek voor niks!'),

                                                                                 -- === TODAY (The Split Conversation - Part 1) ===
                                                                                 -- 1. Jiri asks (Part 1 - 15 minutes ago)
                                                                                 ('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '15 minutes',
                                                                                  'Hey Siebe, alles goed?'),

                                                                                 -- 1. Jiri asks (Part 2 - 14 minutes ago)
                                                                                 ('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaa11', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '14 minutes',
                                                                                  'Zou je kunnen kijken naar dat database schema dat we hadden besproken? Ik zit vast met de nieuwe user-tabel.'),

                                                                                 -- 2. Siebe responds (Part 1 - 10 minutes ago)
                                                                                 ('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '10 minutes',
                                                                                  'Ja man!'),

                                                                                 -- 3. Siebe responds (Part 2 - 9 minutes 55 seconds ago)
                                                                                 ('aaaaaaa9-aaaa-aaaa-aaaa-aaaaaaaaaaa9', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '9 minutes 55 seconds',
                                                                                  'Even kijken... Ik heb een suggestie voor een kleine optimalisatie, we kunnen de "last_login" veld meteen indexeren, dat gaat later veel schelen.'),

                                                                                 -- 3. Siebe responds (Part 3 - 9 minutes ago)
                                                                                 ('aaaaaaa9-aaaa-aaaa-aaaa-aaaaaaaaaa12', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '9 minutes',
                                                                                  'Stuur je me je huidige SQL file even door? Dan kijk ik er direct naar.'),

                                                                                 -- 4. Jiri replies (Part 1 - 7 minutes ago)
                                                                                 ('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '7 minutes',
                                                                                  'Goed bezig. Goed idee met die index, dat had ik over het hoofd gezien.'),

                                                                                 -- 4. Jiri replies (Part 2 - 7 minutes ago)
                                                                                 ('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaa43', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '7 minutes',
                                                                                  'Ik stuur de file nu. Het probleem zit hem vooral in de foreign key relatie naar de "rollen" tabel; hij geeft een constraint error bij het invoegen.'),

                                                                                 -- 4. Jiri replies (Part 3 - 6 minutes 59 seconds ago)
                                                                                 ('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaa44', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '6 minutes 59 seconds',
                                                                                  'Al veel kunnen doen aan je frontend taken?'),

                                                                                 -- 5. Siebe finishes (Part 1 - 30 seconds ago)
                                                                                 ('aaaaaa10-aaaa-aaaa-aaaa-aaaaaaaaaa10', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '30 seconds',
                                                                                  'Top, ik push zo mijn changes naar git. Ik heb net de hele navigatiebalk responsive gemaakt, dat was een hele klus.'),

                                                                                 -- 5. Siebe finishes (Part 2 - 25 seconds ago)
                                                                                 ('aaaaaa10-aaaa-aaaa-aaaa-aaaaaaaaaa13', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '25 seconds',
                                                                                  'Ik kijk direct naar die SQL, ik vermoed dat de `ON DELETE` of `ON UPDATE` clausules missen, of dat de data die je probeert in te voegen niet overeenkomt met een bestaande rol ID.'),

                                                                                 -- 5. Siebe finishes (Part 3 - 20 seconds ago)
                                                                                 ('aaaaaa10-aaaa-aaaa-aaaa-aaaaaaaaaa14', '11111111-1111-1111-1111-111111111111',
                                                                                  '65e09ee6-63a1-4a83-9145-588d137bbede', NOW() - INTERVAL '20 seconds',
                                                                                  'Zou je in de tussentijd de styling van de footer kunnen fixen? Die breekt op sommige mobiele schermen.'),

                                                                                 -- 6. Jiri acknowledges (Part 1 - 5 seconds ago)
                                                                                 ('aaaaaa11-aaaa-aaaa-aaaa-aaaaaaaaaa15', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '5 seconds',
                                                                                  'Klinkt logisch. Ik check de `ON DELETE` settings. En ja, ik pak de footer meteen op.'),

                                                                                 -- 6. Jiri acknowledges (Part 2 - Just now)
                                                                                 ('aaaaaa11-aaaa-aaaa-aaaa-aaaaaaaaaa16', '11111111-1111-1111-1111-111111111111',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW(),
                                                                                  'Laat maar weten wat je vindt! Succes met je push.');

-- === Messages for Jiri & Tim ===
INSERT INTO messages (id, conversation_id, sender_user_id, sent_at, content) VALUES
                                                                                 ('bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1', '22222222-2222-2222-2222-222222222222',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '5 minutes',
                                                                                  'Yo Tim, klaar voor de presentatie?'),

                                                                                 ('bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2', '22222222-2222-2222-2222-222222222222',
                                                                                  'c9b44fcb-47c6-4fc3-8bd2-445701d232c7', NOW() - INTERVAL '4 minutes',
                                                                                  'Bijna, moet nog één ding aanpassen.'),

                                                                                 ('bbbbbbb3-bbbb-bbbb-bbbb-bbbbbbbbbbb3', '22222222-2222-2222-2222-222222222222',
                                                                                  '25307410-8a9e-4a34-a846-c14ea1c40fda', NOW() - INTERVAL '3 minutes',
                                                                                  'Top, stuur maar door als het af is.');
