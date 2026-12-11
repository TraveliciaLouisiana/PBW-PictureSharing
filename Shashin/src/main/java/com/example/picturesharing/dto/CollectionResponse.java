package com.example.picturesharing.dto;

public class CollectionResponse {
    private int id_list;
    private int id_pengguna;
    private String nama_list;
    private String deskripsi_list;
    private String created_at;
    private long photo_count;

    public int getId_list() {
        return id_list;
    }

    public void setId_list(int id_list) {
        this.id_list = id_list;
    }

    public int getId_pengguna() {
        return id_pengguna;
    }

    public void setId_pengguna(int id_pengguna) {
        this.id_pengguna = id_pengguna;
    }

    public String getNama_list() {
        return nama_list;
    }

    public void setNama_list(String nama_list) {
        this.nama_list = nama_list;
    }

    public String getDeskripsi_list() {
        return deskripsi_list;
    }

    public void setDeskripsi_list(String deskripsi_list) {
        this.deskripsi_list = deskripsi_list;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public long getPhoto_count() {
        return photo_count;
    }

    public void setPhoto_count(long photo_count) {
        this.photo_count = photo_count;
    }

}
