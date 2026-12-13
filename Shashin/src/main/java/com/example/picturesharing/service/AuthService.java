package com.example.picturesharing.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.picturesharing.dto.RegisterRequest;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.CollectionRepository;
import com.example.picturesharing.repository.UserRepository;

@Service
// class ini berfungsi sebagai logika register dan login
public class AuthService {
    private final CollectionRepository collectionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // initialization for user repository, bean password encoder, and collection
    // repository
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
            CollectionRepository collectionRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.collectionRepository = collectionRepository;
    }

    // register method
    @Transactional // memastikan proses penyimpanan akun dan role menjadi satu transaksi
    public User register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();
        String rawPasword = request.getPassword();

        if (userRepository.exsistByUsername(username)) {
            throw new BadRequestException("Username has been used.");
        }

        if (userRepository.exsistByEmail(email)) {
            throw new BadRequestException("Email has already been used.");
        }

        String hashedPassword = passwordEncoder.encode(rawPasword);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);

        User savedUser = userRepository.save(user); // menyimpan akun ke tabel users dan mengambil id

        userRepository.SaveAsRegularUser(savedUser.getIdUser()); // memasukkan id yang sama ke tabel pengguna agar role
        collectionRepository.createSavedPhotoCollection(savedUser.getIdUser()); // otomatis user
        savedUser.setPasswordHash(null);
        savedUser.setRole("USER");

        return savedUser;
    }
}
