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

    public List<Tag> findAll() {
        String sql = """
             SELECT 
                t.id_tag, t.nama_tag, COUNT(tm.id_gambar) AS image_count
            FROM 
                tag t
            LEFT JOIN 
                tag_mapping tm ON tm.id_tag = t.id_tag
            GROUP BY 
                t.id_tag, t.nama_tag
            ORDER BY t.nama_tag
                """;
        return jdbcTemplate.query(sql, this::mapRow);// dari tiap SQL panggil; maprow untuk ubah jadi Object tag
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
        return tag;
    }

    public int countAllTags(){
        String sql = "SELECT COUNT(*) FROM tag";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}
