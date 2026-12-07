package com.qust.minsu;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/register")
    public UserResponse register(@RequestBody AuthRequest request, HttpSession session) {
        String account = request.account() == null ? "" : request.account().trim();
        String password = request.password() == null ? "" : request.password();

        if (account.isEmpty() || password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "账号不能为空，密码至少需要 6 位");
        }

        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM user_account WHERE account = ?", Integer.class, account);
        if (count != null && count > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "这个账号已经注册过了");
        }

        String nickname = request.nickname() == null || request.nickname().isBlank()
                ? account : request.nickname().trim();
        jdbc.update(
                "INSERT INTO user_account(account, password_hash, nickname, role) VALUES (?, ?, ?, 'USER')",
                account, passwordEncoder.encode(password), nickname);

        UserRow user = findByAccount(account);
        session.setAttribute("userId", user.id());
        return response(user);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody AuthRequest request, HttpSession session) {
        String account = request.account() == null ? "" : request.account().trim();
        String password = request.password() == null ? "" : request.password();
        UserRow user = findByAccount(account);

        if (user == null || !passwordEncoder.matches(password, user.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码不正确");
        }

        session.setAttribute("userId", user.id());
        return response(user);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> currentUser(HttpSession session) {
        Object value = session.getAttribute("userId");
        if (value == null) {
            return ResponseEntity.noContent().build();
        }

        UserRow user = findById(((Number) value).longValue());
        return user == null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(response(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    private UserRow findByAccount(String account) {
        List<UserRow> users = jdbc.query(
                "SELECT id, account, password_hash, nickname, role FROM user_account WHERE account = ?",
                (rs, row) -> new UserRow(
                        rs.getLong("id"),
                        rs.getString("account"),
                        rs.getString("password_hash"),
                        rs.getString("nickname"),
                        rs.getString("role")),
                account);
        return users.isEmpty() ? null : users.get(0);
    }

    private UserRow findById(long id) {
        List<UserRow> users = jdbc.query(
                "SELECT id, account, password_hash, nickname, role FROM user_account WHERE id = ?",
                (rs, row) -> new UserRow(
                        rs.getLong("id"),
                        rs.getString("account"),
                        rs.getString("password_hash"),
                        rs.getString("nickname"),
                        rs.getString("role")),
                id);
        return users.isEmpty() ? null : users.get(0);
    }

    private UserResponse response(UserRow user) {
        return new UserResponse(user.id(), user.account(), user.nickname(), user.role());
    }

    public record AuthRequest(String account, String nickname, String password) {}
    public record UserResponse(long id, String account, String nickname, String role) {}
    private record UserRow(long id, String account, String passwordHash, String nickname, String role) {}
}
