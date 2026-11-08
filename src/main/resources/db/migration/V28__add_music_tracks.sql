CREATE TABLE music_tracks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug VARCHAR(128) NOT NULL,
    title VARCHAR(128) NOT NULL,
    artist VARCHAR(128) NOT NULL DEFAULT '',
    composer VARCHAR(128) NULL,
    src VARCHAR(500) NOT NULL,
    isrc VARCHAR(64) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_music_tracks_slug (slug),
    KEY idx_music_tracks_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO music_tracks (slug, title, artist, composer, src, isrc, status, sort_order) VALUES
('gymnopedie-1', 'Gymnopédie No. 1', 'Kevin MacLeod', 'Erik Satie', '/media/music/calm-piano.mp3', 'USUAN1100787', 'published', 0),
('white', 'White', 'Kevin MacLeod', 'Kevin MacLeod', '/media/music/white.mp3', 'USUAN1100010', 'published', 1),
('with-the-sea', 'With the Sea', 'Kevin MacLeod', 'Kevin MacLeod', '/media/music/with-the-sea.mp3', 'USUAN1100008', 'published', 2);
