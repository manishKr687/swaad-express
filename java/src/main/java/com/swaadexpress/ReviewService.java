package com.swaadexpress;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Customer reviews, shown on a simple HTML page. */
@Service
public class ReviewService {
  private final JdbcTemplate jdbc;

  public ReviewService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public void addReview(int menuId, String author, String text) {
    jdbc.update(
        "INSERT INTO reviews (menu_id, author, text) VALUES (?, ?, ?)", menuId, author, text);
  }

  public String reviewsPage(int menuId) {
    List<Map<String, Object>> rows =
        jdbc.queryForList("SELECT author, text FROM reviews WHERE menu_id = ?", menuId);
    StringBuilder items = new StringBuilder();
    for (Map<String, Object> r : rows) {
      items
          .append("<li><b>")
          .append(r.get("AUTHOR"))
          .append("</b>: ")
          .append(r.get("TEXT"))
          .append("</li>");
    }
    return "<html><body><h1>Reviews</h1><ul>" + items + "</ul></body></html>";
  }
}
