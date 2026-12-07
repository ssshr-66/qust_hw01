package com.qust.minsu;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
public class ContentController {
    private final JdbcTemplate jdbc;

    public ContentController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/culture")
    public List<CultureInfo> culture() {
        return jdbc.query(
                "SELECT id, category, region, mark, tone, title, summary, content FROM folk_info ORDER BY id",
                (rs, row) -> new CultureInfo(
                        rs.getLong("id"), rs.getString("category"), rs.getString("region"),
                        rs.getString("mark"), rs.getString("tone"), rs.getString("title"),
                        rs.getString("summary"), rs.getString("content")));
    }

    @GetMapping("/news")
    public List<NewsItem> news() {
        return jdbc.query(
                "SELECT id, category, date_label, title, summary, content FROM folk_news ORDER BY id DESC",
                (rs, row) -> new NewsItem(
                        rs.getLong("id"), rs.getString("category"), rs.getString("date_label"),
                        rs.getString("title"), rs.getString("summary"), rs.getString("content")));
    }

    @GetMapping("/events")
    public List<EventItem> events() {
        return jdbc.query(
                "SELECT id, date_label, status, location, mark, tone, category, title, summary, content FROM folk_event ORDER BY id",
                (rs, row) -> new EventItem(
                        rs.getLong("id"), rs.getString("date_label"), rs.getString("status"),
                        rs.getString("location"), rs.getString("mark"), rs.getString("tone"),
                        rs.getString("category"), rs.getString("title"), rs.getString("summary"),
                        rs.getString("content")));
    }

    public record CultureInfo(long id, String category, String region, String mark, String tone,
                              String title, String summary, String content) {}
    public record NewsItem(long id, String category, String date, String title,
                           String summary, String content) {}
    public record EventItem(long id, String date, String status, String location, String mark,
                            String tone, String category, String title, String summary,
                            String content) {}
}
