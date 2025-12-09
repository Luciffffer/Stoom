INSERT INTO users (id, email, username, first_name, last_name) VALUES
                                            ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'jiri.vansteen@student.kdg.be', 'jiri', 'Jiri', 'Van Steen'),
                                            ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'siebe.devos@student.kdg.be', 'siebe', 'Siebe', 'De Vos'),
                                            ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'nichola.bauwelinck@student.kdg.be', 'nichola', 'Nichola', 'bauwelinck'),
                                            ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'tim.noelmans@student.kdg.be', 'tim', 'Tim', 'Noelmans'),
                                            ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'mohamed.eljafoufi@student.kdg.be', 'mohamed', 'Mohamed', 'El Jafoufi');

INSERT INTO profiles (user_id, achievements_visibility, avatar_url, bio, banner_url, favourites_visibility) VALUES
                                                                                                    ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'PUBLIC',  null,  'Currently studying TI and always diving into survival and strategy games. I enjoy tough worlds, smart choices, and learning new things every day.',     'https://i.redd.it/ey228g4k21t51.png',             'PUBLIC'),
                                                                                                    ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'FRIENDS', null,     'Big fan of competitive multiplayer games.',    'https://wallpapercave.com/wp/wp7094586.jpg',           'FRIENDS'),
                                                                                                    ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'PRIVATE', null,  'Casual gamer who enjoys story-driven adventures.',   'https://img.freepik.com/free-vector/geometric-gradient-technology-background_23-2149118594.jpg?semt=ais_hybrid&w=740&q=80',     'PUBLIC'),
                                                                                                    ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'PUBLIC',  null,'Always looking for new challenges and indie gems.',  'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTsDxmCuTVrIRh7UpJ0W4I7Q_jXSg8V7xybdA&s',     'FRIENDS'),
                                                                                                    ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'PRIVATE', null,     'Into simulation games and building virtual worlds.', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRrZsJXyAS-NlcjIGbkfFU_MyvAunZapxAJQQ&s',      'PRIVATE');
