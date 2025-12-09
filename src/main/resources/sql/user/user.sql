INSERT INTO users (id, email, username, first_name, last_name)
VALUES ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'jiri.vansteen@student.kdg.be', 'jiri', 'Jiri', 'Van Steen'),
       ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'siebe.devos@student.kdg.be', 'siebe', 'Siebe', 'De Vos'),
       ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'nichola.bauwelinck@student.kdg.be', 'nichola', 'Nichola',
        'Bauwelinck'),
       ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'tim.noelmans@student.kdg.be', 'tim', 'Tim', 'Noelmans'),
       ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'mohamed.eljafoufi@student.kdg.be', 'mohamed', 'Mohamed', 'El Jafoufi');

INSERT INTO profiles (user_id, achievements_visibility, avatar_url, bio, banner_url, favourites_visibility)
VALUES ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'PUBLIC', null,
        'Currently studying TI and always diving into survival and strategy games. I enjoy tough worlds, smart choices, and learning new things every day.',
        null, 'PUBLIC'),
       ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'FRIENDS', null, 'Big fan of competitive multiplayer games.', null,
        'FRIENDS'),
       ('b2f3e1a4-d67a-41b9-ae24-341ae7f56af9', 'PRIVATE', null, 'Casual gamer who enjoys story-driven adventures.',
        null, 'PUBLIC'),
       ('c9b44fcb-47c6-4fc3-8bd2-445701d232c7', 'PUBLIC', null, 'Always looking for new challenges and indie gems.',
        null, 'FRIENDS'),
       ('f3121e63-4b94-4c76-9b43-9925df0b7657', 'PRIVATE', null, 'Into simulation games and building virtual worlds.',
        null, 'PRIVATE');