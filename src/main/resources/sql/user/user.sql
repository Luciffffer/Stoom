INSERT INTO users (id, email, username, first_name, last_name, token_balance)
VALUES ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'jiri.vansteen@student.kdg.be', 'jiri', 'Jiri', 'Van Steen', 1000),
       ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'siebe.devos@student.kdg.be', 'siebe', 'Siebe', 'De Vos', 1000),
       ('1e8d9e1d-c86d-4579-875c-b30aa2537932', 'nichola.bauwelinck@student.kdg.be', 'nichola', 'Nichola', 'Bauwelinck', 1000),
       ('532625bc-a20f-4c98-94bc-18741c71a076', 'tim.noelmans@student.kdg.be', 'tim', 'Tim', 'Noelmans',1000),
       ('41921acc-406b-479a-8feb-df02f8a5d871', 'mohamed.eljafoufi@student.kdg.be', 'mohamed', 'Mohamed', 'El Jafoufi',1000);

INSERT INTO profiles (user_id, achievements_visibility, avatar_url, bio, banner_url, favourites_visibility,  email_notifications, in_app_notifications)
VALUES ('25307410-8a9e-4a34-a846-c14ea1c40fda', 'PUBLIC', 'avatars/25307410-8a9e-4a34-a846-c14ea1c40fda.png',
        'Currently studying TI and always diving into survival and strategy games. I enjoy tough worlds, smart choices, and learning new things every day.',
        'banners/25307410-8a9e-4a34-a846-c14ea1c40fda.png', 'PUBLIC', FALSE, TRUE),
       ('21c3f2fe-5a0e-407a-be8a-d6227ce13d0f', 'FRIENDS', 'avatars/21c3f2fe-5a0e-407a-be8a-d6227ce13d0f.jpg', 'Big fan of competitive multiplayer games.', 'banners/21c3f2fe-5a0e-407a-be8a-d6227ce13d0f.jpg',
        'FRIENDS', FALSE, TRUE),
       ('1e8d9e1d-c86d-4579-875c-b30aa2537932', 'PRIVATE', 'avatars/1e8d9e1d-c86d-4579-875c-b30aa2537932.png', 'Casual gamer who enjoys story-driven adventures.',
        'banners/1e8d9e1d-c86d-4579-875c-b30aa2537932.png', 'PUBLIC', FALSE, TRUE),
       ('532625bc-a20f-4c98-94bc-18741c71a076', 'PUBLIC', 'avatars/532625bc-a20f-4c98-94bc-18741c71a076.jpg', 'Always looking for new challenges and indie gems.',
        'banners/532625bc-a20f-4c98-94bc-18741c71a076.jpg', 'FRIENDS', FALSE, TRUE),
       ('41921acc-406b-479a-8feb-df02f8a5d871', 'PRIVATE', null, 'Into simulation games and building virtual worlds.',
        null, 'PRIVATE', FALSE, TRUE);