package com.qust.minsu;

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate jdbc;

    public AdminController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/culture")
    public List<ContentController.CultureInfo> culture(HttpSession session) {
        requireAdmin(session);
        return jdbc.query(
                "SELECT id, category, region, mark, tone, title, summary, content FROM folk_info ORDER BY id",
                (rs, row) -> new ContentController.CultureInfo(
                        rs.getLong("id"), rs.getString("category"), rs.getString("region"),
                        rs.getString("mark"), rs.getString("tone"), rs.getString("title"),
                        rs.getString("summary"), rs.getString("content")));
    }

    @PostMapping("/culture")
    public AdminResult addCulture(@RequestBody CultureForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("INSERT INTO folk_info(category, region, mark, tone, title, summary, content) VALUES (?, ?, ?, ?, ?, ?, ?)",
                form.category(), form.region(), form.mark(), form.tone(), form.title(), form.summary(), form.content());
        return new AdminResult("已添加");
    }

    @PutMapping("/culture/{id}")
    public AdminResult updateCulture(@PathVariable long id, @RequestBody CultureForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("UPDATE folk_info SET category=?, region=?, mark=?, tone=?, title=?, summary=?, content=? WHERE id=?",
                form.category(), form.region(), form.mark(), form.tone(), form.title(), form.summary(), form.content(), id);
        return new AdminResult("已保存");
    }

    @DeleteMapping("/culture/{id}")
    public ResponseEntity<Void> deleteCulture(@PathVariable long id, HttpSession session) {
        requireAdmin(session);
        jdbc.update("DELETE FROM folk_info WHERE id=?", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/news")
    public List<ContentController.NewsItem> news(HttpSession session) {
        requireAdmin(session);
        return jdbc.query(
                "SELECT id, category, date_label, title, summary, content FROM folk_news ORDER BY id DESC",
                (rs, row) -> new ContentController.NewsItem(
                        rs.getLong("id"), rs.getString("category"), rs.getString("date_label"),
                        rs.getString("title"), rs.getString("summary"), rs.getString("content")));
    }

    @PostMapping("/news")
    public AdminResult addNews(@RequestBody NewsForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("INSERT INTO folk_news(category, date_label, title, summary, content) VALUES (?, ?, ?, ?, ?)",
                form.category(), form.date(), form.title(), form.summary(), form.content());
        return new AdminResult("已添加");
    }

    @PutMapping("/news/{id}")
    public AdminResult updateNews(@PathVariable long id, @RequestBody NewsForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("UPDATE folk_news SET category=?, date_label=?, title=?, summary=?, content=? WHERE id=?",
                form.category(), form.date(), form.title(), form.summary(), form.content(), id);
        return new AdminResult("已保存");
    }

    @DeleteMapping("/news/{id}")
    public ResponseEntity<Void> deleteNews(@PathVariable long id, HttpSession session) {
        requireAdmin(session);
        jdbc.update("DELETE FROM folk_news WHERE id=?", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/events")
    public List<ContentController.EventItem> events(HttpSession session) {
        requireAdmin(session);
        return jdbc.query(
                "SELECT id, date_label, status, location, mark, tone, category, title, summary, content FROM folk_event ORDER BY id",
                (rs, row) -> new ContentController.EventItem(
                        rs.getLong("id"), rs.getString("date_label"), rs.getString("status"),
                        rs.getString("location"), rs.getString("mark"), rs.getString("tone"),
                        rs.getString("category"), rs.getString("title"), rs.getString("summary"),
                        rs.getString("content")));
    }

    @PostMapping("/events")
    public AdminResult addEvent(@RequestBody EventForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("INSERT INTO folk_event(date_label, status, location, mark, tone, category, title, summary, content) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                form.date(), form.status(), form.location(), form.mark(), form.tone(), form.category(),
                form.title(), form.summary(), form.content());
        return new AdminResult("已添加");
    }

    @PutMapping("/events/{id}")
    public AdminResult updateEvent(@PathVariable long id, @RequestBody EventForm form, HttpSession session) {
        requireAdmin(session);
        jdbc.update("UPDATE folk_event SET date_label=?, status=?, location=?, mark=?, tone=?, category=?, title=?, summary=?, content=? WHERE id=?",
                form.date(), form.status(), form.location(), form.mark(), form.tone(), form.category(),
                form.title(), form.summary(), form.content(), id);
        return new AdminResult("已保存");
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable long id, HttpSession session) {
        requireAdmin(session);
        jdbc.update("DELETE FROM folk_event WHERE id=?", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/registrations")
    public List<RegistrationRecord> registrations(HttpSession session) {
        requireAdmin(session);
        return jdbc.query(
                "SELECT r.id, e.id AS event_id, e.title AS event_title, e.date_label AS event_date, " +
                "u.nickname, u.account, DATE_FORMAT(r.created_at, '%Y-%m-%d %H:%i') AS created_at, " +
                "(SELECT COUNT(*) FROM event_registration r2 WHERE r2.event_id = e.id) AS event_count " +
                "FROM event_registration r JOIN user_account u ON u.id = r.user_id " +
                "JOIN folk_event e ON e.id = r.event_id ORDER BY r.created_at DESC",
                (rs, row) -> new RegistrationRecord(
                        rs.getLong("id"), rs.getLong("event_id"), rs.getString("event_title"),
                        rs.getString("event_date"), rs.getString("nickname"), rs.getString("account"),
                        rs.getString("created_at"), rs.getLong("event_count")));
    }

    @GetMapping("/users")
    public List<UserRecord> users(HttpSession session) {
        requireAdmin(session);
        return jdbc.query(
                "SELECT id, account, nickname, DATE_FORMAT(created_at, '%Y-%m-%d %H:%i') AS created_at " +
                "FROM user_account WHERE role='USER' ORDER BY created_at DESC",
                (rs, row) -> new UserRecord(
                        rs.getLong("id"), rs.getString("account"), rs.getString("nickname"),
                        rs.getString("created_at")));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable long id, HttpSession session) {
        requireAdmin(session);
        jdbc.update("DELETE FROM user_account WHERE id=? AND role='USER'", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public AdminStats stats(HttpSession session) {
        requireAdmin(session);
        return new AdminStats(
                jdbc.queryForObject("SELECT COUNT(*) FROM user_account WHERE role='USER'", Long.class),
                jdbc.queryForObject("SELECT COUNT(*) FROM folk_info", Long.class),
                jdbc.queryForObject("SELECT COUNT(*) FROM folk_news", Long.class),
                jdbc.queryForObject("SELECT COUNT(*) FROM folk_event", Long.class),
                jdbc.queryForObject("SELECT COUNT(*) FROM event_registration", Long.class));
    }

    private void requireAdmin(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM user_account WHERE id=? AND role='ADMIN'", Integer.class,
                ((Number) userId).longValue());
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "仅管理员可以管理内容");
        }
    }

    public record CultureForm(String category, String region, String mark, String tone,
                              String title, String summary, String content) {}
    public record NewsForm(String category, String date, String title, String summary, String content) {}
    public record EventForm(String date, String status, String location, String mark, String tone,
                            String category, String title, String summary, String content) {}
    public record RegistrationRecord(long id, long eventId, String eventTitle, String eventDate,
                                     String nickname, String account, String createdAt, long eventCount) {}
    public record UserRecord(long id, String account, String nickname, String createdAt) {}
    public record AdminStats(long users, long culture, long news, long events, long registrations) {}
    public record AdminResult(String message) {}
}
