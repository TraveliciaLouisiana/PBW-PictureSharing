# Alur Signup dan Login

Dokumen ini menjelaskan alur signup dan login berdasarkan kode yang saat ini ada di project Shashin. Pola login yang aktif adalah `formLogin` bawaan Spring Security. `LoginRequest` masih tersedia sebagai DTO, tetapi belum dipakai untuk autentikasi.

Format tiap bagian: **potongan kode asli → fungsi → tahap alur**. Potongan repository hanya mencakup method yang terlibat dalam signup dan login; operasi repository lain tidak berhubungan dengan alur ini.

## Ringkasan alur

### Signup

`GET /sign-up → sign-up.html → POST /sign-up → RegisterRequest dan validasi → AuthService → PasswordEncoder → JdbcUserRepository → users dan pengguna → redirect /log-in`

### Login

`GET /log-in → log-in.html → POST /login → filter Spring Security → DaoAuthenticationProvider → CustomUserDetailsService → JdbcUserRepository dan PostgreSQL → PasswordEncoder memeriksa password → SecurityContext/session → redirect /explore`

Pada login, POST `/login` ditangani filter Spring Security. Tidak ada method POST login aktif di `UserController`.

---

# 1. Signup

## Tahap 1 — Controller menampilkan form

**File:** `src/main/java/com/example/picturesharing/controller/UserController.java`

### Potongan kode asli

```java
@GetMapping("/sign-up")
public String signUpView(Model model) {
    model.addAttribute("signUpForm", new RegisterRequest());
    return "sign-up";
}
```

### Fungsi

- Menangani `GET /sign-up`.
- Membuat objek `RegisterRequest` kosong dan menyediakannya dengan nama `signUpForm`.
- Mengembalikan template `sign-up.html`.

### Tahap alur

Browser meminta halaman signup. Controller menyiapkan objek yang akan menjadi tempat Thymeleaf mengikat nilai input form.

## Tahap 2 — Template mengikat input ke DTO

**File:** `src/main/resources/templates/sign-up.html`

### Kode template saat ini

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shashin | Register</title>
    <link rel="stylesheet" th:href="@{/css/sign-upPage/style.css}">
</head>
<body>
    <h1 class="logo">shashin.</h1>
    <div class="container">
        <h2>Register</h2>
        <form method="post" th:action="@{/sign-up}" th:object="${signUpForm}">
            <label>
                <span class=" input_form">Username : </span>
                <input type="text" placeholder="Enter your username" th:field="*{username}">
            </label>
            <span th:if="${#fields.hasErrors('username')}" th:errors="*{username}" class="errors">Username Error</span>

            <label>
                <span class="input_form">Email : </span>
                <input type="text" placeholder="Enter your email" th:field="*{email}">
            </label>
            <span th:if="${#fields.hasErrors('email')}" th:errors="*{email}" class="errors">Email Error</span>

            <label>
                <span class="input_form">Password : </span>
                <input type="password" placeholder="Enter your password" th:field="*{password}">
            </label>
            <span th:if="${#fields.hasErrors('password')}" th:errors="*{password}" class="errors">Password Error</span>

            <label>
                <span class="input_form">Confirm Password : </span>
                <input type="password" placeholder="Enter your password" th:field="*{confirmPassword}">
            </label>
            <span th:if="${#fields.hasErrors('confirmPassword')}" th:errors="*{confirmPassword}" class="errors">
                Confirm Password Error
            </span>

            <input type="submit" value="Register" class="submit_button">
            <div th:if="${#fields.hasGlobalErrors()}" class="errors">
                <p th:each="err : ${#fields.globalErrors()}" th:text="${err.defaultMessage}"></p>
            </div>
            <a th:href="@{/}">Back to landing page</a>
        </form>
    </div>
</body>
</html>
```

### Fungsi

- `th:object="${signUpForm}"` menghubungkan form dengan objek yang dibuat controller.
- `th:field` menghubungkan tiap input dengan properti DTO.
- `#fields.hasErrors(...)` dan `th:errors` menampilkan error untuk field tertentu.
- `#fields.globalErrors()` menampilkan error yang tidak terikat ke satu field, misalnya username/email sudah digunakan.
- Form mengirim POST ke `/sign-up`.

### Tahap alur

Pengguna mengisi username, email, password, dan konfirmasi password. Thymeleaf mengirim nilai-nilai tersebut sebagai form fields.

## Tahap 3 — DTO menampung dan memvalidasi input

**File:** `src/main/java/com/example/picturesharing/dto/RegisterRequest.java`

### Kode class saat ini

```java
package com.example.picturesharing.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// class ini merupakan DTO (Data Transfer Object) dimana tempatnya untuk menampung data yang dikirim saat register
public class RegisterRequest {
    @NotBlank(message = "Username cannot be empty")
    @Size(min = 6, message = "Username must be at least 6 characters long")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    // @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    @NotBlank(message = "Confirm Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
```

### Fungsi

- DTO adalah wadah nilai dari form, bukan tabel database.
- `@NotBlank`, `@Size`, dan `@Email` memasang aturan validasi pada field.
- Getter/setter memungkinkan Spring mengisi DTO dari form dan membaca nilainya.
- `confirmPassword` hanya digunakan untuk validasi; repository tidak menyimpannya.

### Tahap alur

Spring mengikat field POST ke objek `RegisterRequest`, lalu menjalankan validasi karena parameter controller menggunakan `@Valid`.

## Tahap 4 — Controller memeriksa hasil validasi dan konfirmasi password

**File:** `src/main/java/com/example/picturesharing/controller/UserController.java`

### Potongan kode asli

```java
@PostMapping("/sign-up")
public String signUp(@Valid @ModelAttribute("signUpForm") RegisterRequest registerRequest,
        BindingResult bindingResult, Model model) {
    if (bindingResult.hasErrors()) {
        return "sign-up";
    } else if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
        bindingResult.rejectValue("confirmPassword", "error.signUpForm", "make sure the password is match");
        return "sign-up";
    } else {
        try {
            authService.register(registerRequest);
        } catch (BadRequestException e) {
            bindingResult.reject("error.signUpForm", e.getMessage());
            return "sign-up";
        }
        return "redirect:/log-in";
    }
}
```

### Fungsi

- `@ModelAttribute("signUpForm")` memakai nama objek yang sama dengan `th:object` di template.
- `BindingResult` harus langsung mengikuti parameter DTO tervalidasi; di sini urutannya sudah benar.
- `hasErrors()` memeriksa hasil validasi anotasi di DTO.
- `rejectValue(...)` membuat error khusus untuk `confirmPassword`.
- `reject(...)` membuat global error, misalnya ketika username/email sudah terdaftar.
- Registrasi berhasil mengarahkan browser ke `/log-in`.

### Tahap alur

Jika validasi form atau konfirmasi password gagal, controller kembali ke template dan error ditampilkan. Jika lolos, controller menyerahkan pekerjaan bisnis ke `AuthService`.

## Tahap 5 — Service mengecek duplikasi, hash password, dan menyimpan akun

**File:** `src/main/java/com/example/picturesharing/service/AuthService.java`

### Kode class saat ini

```java
package com.example.picturesharing.service;

import com.example.picturesharing.dto.RegisterRequest;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();
        String rawPasword = request.getPassword();

        if (userRepository.exsistByUsername(username)) {
            throw new BadRequestException("Username has been used");
        }

        if (userRepository.exsistByEmail(email)) {
            throw new BadRequestException("email has been used");
        }

        String hashedPassword = passwordEncoder.encode(rawPasword);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);

        User savedUser = userRepository.save(user);
        userRepository.SaveAsRegularUser(savedUser.getIdUser());

        savedUser.setPasswordHash(null);
        savedUser.setRole("USER");
        return savedUser;
    }
}
```

### Fungsi

- Menghapus spasi tepi username/email dan membuat email huruf kecil.
- Menolak username atau email yang sudah terdaftar dengan `BadRequestException`.
- `passwordEncoder.encode(...)` membuat hash BCrypt sebelum penyimpanan.
- Menyimpan data utama dan peran regular user melalui repository.
- `@Transactional` menggabungkan insert user dan insert ke `pengguna` sebagai satu transaksi.
- Mengosongkan hash pada objek hasil sebelum mengembalikannya.

### Tahap alur

Service mengubah nilai form menjadi data yang siap disimpan. Password mentah tidak diberikan ke query insert; yang disimpan adalah hasil `encode`.

## Tahap 6 — Repository menjalankan query signup

**File:** `src/main/java/com/example/picturesharing/repository/UserRepository.java` dan `JdbcUserRepository.java`

### Kontrak method repository

```java
boolean exsistByEmail(String email);
boolean exsistByUsername(String username);
User save(User user);
void SaveAsRegularUser(Integer idUser);
Optional<User> findByUsername(String username);
```

### Implementasi query yang dipakai signup

```java
@Override
public boolean exsistByEmail(String email) {
    String sql = "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
    return count != null && count > 0;
}

@Override
public boolean exsistByUsername(String username) {
    String sql = "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
    return count != null && count > 0;
}

@Override
public User save(User user) {
    String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?) RETURNING id_user";
    Integer id = jdbcTemplate.queryForObject(sql, Integer.class, user.getUsername(), user.getEmail(),
            user.getPasswordHash());
    user.setIdUser(id);
    return user;
}

@Override
public void SaveAsRegularUser(Integer idUser) {
    String sql = "INSERT INTO pengguna (id_user) VALUES (?)";
    jdbcTemplate.update(sql, idUser);
}
```

### Fungsi

- Query duplikasi memeriksa username/email tanpa membedakan huruf besar-kecil.
- `save` memasukkan akun ke `users`, mengambil `id_user` yang dibuat PostgreSQL, lalu mengisi ID itu ke objek.
- `SaveAsRegularUser` memasukkan ID yang sama ke tabel `pengguna`.

### Tahap alur

Signup membuat satu baris `users` dan satu baris `pengguna` untuk ID yang sama. Constraint foreign key di database menghubungkan kedua baris itu.

## Tahap 7 — Struktur kolom database signup

**Struktur yang ditunjukkan database dan dipakai query saat ini:**

```sql
CREATE TABLE users (
    id_user INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY,
    username varchar(100) NOT NULL,
    email varchar(255) NOT NULL,
    password_hash varchar(255) NOT NULL,
    CONSTRAINT pk_user PRIMARY KEY (id_user),
    CONSTRAINT users_email_unique UNIQUE (email)
);

CREATE TABLE pengguna (
    id_user INTEGER PRIMARY KEY,
    CONSTRAINT fk_pengguna FOREIGN KEY (id_user)
        REFERENCES users(id_user) ON DELETE CASCADE
);
```

Kolom `created_at` yang tampak di DataGrip merupakan kolom tambahan di tabel yang sedang dilihat. Insert signup menyebut kolom secara eksplisit (`username`, `email`, `password_hash`), jadi kolom tambahan tidak perlu diisi apabila punya default atau mengizinkan nilai kosong.

---

# 2. Login

## Tahap 1 — Controller menampilkan halaman login

**File:** `src/main/java/com/example/picturesharing/controller/UserController.java`

### Potongan kode asli

```java
@GetMapping("/log-in")
public String logInView() {
    return "log-in";
}
```

### Fungsi

Menangani GET `/log-in` dan meminta Spring MVC merender `log-in.html`.

### Tahap alur

Browser membuka halaman form login. Controller ini hanya menampilkan halaman, bukan memeriksa kredensial.

## Tahap 2 — Form mengirim username dan password ke filter

**File:** `src/main/resources/templates/log-in.html`

### Kode template saat ini

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shasin | Login</title>
    <link rel="stylesheet" th:href="@{/css/log-inPage/style.css}">
</head>
<body>
    <h1 class="logo">shashin.</h1>
    <div class="container">
        <h2>Welcome Back!</h2>
        <form method="post" th:action="@{/login}" th:object="${logInForm}">
            <p th:if=" ${param.error}" class="errors">Please Check username or password</p>
            <label>
                <span class="form_label">Name : </span>
                <input type="text" name="username">
            </label>
            <label>
                <span class="form_label">Password : </span>
                <input type="password" name="password">
            </label>
            <input type="submit" value="Log In" class="submit_button">
            <label class="signup">
                <a th:href="@{/sign-up}">Sign Up</a>
            </label>
            <a th:href="@{/}">Back to landing page</a>
        </form>
    </div>
</body>
</html>
```

### Fungsi

- `method="post"` dan `th:action="@{/login}"` mengirim form ke URL pemrosesan Spring Security.
- `name="username"` dan `name="password"` adalah nama parameter default untuk form login.
- `param.error` digunakan untuk menampilkan pesan setelah Spring Security mengarahkan login gagal ke URL dengan parameter `error`.

### Tahap alur

Form tidak mengirim data login ke `AuthService` atau DTO `LoginRequest`; form mengirim parameter langsung ke filter Spring Security.

## Tahap 3 — Security menentukan URL, autentikasi, dan redirect

**File:** `src/main/java/com/example/picturesharing/config/SecurityConfig.java`

### Kode konfigurasi saat ini

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(
                auth -> auth
                        .requestMatchers("/", "/sign-up", "/log-in", "/css/**", "/js/**", "/admin",
                                "/images/**")
                        .permitAll()
                        .requestMatchers("/explore").hasAnyRole("ADMIN", "USER")
                        .requestMatchers("/profile").hasAnyRole("ADMIN", "USER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/log-in")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/explore", true).permitAll()
                        .failureUrl("/log-in?error")
                        .permitAll());
        return http.build();
    }
}
```

### Fungsi

- `loginPage("/log-in")` menunjuk ke halaman GET yang dirender controller.
- `loginProcessingUrl("/login")` menunjuk ke POST yang ditangani filter Spring Security.
- `DaoAuthenticationProvider` menggunakan `CustomUserDetailsService` dan `PasswordEncoder`.
- `defaultSuccessUrl` menentukan redirect setelah login sukses.
- `failureUrl` menentukan redirect setelah login gagal.
- `/explore` dan `/profile` memerlukan role `ADMIN` atau `USER`.

### Tahap alur

Filter membaca kredensial, meminta provider mengautentikasi, lalu mengarahkan browser sesuai hasil. Spring Security menyimpan konteks autentikasi untuk sesi; project tidak membuat sesi login manual di controller.

## Tahap 4 — Provider meminta data user ke `UserDetailsService`

**File:** `src/main/java/com/example/picturesharing/service/CustomUserDetailsService.java`

### Kode class saat ini

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
        return new org.springframework.security.core.userdetails.User(user.getUsername(),
                user.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
    }
}
```

### Fungsi

- Memanggil repository berdasarkan username yang dikirim form.
- Jika akun tidak ditemukan, melempar `UsernameNotFoundException`.
- Jika ditemukan, mengembalikan identitas Spring Security yang berisi username, hash password, dan authority.

### Tahap alur

Provider menerima data akun dari `UserDetailsService`. Provider kemudian membandingkan password form dengan hash yang tersimpan.

## Tahap 5 — Repository mencari user, hash, dan role

**File:** `src/main/java/com/example/picturesharing/repository/JdbcUserRepository.java`

### RowMapper dan query login saat ini

```java
private final RowMapper<User> userRowMapper = (resultSet, rowNum) -> {
    User user = new User();
    user.setIdUser(resultSet.getInt("id_user"));
    user.setUsername(resultSet.getString("username"));
    user.setEmail(resultSet.getString("email"));
    user.setPasswordHash(resultSet.getString("password_hash"));
    user.setRole(resultSet.getString("role"));
    return user;
};

@Override
public Optional<User> findByUsername(String username) {
    String sql = """
                SELECT
                    u.id_user, u.username, u.email, u.password_hash,
                    CASE
                        WHEN a.id_user IS NOT NULL THEN 'ADMIN'
                        WHEN p.id_user IS NOT NULL THEN 'USER'
                        ELSE 'UNKNOWN'
                    END AS role
                FROM users u
                LEFT JOIN admin a ON a.id_user = u.id_user
                LEFT JOIN pengguna p ON p.id_user = u.id_user
                WHERE LOWER(u.username) = LOWER(?)
            """;

    try {
        User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
        return Optional.ofNullable(user);
    } catch (EmptyResultDataAccessException exception) {
        return Optional.empty();
    }
}
```

### Fungsi

- `RowMapper` mengubah kolom hasil query menjadi objek `User`.
- Query mencari username tanpa membedakan kapitalisasi.
- Join ke tabel `admin` dan `pengguna` menentukan role melalui `CASE`.
- Query mengambil `password_hash`, bukan password asli.

### Tahap alur

PostgreSQL mengembalikan baris akun. `CustomUserDetailsService` meneruskan username, hash, dan role kepada provider.

## Tahap 6 — BCrypt memeriksa password

**File:** `src/main/java/com/example/picturesharing/config/PasswordConfig.java`

### Kode class saat ini

```java
@Configuration
public class PasswordConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

Bean `PasswordEncoder` dipasok oleh Spring ke `SecurityConfig` dan juga ke `AuthService`. Signup memanggil `encode` untuk menyimpan hash. Saat login, `DaoAuthenticationProvider` memakai encoder yang sama untuk memeriksa kecocokan password form dan hash database. Password tidak didekripsi.

## Tahap 7 — Hasil login

### Jika berhasil

1. Provider menyatakan autentikasi berhasil.
2. Spring Security menyimpan konteks pengguna untuk sesi.
3. Browser diarahkan ke `/explore`.
4. Akses `/explore` dan `/profile` diperiksa berdasarkan role `ROLE_USER` atau `ROLE_ADMIN`.

### Jika gagal

1. Spring Security menolak autentikasi.
2. Browser diarahkan ke `/log-in?error`.
3. Template login membaca parameter `error` untuk menampilkan pesan.

## DTO `LoginRequest` saat ini belum digunakan

**File:** `src/main/java/com/example/picturesharing/dto/LoginRequest.java`

```java
public class LoginRequest {
    @NotBlank(message = "Useename cannot be empty")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
```

`LoginRequest` belum digunakan karena method POST login controller dikomentari. Ini konsisten dengan pilihan memakai `formLogin` bawaan. Field form `username` dan `password` dibaca langsung oleh filter Security.

---

# 3. Hubungan model dan database

**File:** `src/main/java/com/example/picturesharing/model/User.java`

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer idUser;
    private String username;
    private String email;
    private String passwordHash;
    private String confirmPassword;
    private String role;
}
```

Pemetaan kolom penting:

| Properti Java | Kolom PostgreSQL | Digunakan pada |
|---|---|---|
| `idUser` | `id_user` | primary key dan hubungan dengan tabel `pengguna`/`admin` |
| `username` | `username` | signup dan pencarian login |
| `email` | `email` | signup dan pengecekan duplikasi |
| `passwordHash` | `password_hash` | hash BCrypt untuk autentikasi |
| `confirmPassword` | — | validasi signup saja, tidak disimpan |
| `role` | dihitung dari tabel `pengguna` atau `admin` | otorisasi Spring Security |

---

# 4. Hal yang perlu diketahui saat membaca kode saat ini

1. **Login menggunakan username**, karena form mengirim parameter `username` dan query mencari `u.username`. Email belum menjadi identifier login.
2. **`LoginRequest` belum aktif** dalam alur form login bawaan.
3. **Controller tidak membuat sesi login manual.** Filter Spring Security mengelola autentikasi dan konteks session.
4. **Template login merujuk `${logInForm}` melalui `th:object`, sedangkan `GET /log-in` belum menambahkan objek itu ke model.** Karena field login memakai `name` biasa dan bukan `th:field`, objek tersebut tidak dibutuhkan untuk login bawaan; rujukan `th:object` perlu dihapus atau objeknya perlu disediakan agar template tidak gagal dirender.
5. Kondisi pesan gagal login saat ini ditulis `th:if=" ${param.error}"` dengan spasi sebelum ekspresi. Rapikan ekspresinya agar konsisten dengan ekspresi Thymeleaf lainnya.
6. File database project berisi perintah `DROP TABLE`. Jangan menjalankan ulang skrip database pada database yang berisi data tanpa memastikan dampaknya.
7. Kompilasi Java terakhir berhasil dengan `compileJava --offline --rerun-tasks`. Itu memastikan source Java terkompilasi, bukan uji end-to-end template, koneksi database, signup, atau login.

