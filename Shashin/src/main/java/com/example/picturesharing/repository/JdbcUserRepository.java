package com.example.picturesharing.repository;

import com.example.picturesharing.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // mengubah satu baris hasil query menjadi objek user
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
    public boolean exsistByEmail(String email) { // memeriksa apakah email sudah terdaftar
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
    public User save(User user) { // mentimpan akun baru ke tabel users
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?) RETURNING id_user";
        Integer id = jdbcTemplate.queryForObject(sql, Integer.class, user.getUsername(), user.getEmail(),
                user.getPasswordHash());
        user.setIdUser(id);
        return user;
    }

    @Override
    public void SaveAsRegularUser(Integer idUser) { // menambahkan akun ke tabel pengguna
        String sql = "INSERT INTO pengguna (id_user) VALUES (?)";
        jdbcTemplate.update(sql, idUser);
    }

    @Override
    public Optional<User> findByEmail(String email) { // mencari akun berdasarkan email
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
                    WHERE LOWER(u.email) = LOWER(?)
                """; // query untuk mengambil akun sekaligus menentukan role

        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, email); // menjalankan query
            return Optional.ofNullable(user); // mengambil akun jika ditemukan
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findByUsername(String username) { // mencari akun berdasarkan email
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
                """; // query untuk mengambil akun sekaligus menentukan role

        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, username); // menjalankan query
            return Optional.ofNullable(user); // mengambil akun jika ditemukan
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findById(Integer idUser) { // mencari akun berdasarkan id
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
                    WHERE u.id_user = ?
                """; // query untuk mengambil akun sekaligus menentukan role

        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, idUser); // menjalankan query
            return Optional.ofNullable(user); // mengambil akun jika ditemukan
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAllUsers(String search, String role, String sortBy, String sortDirection, int limit,
            int offset) { // mengambil daftar user dengan filter, sorting, dan pagination
        StringBuilder sql = new StringBuilder("""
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
                WHERE 1 = 1
                """);

        if (search != null && !search.isBlank()) {
            // menambahkan filter username atau email
            sql.append(" AND (Lower(u.username) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?))");
        }

        // memeriksa apakah filter role digunakan
        if (role != null && !role.isBlank()) {
            // menambahkan filter role
            sql.append(
                    " AND (CASE WHEN a.id_user IS NOT NULL THEN 'ADMIN' WHEN p.id_user IS NOT NULL THEN 'USER' ELSE 'UNKNOWN' END) = ?");
        }

        String newSortBy;
        if ("email".equalsIgnoreCase(sortBy)) { // sorting berdasarkan email
            newSortBy = "u.email";
        } else if ("id_user".equalsIgnoreCase(sortBy)) { // sorting berdasarkan id
            newSortBy = "u.id_user";
        } else { // sorting berdasarkan username
            newSortBy = "u.username";
        }

        String direction = "DESC".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(newSortBy).append(" ").append(direction); // menambah sorting
        sql.append(" LIMIT ? OFFSET ?"); // menambahkan paginasi pada query sql

        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            String keyword = "%" + search.trim() + "%"; // membuat kata kunci pencarian
            parameters.add(keyword); // menambahkan parameter username
            parameters.add(keyword); // menambahkan parameter email
        }

        if (role != null && !role.isBlank()) {
            parameters.add(role.toUpperCase());
        }

        parameters.add(limit); // menambahkan jumlah data yang akan diambil;
        parameters.add(offset); // menambahkan posisi awal data

        return jdbcTemplate.query(sql.toString(), userRowMapper, parameters.toArray());
    }

    @Override
    public long countUsers(String search, String role) {
        StringBuilder sql = new StringBuilder("""
                   SELECT COUNT(*)
                   FROM users u
                   LEFT JOIN admin a ON a.id_user = u.id_user
                   LEFT JOIN pengguna p ON p.id_user = u.id_user
                   WHERE 1 = 1
                """);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(u.username) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?))"); // menambahkan kondisi
                                                                                                  // pencarian
        }

        if (role != null && !role.isBlank()) {
            sql.append(
                    " AND (CASE WHEN a.id_user IS NOT NULL THEN 'ADMIN' WHEN p.id_user IS NOT NULL THEN 'USER' ELSE 'UNKNOWN' END) = ?"); // menambahkan
                                                                                                                                          // kondisi
                                                                                                                                          // role
        }

        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            String keyword = "%" + search.trim() + "%";
            parameters.add(keyword); // menambah parameter username
            parameters.add(keyword); // menambah parameter email
        }

        if (role != null && !role.isBlank()) {
            parameters.add(role.toUpperCase()); // menambah parameter role
        }

        Long total = jdbcTemplate.queryForObject(sql.toString(), Long.class, parameters.toArray()); // query untuk
                                                                                                    // mendapatkan
                                                                                                    // jumlah data
        return total == null ? 0 : total;
    }

    @Override
    public void deleteById(Integer idUser) { // menghapus akun berdasarkan id
        String sql = """
                    DELETE FROM users 
                    WHERE id_user = ?
                    """;
        jdbcTemplate.update(sql, idUser);
    }

    @Override
    public int countPicturesUploaded(Integer idUser){
        String sql = "SELECT COUNT(id_gambar) from gambar WHERE id_pengguna = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, idUser);
    }

    @Override
    public int updateUser(Integer idUser, String username, String email){
        String sql = """
        UPDATE users
        SET username = ?, email = ?
        WHERE id_user = ?
            AND id_user IN (SELECT id_user FROM pengguna)
            AND id_user NOT IN (SELECT id_user FROM admin)
        """;

        return jdbcTemplate.update(sql, username, email, idUser);
    }
}
