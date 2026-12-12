package com.example.picturesharing.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.picturesharing.model.Picture;
import com.example.picturesharing.model.PhotoCollection;

@Repository
public class CollectionRepository {
    private final JdbcTemplate jdbcTemplate;

    public CollectionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createSavedPhotoCollection(Integer userId) {
        String sql = """
                INSERT INTO collection (id_pengguna, nama_list, deskripsi_list)
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(sql, userId, "Saved Photos", "Saved photos");
    }

    public Integer createCollection(Integer userId, String namaList) {
        String sql = """
                INSERT INTO collection (id_pengguna, nama_list, deskripsi_list)
                VALUES (?, ?, ?)
                RETURNING id_list
                """;

        return jdbcTemplate.queryForObject(
                sql, Integer.class, userId, namaList, "");
    }

    public boolean saveToCollectionPhotos(Integer userId, Integer pictureId, Integer idList) {
        String sql = """
                INSERT INTO collection_gambar (id_collection, id_gambar)
                SELECT c.id_list, ?
                FROM collection c
                WHERE c.id_list = ?
                  AND c.id_pengguna = ?
                ON CONFLICT (id_collection, id_gambar) DO NOTHING
                """;

        return jdbcTemplate.update(sql, pictureId, idList, userId) > 0;
    }

    public boolean removePhotoFromCollection(Integer userId, Integer idList, Integer pictureId) {
        String sql = """
                DELETE FROM collection_gambar cg
                USING collection c
                WHERE cg.id_collection = c.id_list
                  AND c.id_pengguna = ?
                  AND c.id_list = ?
                  AND cg.id_gambar = ?
                """;
        return jdbcTemplate.update(sql, userId, idList, pictureId) > 0;
    }

    public boolean isPictureSavedByUser(Integer userId, Integer pictureId) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM collection_gambar cg
                    JOIN collection c ON c.id_list = cg.id_collection
                    WHERE c.id_pengguna = ?
                      AND cg.id_gambar = ?
                )
                """;

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, userId, pictureId));
    }

    public List<Picture> getCollectionPhotosByUserId(Integer userId, Integer idList) {
        String sql = """
                    SELECT
                        g.id_gambar,
                        g.judul,
                        g.deskripsi,
                        g.image_url,
                        g.uploaded_at
                    FROM
                        collection c
                    JOIN
                        collection_gambar cg ON cg.id_collection = c.id_list
                    JOIN
                        gambar g ON g.id_gambar = cg.id_gambar
                    WHERE
                        c.id_pengguna = ?  AND c.id_list = ?
                    ORDER BY
                        cg.saved_at DESC;
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Picture picture = new Picture();
            picture.setIdGambar(rs.getInt("id_gambar"));
            picture.setTitle(rs.getString("judul"));
            picture.setDescription(rs.getString("deskripsi"));
            picture.setUrl(rs.getString("image_url"));
            picture.setUploadedAt(rs.getString("uploaded_at"));
            return picture;
        }, userId, idList);
    }

    public List<PhotoCollection> getCollectionsByUserId(Integer userId) {
        String sql = """
                    SELECT c.id_list, c.id_pengguna, c.nama_list, c.deskripsi_list, c.created_at,
                           COUNT(cg.id_gambar) AS photo_count
                    FROM collection c
                    LEFT JOIN collection_gambar cg ON cg.id_collection = c.id_list
                    WHERE c.id_pengguna = ?
                    GROUP BY c.id_list, c.id_pengguna, c.nama_list, c.deskripsi_list, c.created_at
                    ORDER BY c.created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            PhotoCollection collection = new PhotoCollection();
            collection.setIdList(rs.getInt("id_list"));
            collection.setIdPengguna(rs.getInt("id_pengguna"));
            collection.setNamaList(rs.getString("nama_list"));
            collection.setDeskripsiList(rs.getString("deskripsi_list"));
            collection.setCreatedAt(rs.getString("created_at"));
            collection.setPhotoCount(rs.getLong("photo_count"));
            return collection;
        }, userId);
    }

    public Optional<PhotoCollection> getCollectionByIdAndUserId(Integer userId, Integer idList) {
        String sql = """
                    SELECT c.id_list, c.id_pengguna, c.nama_list, c.deskripsi_list, c.created_at,
                           COUNT(cg.id_gambar) AS photo_count
                    FROM collection c
                    LEFT JOIN collection_gambar cg ON cg.id_collection = c.id_list
                    WHERE c.id_pengguna = ? AND c.id_list = ?
                    GROUP BY c.id_list, c.id_pengguna, c.nama_list, c.deskripsi_list, c.created_at
                """;

        List<PhotoCollection> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            PhotoCollection collection = new PhotoCollection();
            collection.setIdList(rs.getInt("id_list"));
            collection.setIdPengguna(rs.getInt("id_pengguna"));
            collection.setNamaList(rs.getString("nama_list"));
            collection.setDeskripsiList(rs.getString("deskripsi_list"));
            collection.setCreatedAt(rs.getString("created_at"));
            collection.setPhotoCount(rs.getLong("photo_count"));
            return collection;
        }, userId, idList);

        return results.stream().findFirst();
    }
}
