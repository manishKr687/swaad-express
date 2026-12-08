class Example {
  Object bad(JdbcTemplate jdbc, String name) {
    // ruleid: sql-built-from-text-java
    return jdbc.queryForList("SELECT * FROM menu WHERE name = '" + name + "'");
  }

  Object good(JdbcTemplate jdbc, String name) {
    // ok: sql-built-from-text-java
    return jdbc.queryForList("SELECT * FROM menu WHERE name = ?", name);
  }
}
