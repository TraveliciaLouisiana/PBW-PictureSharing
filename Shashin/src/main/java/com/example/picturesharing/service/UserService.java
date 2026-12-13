package com.example.picturesharing.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.picturesharing.exception.BadRequestException;
import com.example.picturesharing.dto.UserPageResponse;
import com.example.picturesharing.dto.UserResponse;
import com.example.picturesharing.model.User;
import com.example.picturesharing.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // method for get all users for admin page
    public UserPageResponse getUsers(String search, String role, String sortBy, String sortDirection, int page,
            int size) {
        if (page < 1) {
            throw new BadRequestException("Page must be at least 1");
        }

        if (size < 1 || size > 100) {
            throw new BadRequestException("Page size must be between 1 and 100");
        }

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "username";
        }

        if (!"ASC".equalsIgnoreCase(sortDirection) && !"DESC".equalsIgnoreCase(sortDirection)) {
            sortDirection = "ASC";
        }

        int offset = (page - 1) * size; // mengubah halaman menjadi posisi awal di db

        List<User> userList = userRepository.findAllUsers(search, role, sortBy, sortDirection, size, offset);

        List<UserResponse> responseList = new ArrayList<>();

        for (User user : userList) {
            UserResponse response = new UserResponse(
                    user.getIdUser(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole());

            int totalImages = userRepository.countPicturesUploaded(user.getIdUser());
            response.setTotalImages(totalImages);
            responseList.add(response);
        }

        long totalItems = userRepository.countUsers(search, role);

        return new UserPageResponse(responseList, page, size, totalItems);
    }

    // method for get user by id user
    public UserResponse getUserById(Integer idUser) {
        if (idUser == null || idUser <= 0) {
            throw new BadRequestException("Invalid user ID");
        }

        User user = userRepository.findById(idUser).orElseThrow(() -> new BadRequestException("User not found"));

        return new UserResponse(user.getIdUser(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public void deleteUser(Integer idUser) {
        if (idUser == null || idUser <= 0) {
            throw new BadRequestException("Invalid user ID");
        }

        userRepository.findById(idUser).orElseThrow(() -> new BadRequestException("User not found"));

        userRepository.deleteById(idUser);
    }

    // count number of users
    public long countRegularUsers() {
        return userRepository.countUsers("", "USER");
    }

    // method for update user data
    public void updateUser(Integer idUser, String username, String email) {
        String newUsername = username.trim();
        String newEmail = email.trim();

        if (newUsername.length() < 6 || newUsername.length() > 100) {
            throw new IllegalArgumentException("Username must be 6 to 100 characters.");
        }

        if (!newEmail.matches("^[a-z0-9.]{6,30}@gmail\\.com$")) {
            throw new IllegalArgumentException("Enter a valid @gmail.com address.");
        }

        boolean usernameTaken = userRepository.findByUsername(newUsername).isPresent()
                && !userRepository.findByUsername(newUsername).get().getIdUser().equals(idUser);
        if (usernameTaken) {
            throw new IllegalArgumentException("Username is already in use");
        }

        boolean emailTaken = userRepository.findByEmail(newEmail).isPresent()
                && !userRepository.findByEmail(newEmail).get().getIdUser().equals(idUser);
        if (emailTaken) {
            throw new IllegalArgumentException("Email is already in use");
        }

        if (userRepository.updateUser(idUser, newUsername, newEmail) == 0) {
            throw new IllegalArgumentException("User not found.");
        }
    }
}
