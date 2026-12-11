## Alur Gambar dari Upload hingga Tampil

### 1. Tentukan folder penyimpanan

Di `application.properties`:

```properties
app.upload.dir=./uploads
```

Nilai `./uploads` adalah folder fisik di komputer/server. Itu bukan URL browser.

### 2. File disimpan ke folder lokal

`FileStorageService` menerima nilai tersebut melalui `@Value`:

```java
@Value("${app.upload.dir}") String uploadDir
```

Spring membaca `app.upload.dir`, lalu memberikannya sebagai nilai `uploadDir`. Service mengubahnya menjadi path absolut, membuat nama file unik, lalu menyimpan file.

Contoh:

```text
File fisik: C:/project/uploads/abc.jpg
Nama file:  abc.jpg
```

### 3. Database menyimpan nama file

`PictureRepository` menyimpan nama file, misalnya `abc.jpg`, ke kolom `image_url`.

Database menyimpan metadata dan nama file; isi gambar tetap berada di folder lokal.

### 4. `UploadDirConfig` memetakan URL ke folder lokal

`UploadDirConfig` juga membaca `app.upload.dir` secara terpisah. Kelas ini tidak menerima path dari `FileStorageService`.

Konfigurasinya memiliki dua bagian:

```java
registry.addResourceHandler("/uploads/**")
        .addResourceLocations("file:" + localUploadPath + "/");
```

- `/uploads/**` adalah pola URL yang diminta browser.
- `file:.../uploads/` adalah lokasi fisik tempat Spring mencari file.

### 5. Service membentuk URL untuk gambar

Ketika mengambil daftar gambar, `PictureService` mengubah nama file dari database menjadi URL aplikasi:

```text
Nama dari database: abc.jpg
URL untuk browser:  /uploads/abc.jpg
```

### 6. Controller mengirim daftar ke halaman Explore

Controller memanggil service, lalu memasukkan hasilnya ke `Model`:

```text
Model key: photos
Isi:       daftar PhotoResponse
```

### 7. Thymeleaf memasang URL ke elemen gambar

Template mengulang setiap item pada `photos`, lalu memasang URL-nya ke `src`:

```html
<img
  th:each="photo : ${photos}"
  th:src="${photo.image_url}"
  th:alt="${photo.judul}"
/>
```

### 8. Browser meminta file gambar

Browser menerima `src` seperti `/uploads/abc.jpg`, lalu meminta URL tersebut ke aplikasi. Resource handler mencocokkan `/uploads/**` dan membaca file terkait dari folder fisik.

```text
URL browser:  /uploads/abc.jpg
Folder fisik: C:/project/uploads/abc.jpg
```

**Ringkasnya:** `FileStorageService` menulis file ke disk, database menyimpan nama file, `PictureService` membentuk URL, Thymeleaf memasang URL ke `src`, dan `UploadDirConfig` menyajikan file dari folder lokal.
