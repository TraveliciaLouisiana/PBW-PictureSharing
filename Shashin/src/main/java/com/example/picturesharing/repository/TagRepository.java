package com.example.picturesharing.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.picturesharing.model.Tag;

//kelola akses db data tag 
@Repository
public class TagRepository {
    private final JdbcTemplate jdbcTemplate;

    public TagRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int save(String namaTag) {
        String sql = """
                    INSERT INTO
                        tag (nama_tag)
                    VALUES
                        (?)
                """;
        return jdbcTemplate.update(sql, namaTag);
    }

    public int deleteById(Integer idTag) {
        String sql = """
                    DELETE FROM
                        tag
                    WHERE
                        id_tag = ?
                """;
        return jdbcTemplate.update(sql, idTag);
    }

    public List<Tag> findAllTags(String search, String sortDirection){
        String direction = "DESC".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";

        String sql = 
        """
            SELECT 
                t.id_tag, t.nama_tag, COUNT(tm.id_gambar) AS image_count
            FROM 
                tag t
            LEFT JOIN 
                tag_mapping tm ON tm.id_tag = t.id_tag
            WHERE 
                t.nama_tag ILIKE ?
            GROUP BY 
                t.id_tag, t.nama_tag
            ORDER BY t.nama_tag 
        """ + direction;

        return jdbcTemplate.query(sql, this::mapRow, "%" + search + "%");
    }
    public List<Tag> findAllTags(String search, String sortDirection, int limit, int offset) {
        String direction = "DESC".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        String sql = """
             SELECT 
                t.id_tag, t.nama_tag, COUNT(tm.id_gambar) AS image_count
            FROM 
                tag t
            LEFT JOIN 
                tag_mapping tm ON tm.id_tag = t.id_tag
            WHERE 
                t.nama_tag ILIKE ?
            GROUP BY 
                t.id_tag, t.nama_tag
            ORDER BY t.nama_tag """ + " " + direction + " LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, this::mapRow, "%" + search + "%", limit, offset);// dari tiap SQL panggil; maprow untuk ubah jadi Object tag
    }

    // setting tag baru dari id kalau ada peruabhan nama tag
    public int updateTag(Integer idTag, String namaTag) {
        String sql = """
                    UPDATE
                        tag
                    SET
                        nama_tag = ?
                    WHERE
                        id_tag = ?
                """;
        return jdbcTemplate.update(sql, namaTag, idTag);
    }

    private Tag mapRow(ResultSet rs, int rowNum) throws SQLException {
        Tag tag = new Tag();
        tag.setIdTag(rs.getInt("id_tag"));
        tag.setNamaTag(rs.getString("nama_tag"));
        tag.setCount(rs.getLong("image_count"));
        return tag;
    }

    public int countAllTags(){
        String sql = "SELECT COUNT(*) FROM tag";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public long countTags(String search){
        String sql = """
            SELECT COUNT(*)
            FROM
                tag
            WHERE
                nama_tag ILIKE ?
        """;

        return jdbcTemplate.queryForObject(sql, Long.class, "%" + search + "%");
    }
}
