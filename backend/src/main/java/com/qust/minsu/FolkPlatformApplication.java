package com.qust.minsu;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class FolkPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(FolkPlatformApplication.class, args);
    }

    @Bean
    CommandLineRunner createDemoAdmin(JdbcTemplate jdbc) {
        return args -> {
            Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM user_account WHERE account = 'admin'", Integer.class);
            if (count == null || count == 0) {
                jdbc.update(
                        "INSERT INTO user_account(account, password_hash, nickname, role) VALUES (?, ?, ?, 'ADMIN')",
                        "admin", new BCryptPasswordEncoder().encode("admin123"), "平台管理员");
            } else {
                jdbc.update("UPDATE user_account SET role = 'ADMIN' WHERE account = 'admin'");
            }
        };
    }
}
