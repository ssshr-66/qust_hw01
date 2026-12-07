package com.qust.minsu;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/events")
public class EventRegistrationController {
    private final JdbcTemplate jdbc;

    public EventRegistrationController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/my-registrations")
    public List<Long> myRegistrations(HttpSession session) {
        long userId = requireUser(session);
        return jdbc.queryForList(
                "SELECT event_id FROM event_registration WHERE user_id = ?", Long.class, userId);
    }

    @PostMapping("/{eventId}/registrations")
    public RegistrationResult register(@PathVariable long eventId, HttpSession session) {
        long userId = requireUser(session);
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM folk_event WHERE id = ?", Integer.class, eventId);
        if (exists == null || exists == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "活动不存在");
        }

        int added = jdbc.update(
                "INSERT IGNORE INTO event_registration(user_id, event_id) VALUES (?, ?)", userId, eventId);
        return new RegistrationResult(true, added == 0 ? "你已经报过名" : "报名成功");
    }

    @DeleteMapping("/{eventId}/registrations")
    public ResponseEntity<Void> cancel(@PathVariable long eventId, HttpSession session) {
        long userId = requireUser(session);
        jdbc.update("DELETE FROM event_registration WHERE user_id = ? AND event_id = ?", userId, eventId);
        return ResponseEntity.noContent().build();
    }

    private long requireUser(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录后报名");
        }
        return ((Number) userId).longValue();
    }

    public record RegistrationResult(boolean registered, String message) {}
}
