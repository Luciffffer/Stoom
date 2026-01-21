
INSERT INTO platform.games (
                            player_count,
                            version,
                            last_updated_at,
                            registered_at,
                            description,
                            banner_path,
                            base_url,
                            cover_path,
                            health_check_url,
                            id,
                            publisher,
                            title,
                            price,
                            frontend_play_mount_url,
                            multiplayer_type,
                            supports_player_stats,
                            supports_match_reviews
) VALUES (
          2,
          1,
          '2025-12-06 20:55:27.387127',
          '2025-12-06 20:55:27.387111',
          'This classic two-player strategy game challenges opponents to outsmart each other on a simple 3×3 grid. Players take turns placing their symbols in empty spaces, racing to be the first to align three in a row—horizontally, vertically, or diagonally. Easy to learn yet endlessly replayable, it’s a perfect quick-thinking showdown for all ages, ideal for travel, family game nights, or sharpening strategic skills in just a few minutes.',
          'games/tictactoe/banner_1765050923558.jpg',
          'http://localhost:8081',
          'games/tictactoe/cover_1765050923242.jpg',
          'http://localhost:8081/actuator/health',
          'tictactoe',
          'Stoom',
          'Tic Tac Teen',
          1.99,
          'http://localhost:5174/play/tictactoe/match',
          'ONLINE',
          false,
          false
);


--
-- Data for Name: game_categories; Type: TABLE DATA; Schema: platform; Owner: user
--

INSERT INTO platform.game_categories (category, game_id) VALUES ('casual', 'tictactoe');
INSERT INTO platform.game_categories (category, game_id) VALUES ('1v1', 'tictactoe');
INSERT INTO platform.game_categories (category, game_id) VALUES ('strategy', 'tictactoe');
INSERT INTO platform.game_categories (category, game_id) VALUES ('easy', 'tictactoe');


--
-- Data for Name: game_screenshots; Type: TABLE DATA; Schema: platform; Owner: user
--

INSERT INTO platform.game_screenshots (id, screenshot_path) VALUES ('tictactoe', 'games/tictactoe/screenshot_1764451406752.png');
INSERT INTO platform.game_screenshots (id, screenshot_path) VALUES ('tictactoe', 'games/tictactoe/screenshot_1764451407980.png');