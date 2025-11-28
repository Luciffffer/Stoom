INSERT INTO users (id, email, username, first_name, last_name) VALUES
                                            ('82145678-82c2-46af-8c04-ff13185b32b2', 'jiri.vansteen@student.kdg.be', 'jiri', 'Jiri', 'Van Steen'),
                                            ('5d3b06c8-cb92-4bcd-b53a-083632d998ee', 'siebe.devos@student.kdg.be', 'siebe', 'siebe', 'De Vos'),
                                            ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'nichola.bauwelinck@student.kdg.be', 'nichola', 'Nichola', 'bauwelinck'),
                                            ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'tim.noelmans@student.kdg.be', 'tim', 'Tim', 'Noelmans'),
                                            ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'mohamed.eljafoufi@student.kdg.be', 'mohamed', 'Mohamed', 'El Jafoufi');

INSERT INTO profiles (user_id, achievements_visibility, avatar_url, bio, favourites_visibility) VALUES
                                                                                                    ('82145678-82c2-46af-8c04-ff13185b32b2', 'PUBLIC',  'https://github.com/jiri.png',     'Loves playing RPGs and strategy games.',                  'PUBLIC'),
                                                                                                    ('5d3b06c8-cb92-4bcd-b53a-083632d998ee', 'FRIENDS', 'https://github.com/siebe.png',      'Big fan of competitive multiplayer games.',               'FRIENDS'),
                                                                                                    ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'PRIVATE', 'https://github.com/nichola.png',  'Casual gamer who enjoys story-driven adventures.',        'PUBLIC'),
                                                                                                    ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'PUBLIC',  'https://github.com/tim.png',    'Always looking for new challenges and indie gems.',       'FRIENDS'),
                                                                                                    ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'PRIVATE', 'https://github.com/mohamed.png',     'Into simulation games and building virtual worlds.',      'PRIVATE');
