-- Mengaktifkan extension untuk membuat hash BCrypt
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Password seluruh akun: Shashin123!
-- DATA USERS
INSERT INTO users (username, email, password_hash)
VALUES
('shashin_admin', 'shashin.admin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('alice', 'alice.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('bella', 'bella.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('charlie', 'charlie.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('diana', 'diana.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('elena', 'elena.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('felix', 'felix.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('grace', 'grace.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('henry', 'henry.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10))),

('isabella', 'isabella.shashin@gmail.com',
 crypt('Shashin123!', gen_salt('bf', 10)));

-- DATA ADMIN
INSERT INTO admin (id_user)
SELECT id_user
FROM users
WHERE username = 'shashin_admin';

-- DATA PENGGUNA
INSERT INTO pengguna (id_user)
SELECT id_user
FROM users
WHERE username IN (
    'alice',
    'bella',
    'charlie',
    'diana',
    'elena',
    'felix',
    'grace',
    'henry',
    'isabella'
);

-- DATA GAMBAR
INSERT INTO gambar
(id_pengguna, judul, deskripsi, image_url, file_size)
VALUES
(
    (SELECT id_user FROM users WHERE username = 'alice'),
    'Morning Coffee',
    'A cup of coffee on a beautiful morning.',
    'https://picsum.photos/id/30/800/600',
    245000
),
(
    (SELECT id_user FROM users WHERE username = 'alice'),
    'Mountain View',
    'Beautiful mountain scenery.',
    'https://picsum.photos/id/29/800/600',
    320000
),
(
    (SELECT id_user FROM users WHERE username = 'bella'),
    'Ocean Blue',
    'A beautiful view of the ocean.',
    'https://picsum.photos/id/37/800/600',
    280000
),
(
    (SELECT id_user FROM users WHERE username = 'bella'),
    'Green Forest',
    'A peaceful green forest.',
    'https://picsum.photos/id/10/800/600',
    410000
),
(
    (SELECT id_user FROM users WHERE username = 'charlie'),
    'City Lights',
    'Beautiful city lights at night.',
    'https://picsum.photos/id/1011/800/600',
    350000
),
(
    (SELECT id_user FROM users WHERE username = 'diana'),
    'Cute Cat',
    'A cute cat sitting on the floor.',
    'https://picsum.photos/id/40/800/600',
    190000
),
(
    (SELECT id_user FROM users WHERE username = 'elena'),
    'Architecture',
    'Modern building architecture.',
    'https://picsum.photos/id/48/800/600',
    375000
),
(
    (SELECT id_user FROM users WHERE username = 'felix'),
    'Flower Garden',
    'Colorful flowers in a garden.',
    'https://picsum.photos/id/152/800/600',
    215000
),
(
    (SELECT id_user FROM users WHERE username = 'grace'),
    'Street Photography',
    'A beautiful street photography moment.',
    'https://picsum.photos/id/1031/800/600',
    290000
),
(
    (SELECT id_user FROM users WHERE username = 'henry'),
    'Sunset Sky',
    'Beautiful sunset in the evening.',
    'https://picsum.photos/id/1056/800/600',
    330000
);

-- DATA TAG
INSERT INTO tag (nama_tag)
VALUES
('Nature'),
('Photography'),
('Landscape'),
('Food'),
('Travel'),
('Animal'),
('Architecture'),
('Flowers'),
('City'),
('Sunset');

-- DATA TAG_MAPPING
INSERT INTO tag_mapping (id_gambar, id_tag)
SELECT g.id_gambar, t.id_tag
FROM (
    VALUES
        ('Morning Coffee', 'Food'),
        ('Morning Coffee', 'Photography'),
        ('Mountain View', 'Nature'),
        ('Mountain View', 'Landscape'),
        ('Ocean Blue', 'Nature'),
        ('Ocean Blue', 'Travel'),
        ('Green Forest', 'Nature'),
        ('Green Forest', 'Landscape'),
        ('City Lights', 'City'),
        ('City Lights', 'Photography'),
        ('Cute Cat', 'Animal'),
        ('Architecture', 'Architecture'),
        ('Flower Garden', 'Flowers'),
        ('Flower Garden', 'Nature'),
        ('Street Photography', 'Photography'),
        ('Street Photography', 'City'),
        ('Sunset Sky', 'Sunset'),
        ('Sunset Sky', 'Landscape')
) AS data(judul, nama_tag)
JOIN gambar g ON g.judul = data.judul
JOIN tag t ON t.nama_tag = data.nama_tag;

-- DATA COLLECTION
INSERT INTO collection
(id_pengguna, nama_list, deskripsi_list)
VALUES
(
    (SELECT id_user FROM users WHERE username = 'alice'),
    'My Favorites',
    'My favorite pictures.'
),
(
    (SELECT id_user FROM users WHERE username = 'bella'),
    'Travel Inspiration',
    'Pictures for future travel inspiration.'
),
(
    (SELECT id_user FROM users WHERE username = 'charlie'),
    'Photography Ideas',
    'Interesting photography references.'
),
(
    (SELECT id_user FROM users WHERE username = 'diana'),
    'Cute Animals',
    'Collection of cute animals.'
),
(
    (SELECT id_user FROM users WHERE username = 'elena'),
    'Architecture Ideas',
    'Modern architecture references.'
),
(
    (SELECT id_user FROM users WHERE username = 'felix'),
    'Beautiful Flowers',
    'Beautiful flower pictures.'
),
(
    (SELECT id_user FROM users WHERE username = 'grace'),
    'City Inspiration',
    'Interesting city photography.'
),
(
    (SELECT id_user FROM users WHERE username = 'henry'),
    'Beautiful Views',
    'Beautiful scenery collection.'
),
(
    (SELECT id_user FROM users WHERE username = 'isabella'),
    'My Inspiration',
    'Pictures that inspire me.'
);

-- DATA COLLECTION_GAMBAR
INSERT INTO collection_gambar (id_collection, id_gambar)
SELECT c.id_list, g.id_gambar
FROM (
    VALUES
        ('alice', 'My Favorites', 'Mountain View'),
        ('alice', 'My Favorites', 'Sunset Sky'),
        ('bella', 'Travel Inspiration', 'Ocean Blue'),
        ('bella', 'Travel Inspiration', 'Mountain View'),
        ('charlie', 'Photography Ideas', 'City Lights'),
        ('charlie', 'Photography Ideas', 'Street Photography'),
        ('diana', 'Cute Animals', 'Cute Cat'),
        ('elena', 'Architecture Ideas', 'Architecture'),
        ('felix', 'Beautiful Flowers', 'Flower Garden'),
        ('grace', 'City Inspiration', 'City Lights'),
        ('henry', 'Beautiful Views', 'Sunset Sky'),
        ('isabella', 'My Inspiration', 'Green Forest')
) AS data(username, nama_list, judul)
JOIN users u ON u.username = data.username
JOIN collection c
    ON c.id_pengguna = u.id_user
    AND c.nama_list = data.nama_list
JOIN gambar g ON g.judul = data.judul;


--DATA LAPORAN
INSERT INTO laporan
(id_pengguna, id_gambar, kategori_laporan, deskripsi_laporan, status)
VALUES
(
    (SELECT id_user FROM users WHERE username = 'alice'),
    (SELECT id_gambar FROM gambar WHERE judul = 'City Lights'),
    'Spam',
    'This picture appears to contain spam content.',
    'pending'
),
(
    (SELECT id_user FROM users WHERE username = 'bella'),
    (SELECT id_gambar FROM gambar WHERE judul = 'Cute Cat'),
    'Inappropriate',
    'Please review this picture.',
    'pending'
),
(
    (SELECT id_user FROM users WHERE username = 'charlie'),
    (SELECT id_gambar FROM gambar WHERE judul = 'Morning Coffee'),
    'Copyright',
    'Possible copyrighted content.',
    'selesai'
);

--DATA LOG_LAPORAN
INSERT INTO log_laporan (id_admin, id_laporan, action)
SELECT
    (SELECT id_user FROM users WHERE username = 'shashin_admin'),
    l.id_laporan,
    'tidak hapus'
FROM laporan l
WHERE l.kategori_laporan = 'Copyright';
