package com.example.service.service.impl;

import com.example.service.dto.request.UpdatePasswordRequestDto;
import com.example.service.dto.request.UserCreatRequestDto;
import com.example.service.dto.response.SongResponseDto;
import com.example.service.dto.response.UserCreatResponseDto;
import com.example.service.dto.response.UserProfileResponseDto;
import com.example.service.dto.response.UserResponseDto;
import com.example.service.entity.User;
import com.example.service.repository.UserRepository;
import com.example.service.service.EmailService;
import com.example.service.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService  emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserCreatResponseDto createUser(UserCreatRequestDto req) {

//        find exits user
        Optional<User> existingUser = userRepository.findByEmail(req.getEmail());

        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already exists");
        }

//        creat user
        User UserCreat = new User();
        UserCreat.setEmail(req.getEmail());
        UserCreat.setPassword(passwordEncoder.encode(req.getPassword()));
        UserCreat.setUsername(req.getUsername());
        UserCreat.setProvider("local");

        userRepository.save(UserCreat);

//        send mail wellcome
        emailService.sendWelcomeEmail(
                UserCreat.getEmail(),
                UserCreat.getUsername()
        );
//        connection DB

//        return response
        UserCreatResponseDto userRes = new UserCreatResponseDto();
        userRes.setEmail(UserCreat.getEmail());
        userRes.setUsername(UserCreat.getUsername());
        return userRes;
    }

    @Override
    @Transactional
    public UserResponseDto updateUsername(String newUsername) {

        // Check authentication
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized login first");
        }

        // Lấy UUID từ JWT
        String uuid = authentication.getName();

        // Tìm user theo UUID
        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate username
        if (newUsername == null || newUsername.trim().length() < 3) {
            throw new RuntimeException("Username invalid");
        }

        newUsername = newUsername.trim();

        // Update
        user.setUsername(newUsername);
        userRepository.save(user);

        return new UserResponseDto(
                user.getUuid(),
                user.getUsername(),
                user.getEmail()
        );
    }

    @Override
    @Transactional
    public void updatePassword(UpdatePasswordRequestDto request) {

        // Check authentication
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized login first");
        }

        // Lấy UUID từ JWT
        String uuid = authentication.getName();

        // Tìm user theo UUID
        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword())) {

            throw new RuntimeException("Incorrect old password");
        }

        // Validate mật khẩu mới
        if (request.getNewPassword() == null
                || request.getNewPassword().trim().length() < 6) {

            throw new RuntimeException(
                    "New password must be at least 6 characters long"
            );
        }

        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new RuntimeException(
                    "New password cannot be the same as old password"
            );
        }

        // Encode password mới
        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        // Cập nhật thời gian sửa đổi
        user.setUpdatedAt(LocalDateTime.now());

        // Save DB
        userRepository.save(user);
    }

    @Override
    public UserProfileResponseDto getProfile() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new RuntimeException("Unauthorized login first");
        }

        // UUID lấy từ JWT
        String uuid = authentication.getName();

        User user = userRepository.findByUuid(
                        UUID.fromString(uuid))
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<SongResponseDto> songs =
                user.getSongs()
                        .stream()
                        .map(SongResponseDto::new)
                        .toList();

        return new UserProfileResponseDto(
                user.getUuid(),
                user.getUsername(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getFollowersCount(),
                user.getFollowingCount(),
                user.getStatus(),
                user.getDescription(),
                songs
        );
    }
}
