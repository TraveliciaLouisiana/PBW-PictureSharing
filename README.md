# SHASHIN - PBW - Picture Sharing

## 1. Technology Stack

| Teknologi       | Versi / Keterangan                       |
| --------------- | ---------------------------------------- |
| Java            | 21                                       |
| Spring Boot     | 4.2.0                                    |
| Build Tool      | Gradle Kotlin DSL                        |
| Database        | PostgreSQL                               |
| Database Access | Spring JDBC                              |
| Backend         | Spring MVC                               |
| Frontend        | Thymeleaf, HTML, CSS, Vanilla JavaScript |
| Authentication  | Spring Security                          |
| Validation      | Jakarta Bean Validation                  |

## 2. Fitur Utama

### a. Administrator

    - User Management (CRUD): Fitur untuk mengelola setiap akun pengguna.
    - Tag Management (CRD) : Fitur untuk mengelola setiap tag gambar dan menambahkan tag baru.
    - Reports Management : Fitur untuk mengelola setiap laporan mengenai gambar yang dibuat oleh pengguna. (Fitur tambahan)
    - statistic image dan Tag: Fitur grafik berupa statistik jumlah gambar dan tag yang ada pada sistem.

### b. pengguna

    - upload image: Fitur upload gambar ke sistem dengan judul, deskripsi serta tag yang bisa dikustomisasi.
    - explore image: Fitur untuk mencari dan melihat gambar di sistem dengan search dan filtering by tag.
    - Collections : Fitur untuk menyimpan setiap gambar ke private folder milik pengguna (Fitur tambahan)
    - Report Picture : Fitur untuk melaporkan gambar oleh pengguna dengan 5 kategori (Fitur tambahan)

## 3. cara menjalankan

### a. Setup Application.properties

pastikan application.properties sudah memiliki url database postgreSQL lokal dan juga username serta password di komputer.
Contoh:

```
spring.application.name=Shashin
spring.datasource.url=jdbc:postgresql://localhost:5432/TubesPBW
spring.datasource.username=postgres
spring.datasource.password=""
spring.datasource.hikari.maximum-pool-size=10
app.upload.dir=./uploads
spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=25MB

```

### b. Jalankan database schema database

Data.sql : schema tabel database sistem
Shashin_data.sql = data dummy akun admin dan pengguna serta tag gambar

### c. build dan jalankan

Buka 2 terminal

Terminal 1:

```
./gradlew build --continuous
```

Terminal 2:

```
./gradlew :bootRun
```

Aplikasi menggunakan PostgreSQL sebagai relational database.

## 4. Project Directory Structure

Struktur folder projek :

    picture-sharing/
    │
    ├── gradle/
    ├── gradlew
    ├── gradlew.bat
    ├── build.gradle.kts
    ├── settings.gradle.kts
    │
    ├── src/
    │   │
    │   ├── main/
    │       │
    │       ├── java/
    │       │   └── com/example/picturesharing/
    │       │       ├── config/
    │       │       ├── controller/
    │       │       ├── service/
    │       │       ├── repository/
    │       │       ├── model/
    │       │       ├── dto/
    │       │       ├── exception/
    │       │       └── PictureSharingApplication.java
    │       │
    │       └── resources/
    │           ├── templates/
    │           │   ├── explore.html
    │           │   ├── index.html
    │           │   ├── sign-up.html
    │           │   ├── log-in.html
    │           │   ├── collections.html
    │           │   └── admin.html
    |           |   └── profile.html
    |           |   └── users.html
    │           │
    │           ├── static/
    │           │   ├── css/
    │           │   ├── js/
    │           │   └── images/
    |           |   └── fonts/
    │           │
    │           └── application.properties
    │
    ├── uploads/
    │   └── images/
    │
    └── .gitignore
