BEGIN;
SET LOCAL search_path = public;

DROP TABLE IF EXISTS public.collection_gambar;
DROP TABLE IF EXISTS public.tag_mapping;
DROP TABLE IF EXISTS public.laporan;
DROP TABLE IF EXISTS public.collection;
DROP TABLE IF EXISTS public.gambar;
DROP TABLE IF EXISTS public.tag;
DROP TABLE IF EXISTS public.admin;
DROP TABLE IF EXISTS public.pengguna;
DROP TABLE IF EXISTS public.users;

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;

CREATE TABLE public.users (
    id_user integer GENERATED ALWAYS AS IDENTITY
        (SEQUENCE NAME public.users_id_user_seq
         START WITH 1 INCREMENT BY 1 CACHE 1),
    username character varying(100) NOT NULL,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL,
    CONSTRAINT pk_user PRIMARY KEY (id_user),
    CONSTRAINT users_email_unique UNIQUE (email)
);

CREATE TABLE public.admin (
    id_user integer NOT NULL,
    CONSTRAINT admin_pkey PRIMARY KEY (id_user),
    CONSTRAINT fk_admin FOREIGN KEY (id_user)
        REFERENCES public.users(id_user) ON DELETE CASCADE
);

CREATE TABLE public.pengguna (
    id_user integer NOT NULL,
    CONSTRAINT pengguna_pkey PRIMARY KEY (id_user),
    CONSTRAINT fk_pengguna FOREIGN KEY (id_user)
        REFERENCES public.users(id_user) ON DELETE CASCADE
);

CREATE TABLE public.tag (
    id_tag integer GENERATED ALWAYS AS IDENTITY
        (SEQUENCE NAME public.tag_id_tag_seq
         START WITH 1 INCREMENT BY 1 CACHE 1),
    nama_tag character varying(255) NOT NULL,
    CONSTRAINT tag_pkey PRIMARY KEY (id_tag)
);

CREATE TABLE public.gambar (
    id_gambar integer GENERATED ALWAYS AS IDENTITY
        (SEQUENCE NAME public.gambar_id_gambar_seq
         START WITH 1 INCREMENT BY 1 CACHE 1),
    id_pengguna integer NOT NULL,
    judul character varying(20),
    deskripsi character varying(120),
    image_url character varying(500),
    file_size bigint,
    uploaded_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT gambar_pkey PRIMARY KEY (id_gambar),
    CONSTRAINT fk_gambar_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES public.pengguna(id_user) ON DELETE CASCADE
);

CREATE TABLE public.collection (
    id_list integer GENERATED ALWAYS AS IDENTITY
        (SEQUENCE NAME public.collection_id_list_seq
         START WITH 1 INCREMENT BY 1 CACHE 1),
    id_pengguna integer NOT NULL,
    nama_list character varying(255) NOT NULL,
    deskripsi_list character varying(255) NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT collection_pkey PRIMARY KEY (id_list),
    CONSTRAINT fk_collection_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES public.pengguna(id_user) ON DELETE CASCADE
);

CREATE TABLE public.collection_gambar (
    id_collection integer NOT NULL,
    id_gambar integer NOT NULL,
    saved_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_collection_gambar PRIMARY KEY (id_collection, id_gambar),
    CONSTRAINT fk_collection_gambar_collection FOREIGN KEY (id_collection)
        REFERENCES public.collection(id_list) ON DELETE CASCADE,
    CONSTRAINT fk_collection_gambar_gambar FOREIGN KEY (id_gambar)
        REFERENCES public.gambar(id_gambar) ON DELETE CASCADE
);

CREATE TABLE public.laporan (
    id_laporan integer GENERATED ALWAYS AS IDENTITY
        (SEQUENCE NAME public.laporan_id_laporan_seq
         START WITH 1 INCREMENT BY 1 CACHE 1),
    id_pengguna integer NOT NULL,
    id_gambar integer NOT NULL,
    kategori_laporan character varying(50) NOT NULL,
    deskripsi_laporan character varying(500),
    status character varying(20) NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_laporan PRIMARY KEY (id_laporan),
    CONSTRAINT jenis_status CHECK (
        status IN ('pending', 'selesai')
    ),
    CONSTRAINT uniqlaporan UNIQUE (id_gambar, id_pengguna),
    CONSTRAINT fk_laporan_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES public.pengguna(id_user) ON DELETE CASCADE,
    CONSTRAINT fk_laporan_gambar FOREIGN KEY (id_gambar)
        REFERENCES public.gambar(id_gambar) ON DELETE CASCADE
);

CREATE TABLE public.tag_mapping (
    id_gambar integer NOT NULL,
    id_tag integer NOT NULL,
    CONSTRAINT pk_tag_mapping PRIMARY KEY (id_tag, id_gambar),
    CONSTRAINT fk_tag_mapping_gambar FOREIGN KEY (id_gambar)
        REFERENCES public.gambar(id_gambar) ON DELETE CASCADE,
    CONSTRAINT fk_tag_mapping_tag FOREIGN KEY (id_tag)
        REFERENCES public.tag(id_tag) ON DELETE CASCADE
);


INSERT INTO public.users (username, email, password_hash)
VALUES (
    'johndoe',
    'johndoe@gmail.com',
    public.crypt('john', public.gen_salt('bf', 10))
);

-- 1 data akun
INSERT INTO public.admin (id_user)
SELECT id_user
FROM public.users
WHERE username = 'johndoe';


INSERT INTO users (username, email, password_hash)
VALUES 
('johndoe','johndoe@gmail.com', 
public.crypt('john', public.gen_salt('bf', 10));
NSERT INTO users (username, email, password_hash)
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


-- 2. DATA ADMIN
INSERT INTO admin (id_user)
SELECT id_user
FROM users
WHERE username = 'shashin_admin';

-- 3. DATA TAG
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

SELECT
    (SELECT count(*) FROM public.users) AS akun,
    (SELECT count(*) FROM public.pengguna) AS pengguna,
    (SELECT count(*) FROM public.admin) AS admin,
    (SELECT count(*) FROM public.gambar) AS gambar,
    (SELECT count(*) FROM public.tag) AS tag;
