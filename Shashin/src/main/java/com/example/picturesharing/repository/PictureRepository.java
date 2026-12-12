package com.example.picturesharing.repository;

import java.sql.ResultSet;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.picturesharing.model.Picture;

//class untuk akses tabel gamabr di postgree, pake jdbc template buat query sama simpen metadata gamabrnya
@Repository
public class PictureRepository {
    private final JdbcTemplate jdbcTemplate;

    public PictureRepository(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // return id gambar setiap kali save
    public Integer savePicture(int userId, String title, String description, String imageUrl, long fileSize) {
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

    public List<Picture> getAllPicture() {
        String sql = """
                    SELECT id_gambar, judul, deskripsi, image_url, uploaded_at
                    FROM gambar
                    ORDER BY uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            picture.setUrl(rs.getString("image_url"));
            return picture;
        });
    }

    public Picture getDetailPictureByIdgambar(int idGambar) {
        String sql = """
                    SELECT
                        g.id_gambar,
                        g.judul,
                        g.deskripsi,
                        g.image_url,
                        g.uploaded_at,
                        u.username,
                        COALESCE(
                            array_agg(t.nama_tag) FILTER (WHERE t.id_tag IS NOT NULL),
                            ARRAY[]::varchar[]
                        ) AS tags
                    FROM gambar g
                    JOIN users u ON u.id_user = g.id_pengguna
                    LEFT JOIN tag_mapping tm ON tm.id_gambar = g.id_gambar
                    LEFT JOIN tag t ON t.id_tag = tm.id_tag
                    WHERE g.id_gambar = ?
                    GROUP BY
                        g.id_gambar, g.judul, g.deskripsi,
                        g.image_url, g.uploaded_at, u.username
                """;
        return jdbcTemplate.queryForObject(sql, (ResultSet rs, int rowNum) -> {
            Picture result = new Picture();
            result.setIdGambar(rs.getInt("id_gambar"));
            result.setPengguna(rs.getString("username"));
            result.setTitle(rs.getString("judul"));
            result.setDescription(rs.getString("deskripsi"));
            result.setUrl(rs.getString("image_url"));
            result.setUploadedAt(rs.getString("uploaded_at"));
            java.sql.Array sqlTags = rs.getArray("tags");
            result.setTags((String[]) sqlTags.getArray());
            return result;
        }, idGambar);
    }

    // Tetap dipakai oleh alur lama yang mengambil semua foto user.
    public List<Picture> getAllPictureByUserId(int idUser) {
        String sql = """
                    SELECT
                        g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at,
                        COALESCE(
                            array_agg(t.nama_tag) FILTER (WHERE t.id_tag IS NOT NULL),
                            ARRAY[]::varchar[]
                        ) AS tags
                    FROM gambar g
                    LEFT JOIN tag_mapping tm ON tm.id_gambar = g.id_gambar
                    LEFT JOIN tag t ON t.id_tag = tm.id_tag
                    WHERE g.id_pengguna = ?
                    GROUP BY g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at
                    ORDER BY g.uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            picture.setUrl(rs.getString("image_url"));
            java.sql.Array sqlTags = rs.getArray("tags");
            picture.setTags((String[]) sqlTags.getArray());
            return picture;
        }, idUser);
    }

    public List<Picture> getAllPictureByUserId(int idUser, int limit, int offset) {
        String sql = """
                    SELECT
                        g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at,
                        COALESCE(
                            array_agg(t.nama_tag) FILTER (WHERE t.id_tag IS NOT NULL),
                            ARRAY[]::varchar[]
                        ) AS tags
                    FROM 
                        gambar g
                    LEFT JOIN 
                        tag_mapping tm ON tm.id_gambar = g.id_gambar
                    LEFT JOIN 
                        tag t ON t.id_tag = tm.id_tag
                    WHERE 
                        g.id_pengguna = ?
                    GROUP BY 
                        g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at
                    ORDER BY 
                        g.uploaded_at DESC
                    LIMIT ? OFFSET ?
                """;
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            picture.setUrl(rs.getString("image_url"));
            java.sql.Array sqlTags = rs.getArray("tags");
            picture.setTags((String[]) sqlTags.getArray());
            return picture;
        }, idUser, limit, offset);
    }

    public Picture getPictureDetailByUserId(int idUser, int idGambar) {
        String sql = """
                    SELECT
                        g.id_gambar,
                        g.judul,
                        g.deskripsi,
                        g.image_url,
                        g.uploaded_at,
                        u.username,
                        COALESCE(
                            array_agg(t.nama_tag) FILTER (WHERE t.id_tag IS NOT NULL),
                            ARRAY[]::varchar[]
                        ) AS tags
                    FROM gambar g
                    JOIN users u ON u.id_user = g.id_pengguna
                    LEFT JOIN tag_mapping tm ON tm.id_gambar = g.id_gambar
                    LEFT JOIN tag t ON t.id_tag = tm.id_tag
                    WHERE g.id_gambar = ? AND u.id_user=?
                    GROUP BY
                        g.id_gambar, g.judul, g.deskripsi,
                        g.image_url, g.uploaded_at, u.username
                """;
        return jdbcTemplate.queryForObject(sql, (ResultSet rs, int rowNum) -> {
            Picture result = new Picture();
            result.setIdGambar(rs.getInt("id_gambar"));
            result.setPengguna(rs.getString("username"));
            result.setTitle(rs.getString("judul"));
            result.setDescription(rs.getString("deskripsi"));
            result.setUrl(rs.getString("image_url"));
            result.setUploadedAt(rs.getString("uploaded_at"));
            java.sql.Array sqlTags = rs.getArray("tags");
            result.setTags((String[]) sqlTags.getArray());
            return result;
        }, idGambar, idUser);
    }

    public List<Picture> getAllPictureByTag(int idTag) {
        String sql = """
                    SELECT DISTINCT
                        g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at
                    FROM gambar g
                    JOIN tag_mapping tm ON tm.id_gambar = g.id_gambar
                    WHERE tm.id_tag = ?
                    ORDER BY g.uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUrl(rs.getString("image_url"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            return picture;
        }, idTag);
    }

    public List<Picture> getAllPictureBySearch(String query, Integer idTag) {
        String keyword = query == null ? "" : query.trim();
        String sql = """
                    SELECT
                        g.id_gambar, g.judul, g.deskripsi, g.image_url, g.uploaded_at
                    FROM gambar g
                    WHERE g.deskripsi ILIKE ?
                      AND (COALESCE(?, 0) = 0 OR EXISTS (
                          SELECT 1
                          FROM tag_mapping tm
                          WHERE tm.id_gambar = g.id_gambar
                            AND tm.id_tag = ?
                      ))
                    ORDER BY g.uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, (ResultSet rs, int rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUrl(rs.getString("image_url"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            return picture;
        }, "%" + keyword + "%", idTag, idTag);
    }

    public int countAllPicture() {
        String sql = "SELECT COUNT(*) FROM gambar";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public long countPicturesByUserId(int idUser) {
        String sql = """
        SELECT COUNT(*)
        FROM
            gambar
        WHERE
            id_pengguna = ?
        """;
        Long count = jdbcTemplate.queryForObject(sql, Long.class, idUser);
        return count == null ? 0 : count;
    }

    public String deletePictureByUserId(Integer idGambar, Integer idUser) {
        String sql = "DELETE FROM gambar WHERE id_gambar = ? AND id_pengguna = ? RETURNING image_url";
        List<String> deletedFiles = jdbcTemplate.query(sql,
                (rs, rowNum) -> rs.getString("image_url"), idGambar, idUser);
        return deletedFiles.stream().findFirst().orElse(null);
    }
}
