package com.jobescape.carrental.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseConnection {
  // Update these for your pgAdmin setup:
  private static final String URL = "jdbc:postgresql://localhost:5432/car_rental_db";
  private static final String USER = "postgres";
  private static final String PASS = "dar200700";

  private DatabaseConnection() {}

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(URL, USER, PASS);
  }

  public static void closeQuietly(ResultSet rs, PreparedStatement ps, Connection c) {
    try { if (rs != null) rs.close(); } catch (Exception ignored) {}
    try { if (ps != null) ps.close(); } catch (Exception ignored) {}
    try { if (c != null) c.close(); } catch (Exception ignored) {}
  }
}
