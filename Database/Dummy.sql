-- Shashin local demo reset. This deletes existing data in the 10 tables below.
-- Select the intended local database and execute the entire script.
BEGIN;
SET LOCAL search_path = public;

DROP TABLE IF EXISTS public.log_laporan;
DROP TABLE IF EXISTS public.collection_gambar;
DROP TABLE IF EXISTS public.tag_mapping;
DROP TABLE IF EXISTS public.laporan;
DROP TABLE IF EXISTS public.collection;
DROP TABLE IF EXISTS public.gambar;
DROP TABLE IF EXISTS public.tag;
DROP TABLE IF EXISTS public.admin;
DROP TABLE IF EXISTS public.pengguna;
DROP TABLE IF EXISTS public.users;

-- CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE public.admin (
    id_user integer NOT NULL
);

CREATE TABLE public.collection (
    id_list integer NOT NULL,
    id_pengguna integer NOT NULL,
    nama_list character varying(255) NOT NULL,
    deskripsi_list character varying(255) NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.collection_gambar (
    id_collection integer NOT NULL,
    id_gambar integer NOT NULL,
    saved_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE public.collection ALTER COLUMN id_list ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.collection_id_list_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.gambar (
    id_gambar integer NOT NULL,
    id_pengguna integer NOT NULL,
    judul character varying(20),
    deskripsi character varying(120),
    image_url character varying(500),
    file_size bigint,
    uploaded_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE public.gambar ALTER COLUMN id_gambar ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.gambar_id_gambar_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.laporan (
    id_laporan integer NOT NULL,
    id_pengguna integer NOT NULL,
    id_gambar integer NOT NULL,
    kategori_laporan character varying(50) NOT NULL,
    deskripsi_laporan character varying(500),
    status character varying(20) NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT jenis_status CHECK (((status)::text = ANY ((ARRAY['pending'::character varying, 'selesai'::character varying])::text[])))
);

ALTER TABLE public.laporan ALTER COLUMN id_laporan ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.laporan_id_laporan_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.log_laporan (
    id_log integer NOT NULL,
    id_admin integer NOT NULL,
    id_laporan integer NOT NULL,
    action character varying(30) NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT jenis_action CHECK (((action)::text = ANY ((ARRAY['hapus'::character varying, 'tidak hapus'::character varying])::text[])))
);

ALTER TABLE public.log_laporan ALTER COLUMN id_log ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.log_laporan_id_log_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.pengguna (
    id_user integer NOT NULL
);

CREATE TABLE public.tag (
    id_tag integer NOT NULL,
    nama_tag character varying(255) NOT NULL
);

ALTER TABLE public.tag ALTER COLUMN id_tag ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.tag_id_tag_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.tag_mapping (
    id_gambar integer NOT NULL,
    id_tag integer NOT NULL
);

CREATE TABLE public.users (
    id_user integer NOT NULL,
    username character varying(100) NOT NULL,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL
);

ALTER TABLE public.users ALTER COLUMN id_user ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.users_id_user_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

ALTER TABLE ONLY public.admin
    ADD CONSTRAINT admin_pkey PRIMARY KEY (id_user);

ALTER TABLE ONLY public.collection
    ADD CONSTRAINT collection_pkey PRIMARY KEY (id_list);

ALTER TABLE ONLY public.gambar
    ADD CONSTRAINT gambar_pkey PRIMARY KEY (id_gambar);

ALTER TABLE ONLY public.log_laporan
    ADD CONSTRAINT id_lapor UNIQUE (id_laporan);

ALTER TABLE ONLY public.log_laporan
    ADD CONSTRAINT log_laporan_pkey PRIMARY KEY (id_log);

ALTER TABLE ONLY public.pengguna
    ADD CONSTRAINT pengguna_pkey PRIMARY KEY (id_user);

ALTER TABLE ONLY public.collection_gambar
    ADD CONSTRAINT pk_collection_gambar PRIMARY KEY (id_collection, id_gambar);

ALTER TABLE ONLY public.laporan
    ADD CONSTRAINT pk_laporan PRIMARY KEY (id_laporan);

ALTER TABLE ONLY public.tag_mapping
    ADD CONSTRAINT pk_tag_mapping PRIMARY KEY (id_tag, id_gambar);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT pk_user PRIMARY KEY (id_user);

ALTER TABLE ONLY public.tag
    ADD CONSTRAINT tag_pkey PRIMARY KEY (id_tag);

ALTER TABLE ONLY public.laporan
    ADD CONSTRAINT uniqlaporan UNIQUE (id_gambar, id_pengguna);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_unique UNIQUE (email);

ALTER TABLE ONLY public.admin
    ADD CONSTRAINT fk_admin FOREIGN KEY (id_user) REFERENCES public.users(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.log_laporan
    ADD CONSTRAINT fk_admin FOREIGN KEY (id_admin) REFERENCES public.admin(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.collection_gambar
    ADD CONSTRAINT fk_gambar FOREIGN KEY (id_gambar) REFERENCES public.gambar(id_gambar) ON DELETE CASCADE;

ALTER TABLE ONLY public.gambar
    ADD CONSTRAINT fk_gambar FOREIGN KEY (id_pengguna) REFERENCES public.pengguna(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.laporan
    ADD CONSTRAINT fk_gambar FOREIGN KEY (id_gambar) REFERENCES public.gambar(id_gambar) ON DELETE CASCADE;

ALTER TABLE ONLY public.tag_mapping
    ADD CONSTRAINT fk_gambar FOREIGN KEY (id_gambar) REFERENCES public.gambar(id_gambar) ON DELETE CASCADE;

ALTER TABLE ONLY public.collection_gambar
    ADD CONSTRAINT fk_koleksi FOREIGN KEY (id_collection) REFERENCES public.collection(id_list) ON DELETE CASCADE;

ALTER TABLE ONLY public.log_laporan
    ADD CONSTRAINT fk_laporan FOREIGN KEY (id_laporan) REFERENCES public.laporan(id_laporan) ON DELETE CASCADE;

ALTER TABLE ONLY public.collection
    ADD CONSTRAINT fk_pengguna FOREIGN KEY (id_pengguna) REFERENCES public.pengguna(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.laporan
    ADD CONSTRAINT fk_pengguna FOREIGN KEY (id_pengguna) REFERENCES public.pengguna(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.pengguna
    ADD CONSTRAINT fk_pengguna FOREIGN KEY (id_user) REFERENCES public.users(id_user) ON DELETE CASCADE;

ALTER TABLE ONLY public.tag_mapping
    ADD CONSTRAINT fk_tag FOREIGN KEY (id_tag) REFERENCES public.tag(id_tag) ON DELETE CASCADE;

-- 1. DATA USERS (1 admin + 29 pengguna)
INSERT INTO users (username, email, password_hash)
VALUES
('johndoe', 'johndoe@gmail.com', crypt('john', gen_salt('bf', 10))),
('alice', 'alice@gmail.com', crypt('alice', gen_salt('bf', 10))),
('bella', 'bella@gmail.com', crypt('bella', gen_salt('bf', 10))),
('charlie', 'charlie@gmail.com', crypt('charlie', gen_salt('bf', 10))),
('diana', 'diana@gmail.com', crypt('diana', gen_salt('bf', 10))),
('elena', 'elena@gmail.com', crypt('elena', gen_salt('bf', 10))),
('felix', 'felix@gmail.com', crypt('felix', gen_salt('bf', 10))),
('grace', 'grace@gmail.com', crypt('grace', gen_salt('bf', 10))),
('henry', 'henry@gmail.com', crypt('henry', gen_salt('bf', 10))),
('isabella', 'isabella@gmail.com', crypt('isabella', gen_salt('bf', 10))),
('jack', 'jack@gmail.com', crypt('jack', gen_salt('bf', 10))),
('karen', 'karen@gmail.com', crypt('karen', gen_salt('bf', 10))),
('leo', 'leo@gmail.com', crypt('leo', gen_salt('bf', 10))),
('mia', 'mia@gmail.com', crypt('mia', gen_salt('bf', 10))),
('noah', 'noah@gmail.com', crypt('noah', gen_salt('bf', 10))),
('olivia', 'olivia@gmail.com', crypt('olivia', gen_salt('bf', 10))),
('peter', 'peter@gmail.com', crypt('peter', gen_salt('bf', 10))),
('quinn', 'quinn@gmail.com', crypt('quinn', gen_salt('bf', 10))),
('ruby', 'ruby@gmail.com', crypt('ruby', gen_salt('bf', 10))),
('sam', 'sam@gmail.com', crypt('sam', gen_salt('bf', 10))),
('taylor', 'taylor@gmail.com', crypt('taylor', gen_salt('bf', 10))),
('uma', 'uma@gmail.com', crypt('uma', gen_salt('bf', 10))),
('victor', 'victor@gmail.com', crypt('victor', gen_salt('bf', 10))),
('willow', 'willow@gmail.com', crypt('willow', gen_salt('bf', 10))),
('xavier', 'xavier@gmail.com', crypt('xavier', gen_salt('bf', 10))),
('yuna', 'yuna@gmail.com', crypt('yuna', gen_salt('bf', 10))),
('zack', 'zack@gmail.com', crypt('zack', gen_salt('bf', 10))),
('amelia', 'amelia@gmail.com', crypt('amelia', gen_salt('bf', 10))),
('benjamin', 'benjamin@gmail.com', crypt('benjamin', gen_salt('bf', 10))),
('clara', 'clara@gmail.com', crypt('clara', gen_salt('bf', 10)));

-- 2. DATA ADMIN
INSERT INTO admin (id_user)
SELECT id_user FROM users WHERE username = 'johndoe';

-- 3. DATA PENGGUNA
INSERT INTO pengguna (id_user)
SELECT id_user FROM users WHERE username IN (
    'alice',
    'bella',
    'charlie',
    'diana',
    'elena',
    'felix',
    'grace',
    'henry',
    'isabella',
    'jack',
    'karen',
    'leo',
    'mia',
    'noah',
    'olivia',
    'peter',
    'quinn',
    'ruby',
    'sam',
    'taylor',
    'uma',
    'victor',
    'willow',
    'xavier',
    'yuna',
    'zack',
    'amelia',
    'benjamin',
    'clara'
);

-- 4. DATA GAMBAR (2 gambar untuk setiap pengguna = 58 gambar)
INSERT INTO gambar (id_pengguna, judul, deskripsi, image_url, file_size)
VALUES
((SELECT id_user FROM users WHERE username = 'alice'), 'Morning Coffee', 'A cup of coffee on a beautiful morning.', 'https://picsum.photos/id/30/800/600', 245000),
((SELECT id_user FROM users WHERE username = 'alice'), 'Mountain View', 'Beautiful mountain scenery.', 'https://picsum.photos/id/29/800/600', 320000),
((SELECT id_user FROM users WHERE username = 'bella'), 'Ocean Blue', 'A beautiful view of the ocean.', 'https://picsum.photos/id/37/800/600', 280000),
((SELECT id_user FROM users WHERE username = 'bella'), 'Green Forest', 'A peaceful green forest.', 'https://picsum.photos/id/10/800/600', 410000),
((SELECT id_user FROM users WHERE username = 'charlie'), 'City Lights', 'Beautiful city lights at night.', 'https://picsum.photos/id/1011/800/600', 350000),
((SELECT id_user FROM users WHERE username = 'charlie'), 'Cute Cat', 'A cute cat sitting on the floor.', 'https://picsum.photos/id/40/800/600', 190000),
((SELECT id_user FROM users WHERE username = 'diana'), 'Architecture', 'Modern building architecture.', 'https://picsum.photos/id/48/800/600', 375000),
((SELECT id_user FROM users WHERE username = 'diana'), 'Flower Garden', 'Colorful flowers in a garden.', 'https://picsum.photos/id/152/800/600', 215000),
((SELECT id_user FROM users WHERE username = 'elena'), 'Street Photo', 'A beautiful street photography moment.', 'https://picsum.photos/id/1031/800/600', 290000),
((SELECT id_user FROM users WHERE username = 'elena'), 'Sunset Sky', 'Beautiful sunset in the evening.', 'https://picsum.photos/id/1056/800/600', 330000),
((SELECT id_user FROM users WHERE username = 'felix'), 'Cozy Reading', 'A quiet reading moment.', 'https://picsum.photos/id/24/800/600', 210000),
((SELECT id_user FROM users WHERE username = 'felix'), 'Desert Road', 'A scenic road through the desert.', 'https://picsum.photos/id/20/800/600', 305000),
((SELECT id_user FROM users WHERE username = 'grace'), 'Fresh Dessert', 'A delicious sweet dessert.', 'https://picsum.photos/id/42/800/600', 180000),
((SELECT id_user FROM users WHERE username = 'grace'), 'Golden Beach', 'Warm sunlight over the beach.', 'https://picsum.photos/id/43/800/600', 260000),
((SELECT id_user FROM users WHERE username = 'henry'), 'Urban Detail', 'Interesting details in the city.', 'https://picsum.photos/id/44/800/600', 225000),
((SELECT id_user FROM users WHERE username = 'henry'), 'Little Puppy', 'A playful puppy outdoors.', 'https://picsum.photos/id/45/800/600', 195000),
((SELECT id_user FROM users WHERE username = 'isabella'), 'Colorful Market', 'A lively local market scene.', 'https://picsum.photos/id/46/800/600', 275000),
((SELECT id_user FROM users WHERE username = 'isabella'), 'Blue Horizon', 'The ocean meets the sky.', 'https://picsum.photos/id/47/800/600', 315000),
((SELECT id_user FROM users WHERE username = 'jack'), 'Spring Flowers', 'Flowers blooming in spring.', 'https://picsum.photos/id/48/800/600', 205000),
((SELECT id_user FROM users WHERE username = 'jack'), 'Evening Walk', 'A peaceful evening walk.', 'https://picsum.photos/id/49/800/600', 235000),
((SELECT id_user FROM users WHERE username = 'karen'), 'Minimal Desk', 'A clean and simple workspace.', 'https://picsum.photos/id/50/800/600', 185000),
((SELECT id_user FROM users WHERE username = 'karen'), 'Artful Shapes', 'Creative shapes and colors.', 'https://picsum.photos/id/51/800/600', 250000),
((SELECT id_user FROM users WHERE username = 'leo'), 'Mountain Trail', 'A trail with scenic views.', 'https://picsum.photos/id/52/800/600', 295000),
((SELECT id_user FROM users WHERE username = 'leo'), 'Weekend Brunch', 'A lovely weekend brunch.', 'https://picsum.photos/id/53/800/600', 220000),
((SELECT id_user FROM users WHERE username = 'mia'), 'Rainy Window', 'Raindrops on a window.', 'https://picsum.photos/id/54/800/600', 175000),
((SELECT id_user FROM users WHERE username = 'mia'), 'Modern Museum', 'A contemporary museum exterior.', 'https://picsum.photos/id/55/800/600', 340000),
((SELECT id_user FROM users WHERE username = 'noah'), 'Forest Path', 'A path through green trees.', 'https://picsum.photos/id/56/800/600', 285000),
((SELECT id_user FROM users WHERE username = 'noah'), 'Travel Journal', 'Memories from a journey.', 'https://picsum.photos/id/57/800/600', 230000),
((SELECT id_user FROM users WHERE username = 'olivia'), 'Playful Kitten', 'A kitten enjoying the sunshine.', 'https://picsum.photos/id/58/800/600', 200000),
((SELECT id_user FROM users WHERE username = 'olivia'), 'Pink Sunset', 'A pink sunset over the sea.', 'https://picsum.photos/id/59/800/600', 310000),
((SELECT id_user FROM users WHERE username = 'peter'), 'City Bicycle', 'A bicycle on a quiet street.', 'https://picsum.photos/id/60/800/600', 190000),
((SELECT id_user FROM users WHERE username = 'peter'), 'Homemade Pasta', 'A plate of homemade pasta.', 'https://picsum.photos/id/61/800/600', 240000),
((SELECT id_user FROM users WHERE username = 'quinn'), 'Cloudy Peaks', 'Clouds above mountain peaks.', 'https://picsum.photos/id/62/800/600', 330000),
((SELECT id_user FROM users WHERE username = 'quinn'), 'Vintage Camera', 'A vintage camera close-up.', 'https://picsum.photos/id/63/800/600', 270000),
((SELECT id_user FROM users WHERE username = 'ruby'), 'Tropical Leaves', 'Green leaves in tropical light.', 'https://picsum.photos/id/64/800/600', 215000),
((SELECT id_user FROM users WHERE username = 'ruby'), 'Night Skyline', 'A glowing city skyline.', 'https://picsum.photos/id/65/800/600', 355000),
((SELECT id_user FROM users WHERE username = 'sam'), 'Tiny Succulent', 'A small plant on a desk.', 'https://picsum.photos/id/66/800/600', 165000),
((SELECT id_user FROM users WHERE username = 'sam'), 'Open Road', 'An open road in the countryside.', 'https://picsum.photos/id/67/800/600', 300000),
((SELECT id_user FROM users WHERE username = 'taylor'), 'Artisan Bread', 'Freshly baked artisan bread.', 'https://picsum.photos/id/68/800/600', 205000),
((SELECT id_user FROM users WHERE username = 'taylor'), 'Seaside Pier', 'A wooden pier by the ocean.', 'https://picsum.photos/id/69/800/600', 290000),
((SELECT id_user FROM users WHERE username = 'uma'), 'Portrait Mood', 'A natural portrait photograph.', 'https://picsum.photos/id/70/800/600', 260000),
((SELECT id_user FROM users WHERE username = 'uma'), 'Color Study', 'A study of bright colors.', 'https://picsum.photos/id/71/800/600', 220000),
((SELECT id_user FROM users WHERE username = 'victor'), 'Quiet Library', 'A calm library interior.', 'https://picsum.photos/id/72/800/600', 280000),
((SELECT id_user FROM users WHERE username = 'victor'), 'Autumn Leaves', 'Warm autumn leaves on a path.', 'https://picsum.photos/id/73/800/600', 235000),
((SELECT id_user FROM users WHERE username = 'willow'), 'Snowy Cabin', 'A cabin in a winter landscape.', 'https://picsum.photos/id/74/800/600', 365000),
((SELECT id_user FROM users WHERE username = 'willow'), 'Fresh Smoothie', 'A colorful fruit smoothie.', 'https://picsum.photos/id/75/800/600', 195000),
((SELECT id_user FROM users WHERE username = 'xavier'), 'Coastal Cliffs', 'Cliffs above the blue sea.', 'https://picsum.photos/id/76/800/600', 325000),
((SELECT id_user FROM users WHERE username = 'xavier'), 'Flower Detail', 'A close-up of a flower.', 'https://picsum.photos/id/77/800/600', 185000),
((SELECT id_user FROM users WHERE username = 'yuna'), 'Golden Fields', 'Sunlight over open fields.', 'https://picsum.photos/id/78/800/600', 275000),
((SELECT id_user FROM users WHERE username = 'yuna'), 'Creative Studio', 'A bright creative workspace.', 'https://picsum.photos/id/79/800/600', 255000),
((SELECT id_user FROM users WHERE username = 'zack'), 'Bridge View', 'A bridge across the river.', 'https://picsum.photos/id/80/800/600', 310000),
((SELECT id_user FROM users WHERE username = 'zack'), 'Paws At Play', 'A pet playing outside.', 'https://picsum.photos/id/81/800/600', 205000),
((SELECT id_user FROM users WHERE username = 'amelia'), 'Fresh Market', 'Fresh produce at a market.', 'https://picsum.photos/id/82/800/600', 230000),
((SELECT id_user FROM users WHERE username = 'amelia'), 'Blue Door', 'A colorful door in the city.', 'https://picsum.photos/id/83/800/600', 190000),
((SELECT id_user FROM users WHERE username = 'benjamin'), 'Lake Reflection', 'Mountains reflected in a lake.', 'https://picsum.photos/id/84/800/600', 345000),
((SELECT id_user FROM users WHERE username = 'benjamin'), 'Fashion Detail', 'A simple fashion detail.', 'https://picsum.photos/id/85/800/600', 215000),
((SELECT id_user FROM users WHERE username = 'clara'), 'Ocean Waves', 'Waves rolling toward the shore.', 'https://picsum.photos/id/86/800/600', 300000),
((SELECT id_user FROM users WHERE username = 'clara'), 'Starry Evening', 'A peaceful evening sky.', 'https://picsum.photos/id/87/800/600', 275000);

-- 5. DATA TAG
INSERT INTO tag (nama_tag) VALUES
('Nature'),
('Photography'),
('Landscape'),
('Food'),
('Travel'),
('Animal'),
('Architecture'),
('Flowers'),
('City'),
('Sunset'),
('Lifestyle'),
('Ocean'),
('Technology'),
('Art'),
('Portrait'),
('Fashion');

-- 6. DATA TAG_MAPPING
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
        ('Cute Cat', 'Photography'),
        ('Architecture', 'Architecture'),
        ('Architecture', 'City'),
        ('Flower Garden', 'Flowers'),
        ('Flower Garden', 'Nature'),
        ('Street Photo', 'Photography'),
        ('Street Photo', 'City'),
        ('Sunset Sky', 'Sunset'),
        ('Sunset Sky', 'Landscape'),
        ('Cozy Reading', 'Lifestyle'),
        ('Cozy Reading', 'Photography'),
        ('Desert Road', 'Travel'),
        ('Desert Road', 'Landscape'),
        ('Fresh Dessert', 'Food'),
        ('Fresh Dessert', 'Lifestyle'),
        ('Golden Beach', 'Ocean'),
        ('Golden Beach', 'Travel'),
        ('Urban Detail', 'Architecture'),
        ('Urban Detail', 'Photography'),
        ('Little Puppy', 'Animal'),
        ('Little Puppy', 'Lifestyle'),
        ('Colorful Market', 'Food'),
        ('Colorful Market', 'Travel'),
        ('Blue Horizon', 'Ocean'),
        ('Blue Horizon', 'Nature'),
        ('Spring Flowers', 'Flowers'),
        ('Spring Flowers', 'Nature'),
        ('Evening Walk', 'Sunset'),
        ('Evening Walk', 'Lifestyle'),
        ('Minimal Desk', 'Technology'),
        ('Minimal Desk', 'Lifestyle'),
        ('Artful Shapes', 'Art'),
        ('Artful Shapes', 'Photography'),
        ('Mountain Trail', 'Nature'),
        ('Mountain Trail', 'Travel'),
        ('Weekend Brunch', 'Food'),
        ('Weekend Brunch', 'Lifestyle'),
        ('Rainy Window', 'Lifestyle'),
        ('Rainy Window', 'Photography'),
        ('Modern Museum', 'Architecture'),
        ('Modern Museum', 'Art'),
        ('Forest Path', 'Nature'),
        ('Forest Path', 'Landscape'),
        ('Travel Journal', 'Travel'),
        ('Travel Journal', 'Art'),
        ('Playful Kitten', 'Animal'),
        ('Playful Kitten', 'Lifestyle'),
        ('Pink Sunset', 'Sunset'),
        ('Pink Sunset', 'Ocean'),
        ('City Bicycle', 'City'),
        ('City Bicycle', 'Lifestyle'),
        ('Homemade Pasta', 'Food'),
        ('Homemade Pasta', 'Photography'),
        ('Cloudy Peaks', 'Nature'),
        ('Cloudy Peaks', 'Landscape'),
        ('Vintage Camera', 'Photography'),
        ('Vintage Camera', 'Technology'),
        ('Tropical Leaves', 'Nature'),
        ('Tropical Leaves', 'Flowers'),
        ('Night Skyline', 'City'),
        ('Night Skyline', 'Architecture'),
        ('Tiny Succulent', 'Nature'),
        ('Tiny Succulent', 'Lifestyle'),
        ('Open Road', 'Travel'),
        ('Open Road', 'Landscape'),
        ('Artisan Bread', 'Food'),
        ('Artisan Bread', 'Lifestyle'),
        ('Seaside Pier', 'Ocean'),
        ('Seaside Pier', 'Travel'),
        ('Portrait Mood', 'Portrait'),
        ('Portrait Mood', 'Photography'),
        ('Color Study', 'Art'),
        ('Color Study', 'Photography'),
        ('Quiet Library', 'Architecture'),
        ('Quiet Library', 'Lifestyle'),
        ('Autumn Leaves', 'Nature'),
        ('Autumn Leaves', 'Travel'),
        ('Snowy Cabin', 'Travel'),
        ('Snowy Cabin', 'Architecture'),
        ('Fresh Smoothie', 'Food'),
        ('Fresh Smoothie', 'Lifestyle'),
        ('Coastal Cliffs', 'Ocean'),
        ('Coastal Cliffs', 'Landscape'),
        ('Flower Detail', 'Flowers'),
        ('Flower Detail', 'Photography'),
        ('Golden Fields', 'Nature'),
        ('Golden Fields', 'Sunset'),
        ('Creative Studio', 'Art'),
        ('Creative Studio', 'Lifestyle'),
        ('Bridge View', 'Architecture'),
        ('Bridge View', 'Travel'),
        ('Paws At Play', 'Animal'),
        ('Paws At Play', 'Lifestyle'),
        ('Fresh Market', 'Food'),
        ('Fresh Market', 'Travel'),
        ('Blue Door', 'Architecture'),
        ('Blue Door', 'Photography'),
        ('Lake Reflection', 'Nature'),
        ('Lake Reflection', 'Landscape'),
        ('Fashion Detail', 'Fashion'),
        ('Fashion Detail', 'Photography'),
        ('Ocean Waves', 'Ocean'),
        ('Ocean Waves', 'Nature'),
        ('Starry Evening', 'Sunset'),
        ('Starry Evening', 'Travel')
    ) AS data(judul, nama_tag)
JOIN gambar g ON g.judul = data.judul
JOIN tag t ON t.nama_tag = data.nama_tag;

-- 7. DATA COLLECTION (satu koleksi untuk setiap pengguna)
INSERT INTO collection (id_pengguna, nama_list, deskripsi_list)
VALUES
((SELECT id_user FROM users WHERE username = 'alice'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'bella'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'charlie'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'diana'), 'Daily Moments', 'A collection of everyday moments.'),
((SELECT id_user FROM users WHERE username = 'elena'), 'Creative Gallery', 'Creative photos and visual ideas.'),
((SELECT id_user FROM users WHERE username = 'felix'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'grace'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'henry'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'isabella'), 'Daily Moments', 'A collection of everyday moments.'),
((SELECT id_user FROM users WHERE username = 'jack'), 'Creative Gallery', 'Creative photos and visual ideas.'),
((SELECT id_user FROM users WHERE username = 'karen'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'leo'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'mia'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'noah'), 'Daily Moments', 'A collection of everyday moments.'),
((SELECT id_user FROM users WHERE username = 'olivia'), 'Creative Gallery', 'Creative photos and visual ideas.'),
((SELECT id_user FROM users WHERE username = 'peter'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'quinn'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'ruby'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'sam'), 'Daily Moments', 'A collection of everyday moments.'),
((SELECT id_user FROM users WHERE username = 'taylor'), 'Creative Gallery', 'Creative photos and visual ideas.'),
((SELECT id_user FROM users WHERE username = 'uma'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'victor'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'willow'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'xavier'), 'Daily Moments', 'A collection of everyday moments.'),
((SELECT id_user FROM users WHERE username = 'yuna'), 'Creative Gallery', 'Creative photos and visual ideas.'),
((SELECT id_user FROM users WHERE username = 'zack'), 'My Favorites', 'My favorite pictures.'),
((SELECT id_user FROM users WHERE username = 'amelia'), 'Travel Inspiration', 'Pictures for future travel inspiration.'),
((SELECT id_user FROM users WHERE username = 'benjamin'), 'Photography Ideas', 'Interesting photography references.'),
((SELECT id_user FROM users WHERE username = 'clara'), 'Daily Moments', 'A collection of everyday moments.');

-- 8. DATA COLLECTION_GAMBAR
-- Setiap koleksi menyimpan dua gambar dari pengguna lain.
INSERT INTO collection_gambar (id_collection, id_gambar)
SELECT c.id_list, g.id_gambar
FROM (
    VALUES
        ('alice', 'My Favorites', 'Ocean Blue'),
        ('alice', 'My Favorites', 'City Lights'),
        ('bella', 'Travel Inspiration', 'City Lights'),
        ('bella', 'Travel Inspiration', 'Architecture'),
        ('charlie', 'Photography Ideas', 'Architecture'),
        ('charlie', 'Photography Ideas', 'Street Photo'),
        ('diana', 'Daily Moments', 'Street Photo'),
        ('diana', 'Daily Moments', 'Cozy Reading'),
        ('elena', 'Creative Gallery', 'Cozy Reading'),
        ('elena', 'Creative Gallery', 'Fresh Dessert'),
        ('felix', 'My Favorites', 'Fresh Dessert'),
        ('felix', 'My Favorites', 'Urban Detail'),
        ('grace', 'Travel Inspiration', 'Urban Detail'),
        ('grace', 'Travel Inspiration', 'Colorful Market'),
        ('henry', 'Photography Ideas', 'Colorful Market'),
        ('henry', 'Photography Ideas', 'Spring Flowers'),
        ('isabella', 'Daily Moments', 'Spring Flowers'),
        ('isabella', 'Daily Moments', 'Minimal Desk'),
        ('jack', 'Creative Gallery', 'Minimal Desk'),
        ('jack', 'Creative Gallery', 'Mountain Trail'),
        ('karen', 'My Favorites', 'Mountain Trail'),
        ('karen', 'My Favorites', 'Rainy Window'),
        ('leo', 'Travel Inspiration', 'Rainy Window'),
        ('leo', 'Travel Inspiration', 'Forest Path'),
        ('mia', 'Photography Ideas', 'Forest Path'),
        ('mia', 'Photography Ideas', 'Playful Kitten'),
        ('noah', 'Daily Moments', 'Playful Kitten'),
        ('noah', 'Daily Moments', 'City Bicycle'),
        ('olivia', 'Creative Gallery', 'City Bicycle'),
        ('olivia', 'Creative Gallery', 'Cloudy Peaks'),
        ('peter', 'My Favorites', 'Cloudy Peaks'),
        ('peter', 'My Favorites', 'Tropical Leaves'),
        ('quinn', 'Travel Inspiration', 'Tropical Leaves'),
        ('quinn', 'Travel Inspiration', 'Tiny Succulent'),
        ('ruby', 'Photography Ideas', 'Tiny Succulent'),
        ('ruby', 'Photography Ideas', 'Artisan Bread'),
        ('sam', 'Daily Moments', 'Artisan Bread'),
        ('sam', 'Daily Moments', 'Portrait Mood'),
        ('taylor', 'Creative Gallery', 'Portrait Mood'),
        ('taylor', 'Creative Gallery', 'Quiet Library'),
        ('uma', 'My Favorites', 'Quiet Library'),
        ('uma', 'My Favorites', 'Snowy Cabin'),
        ('victor', 'Travel Inspiration', 'Snowy Cabin'),
        ('victor', 'Travel Inspiration', 'Coastal Cliffs'),
        ('willow', 'Photography Ideas', 'Coastal Cliffs'),
        ('willow', 'Photography Ideas', 'Golden Fields'),
        ('xavier', 'Daily Moments', 'Golden Fields'),
        ('xavier', 'Daily Moments', 'Bridge View'),
        ('yuna', 'Creative Gallery', 'Bridge View'),
        ('yuna', 'Creative Gallery', 'Fresh Market'),
        ('zack', 'My Favorites', 'Fresh Market'),
        ('zack', 'My Favorites', 'Lake Reflection'),
        ('amelia', 'Travel Inspiration', 'Lake Reflection'),
        ('amelia', 'Travel Inspiration', 'Ocean Waves'),
        ('benjamin', 'Photography Ideas', 'Ocean Waves'),
        ('benjamin', 'Photography Ideas', 'Morning Coffee'),
        ('clara', 'Daily Moments', 'Morning Coffee'),
        ('clara', 'Daily Moments', 'Ocean Blue')
    ) AS data(username, nama_list, judul)
JOIN users u ON u.username = data.username
JOIN collection c ON c.id_pengguna = u.id_user AND c.nama_list = data.nama_list
JOIN gambar g ON g.judul = data.judul;

-- 9. DATA LAPORAN (status harus pending atau selesai sesuai CHECK Data.sql)
INSERT INTO laporan (id_pengguna, id_gambar, kategori_laporan, deskripsi_laporan, status)
VALUES
((SELECT id_user FROM users WHERE username = 'alice'), (SELECT id_gambar FROM gambar WHERE judul = 'City Lights'), 'Spam', 'This picture appears to contain spam content.', 'pending'),
((SELECT id_user FROM users WHERE username = 'bella'), (SELECT id_gambar FROM gambar WHERE judul = 'Cute Cat'), 'Inappropriate', 'Please review this picture.', 'pending'),
((SELECT id_user FROM users WHERE username = 'charlie'), (SELECT id_gambar FROM gambar WHERE judul = 'Morning Coffee'), 'Copyright', 'Possible copyrighted content.', 'selesai');

-- 10. DATA LOG_LAPORAN
INSERT INTO log_laporan (id_admin, id_laporan, action)
SELECT (SELECT id_user FROM users WHERE username = 'johndoe'), l.id_laporan, 'tidak hapus'
FROM laporan l
WHERE l.kategori_laporan = 'Copyright';

-- 11. CEK JUMLAH DATA
SELECT 'users' AS tabel, COUNT(*) AS jumlah FROM users
UNION ALL SELECT 'admin', COUNT(*) FROM admin
UNION ALL SELECT 'pengguna', COUNT(*) FROM pengguna
UNION ALL SELECT 'gambar', COUNT(*) FROM gambar
UNION ALL SELECT 'tag', COUNT(*) FROM tag
UNION ALL SELECT 'tag_mapping', COUNT(*) FROM tag_mapping
UNION ALL SELECT 'collection', COUNT(*) FROM collection
UNION ALL SELECT 'collection_gambar', COUNT(*) FROM collection_gambar
UNION ALL SELECT 'laporan', COUNT(*) FROM laporan
UNION ALL SELECT 'log_laporan', COUNT(*) FROM log_laporan;

COMMIT;