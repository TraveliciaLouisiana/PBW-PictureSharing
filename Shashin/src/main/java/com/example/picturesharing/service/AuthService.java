package com.example.picturesharing.service;

import com.example.picturesharing.dto.RegisterRequest;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
// class ini berfungsi sebagai logika register dan login
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional // memastikan proses penyimpanan akun dan role menjadi satu transaksi
    public User register(RegisterRequest request) {
        String username = request.getUsername().trim(); // menghapus spasi diawal dan di akhir username
        String email = request.getEmail().trim().toLowerCase();
        String rawPasword = request.getPassword();

        if (userRepository.exsistByUsername(username)) {
            throw new BadRequestException("Username has been used");
        }

        if (userRepository.exsistByEmail(email)) {
            throw new BadRequestException("email has been used");
        }

        String hashedPassword = passwordEncoder.encode(rawPasword);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);

        User savedUser = userRepository.save(user); // menyimpan akun ke tabel users dan mengambil id

        userRepository.SaveAsRegularUser(savedUser.getIdUser()); // memasukkan id yang sama ke tabel pengguna agar role
                                                                 // otomatis user
        savedUser.setPasswordHash(null);
        savedUser.setRole("USER");

        return savedUser;
    }
}
