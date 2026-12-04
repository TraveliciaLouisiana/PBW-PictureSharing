package com.example.picturesharing.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

//class untuk akses tabel gamabr di postgree, pake jdbc template buat query sama simpen metadata gamabrnya
@Repository
public class PictureRepository {
    private final JdbcTemplate jdbcTemplate;

    public PictureRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int savePicture(int userId, String description, String imageUrl, long fileSize) {
        //query
        String sql = """
                INSERT INTO gambar
                    (id_pengguna, deskripsi, image_url, file_size)
                VALUES
                    (?,?,?,?)
                """;

        return jdbcTemplate.update(sql, userId, description, imageUrl, fileSize);
    }
}
