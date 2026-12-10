package com.example.picturesharing.repository;

import com.example.picturesharing.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    boolean exsistByEmail(String email); // memeriksa apakah email sudah digunakan

    boolean exsistByUsername(String username); // memeriksa apakah email sudah digunakan

    User save(User user); // menyimpan akun baru dan mengembalikan akun yang sudah memiliki ID

    void SaveAsRegularUser(Integer idUser); // menambahkan ID akun ke tabel pengguna

    Optional<User> findByEmail(String email); // mencari akun berdasarkan email

    Optional<User> findByUsername(String username); // mencari akun berdasarkan username

    Optional<User> findById(Integer idUser); // mencari akun berdasarkan ID

    List<User> findAllUsers(String search, String role, String sortBy, String sortDirection, int limit, int offset); // mengambil
                                                                                                                     // user
                                                                                                                     // dengan
                                                                                                                     // filter,
                                                                                                                     // sorting,
                                                                                                                     // dan
                                                                                                                     // paginasi

    long countUsers(String search, String role); // menghitung jumlah user berdasarkan filter

    void deleteById(Integer idUser); // menghapus akun berdasarkan ID
    
    int countPicturesUploaded(Integer idUser);

    int updateUser(Integer idUser, String username, String email);
}
