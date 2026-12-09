package com.example.picturesharing.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.picturesharing.model.Picture;

//class untuk akses tabel gamabr di postgree, pake jdbc template buat query sama simpen metadata gamabrnya
@Repository
public class PictureRepository {
    private final JdbcTemplate jdbcTemplate;

    public PictureRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    //return id gambar setiap kali save
    public Integer savePicture(int userId, String title, String description, String imageUrl, long fileSize){
        String sql = """
            INSERT INTO 
                gambar (id_pengguna, judul, deskripsi, image_url, file_size)
            VALUES
                (?, ?, ?, ? , ?)
            RETURNING
                id_gambar
        """;

        //
        return jdbcTemplate.queryForObject(sql, Integer.class, userId, title, description, imageUrl, fileSize);
    }

    public List<Picture> findAllPictures() {
        String sql = """
                SELECT id_gambar, judul, deskripsi, image_url
                FROM gambar
                ORDER BY uploaded_at DESC, id_gambar DESC
                """;

        return jdbcTemplate.query(sql, (resultSet, rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(resultSet.getInt("id_gambar"));
            picture.setJudul(resultSet.getString("judul"));
            picture.setDeskripsi(resultSet.getString("deskripsi"));
            picture.setImageUrl(resultSet.getString("image_url"));
            return picture;
        });
    }
}
