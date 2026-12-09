package com.example.picturesharing.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TagMappingRepository {
    private final JdbcTemplate jdbcTemplate;

    public TagMappingRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    //repo menyimpan relasi tag dan gambar dalam 1 pasangan tabel "tag_mapping"
    public int saveMapping(Integer idGambar, Integer idTag){
        String sql = """
            INSERT INTO 
                tag_mapping (id_gambar, id_tag)
            VALUES
                (?,?)
        """;
        return jdbcTemplate.update(sql, idGambar, idTag);
    }
}
