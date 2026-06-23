package com.re.ex.controller;

import com.re.ex.dto.AuthResponse;
import com.re.ex.dto.LoginRequest;
import com.re.ex.dto.MessageResponse;
import com.re.ex.dto.RefreshRequest;
import com.re.ex.entity.Student;
import com.re.ex.entity.StudentToken;
import com.re.ex.repository.StudentRepository;
import com.re.ex.repository.StudentTokenRepository;
import com.re.ex.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elearning/auth")
@RequiredArgsConstructor
public class ELearningAuthController {

    private final AuthenticationManager authenticationManager;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid email or password"));
        }

        Student student = studentRepository.findByEmail(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.isActive()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Student account is inactive"));
        }

        String accessToken = jwtService.generateAccessToken(student);
        String refreshToken = jwtService.generateRefreshToken(student);

        saveToken(student, refreshToken);

        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        String email;
        try {
            email = jwtService.extractUsername(refreshToken);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid or expired refresh token signature"));
        }

        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid refresh token claims"));
        }

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        StudentToken tokenInDb = studentTokenRepository.findByTokenString(refreshToken)
                .orElse(null);

        if (tokenInDb == null || tokenInDb.isRevoked() || tokenInDb.isExpired()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Refresh token is invalid, expired, or revoked"));
        }

        if (!jwtService.isTokenValid(refreshToken, student.getEmail())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Refresh token is expired"));
        }

        String newAccessToken = jwtService.generateAccessToken(student);

        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            Student student = studentRepository.findByEmail(email)
                    .orElse(null);
            if (student != null) {
                List<StudentToken> activeTokens = studentTokenRepository.findAllActiveTokensByStudent(student.getId());

                // Bắt buộc sử dụng Java Stream API cho tất cả các thao tác biến đổi dữ liệu, collection
                List<StudentToken> updatedTokens = activeTokens.stream()
                        .map(t -> {
                            t.setRevoked(true);
                            t.setExpired(true);
                            return t;
                        })
                        .toList();

                studentTokenRepository.saveAll(updatedTokens);
            }
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    private void saveToken(Student student, String refreshToken) {
        StudentToken token = StudentToken.builder()
                .student(student)
                .tokenString(refreshToken)
                .revoked(false)
                .expired(false)
                .build();
        studentTokenRepository.save(token);
    }
}
