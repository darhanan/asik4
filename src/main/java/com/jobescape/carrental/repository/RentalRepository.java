package com.jobescape.carrental.repository;

import com.jobescape.carrental.exception.DatabaseOperationException;
import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.model.Rental;
import com.jobescape.carrental.model.RentalStatus;
import com.jobescape.carrental.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RentalRepository {

  public boolean existsActiveRentalForCar(int carId) {
    String sql = "SELECT 1 FROM rentals WHERE car_id=? AND status='ACTIVE'";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, carId);
      rs = ps.executeQuery();
      return rs.next();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error checking active rental", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public Rental create(int carId, int customerId, String refName, LocalDate startDate) {
    String sql =
      "INSERT INTO rentals(name, car_id, customer_id, start_date, end_date, status) " +
      "VALUES(?,?,?,?,?,?) RETURNING id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, refName);
      ps.setInt(2, carId);
      ps.setInt(3, customerId);
      ps.setDate(4, java.sql.Date.valueOf(startDate));
      ps.setNull(5, Types.DATE);
      ps.setString(6, RentalStatus.ACTIVE.name());

      rs = ps.executeQuery();
      int id = -1;
      if (rs.next()) id = rs.getInt(1);

      // Lightweight placeholder (service can re-load joined view if needed)
      return new Rental(id, refName,
        new Car(carId, "tmp", "tmp", 1, true),
        new Customer(customerId, "tmp", "tmp@tmp.com", "tmp"),
        startDate, null, RentalStatus.ACTIVE);

    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error creating rental", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public List<Map<String,Object>> getAllJoined() {
    String sql =
      "SELECT r.id as rental_id, r.name as rental_name, r.start_date, r.end_date, r.status, " +
      "       c.id as car_id, c.name as car_name, c.plate_number, c.daily_rate, c.is_active, " +
      "       cu.id as customer_id, cu.name as customer_name, cu.email, cu.phone " +
      "FROM rentals r " +
      "JOIN cars c ON c.id = r.car_id " +
      "JOIN customers cu ON cu.id = r.customer_id " +
      "ORDER BY r.id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
    List<Map<String,Object>> out = new ArrayList<>();

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      rs = ps.executeQuery();
      while (rs.next()) {
        Map<String,Object> row = new LinkedHashMap<>();
        row.put("rental_id", rs.getInt("rental_id"));
        row.put("rental_name", rs.getString("rental_name"));
        row.put("start_date", rs.getDate("start_date").toLocalDate());

        java.sql.Date end = rs.getDate("end_date");
        row.put("end_date", end == null ? null : end.toLocalDate());

        row.put("status", rs.getString("status"));

        row.put("car_id", rs.getInt("car_id"));
        row.put("car_name", rs.getString("car_name"));
        row.put("plate_number", rs.getString("plate_number"));
        row.put("daily_rate", rs.getDouble("daily_rate"));
        row.put("car_active", rs.getBoolean("is_active"));

        row.put("customer_id", rs.getInt("customer_id"));
        row.put("customer_name", rs.getString("customer_name"));
        row.put("email", rs.getString("email"));
        row.put("phone", rs.getString("phone"));

        out.add(row);
      }
      return out;
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error reading rentals", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public void closeRental(int rentalId, LocalDate endDate) {
    String sql = "UPDATE rentals SET end_date=?, status='CLOSED' WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setDate(1, java.sql.Date.valueOf(endDate));
      ps.setInt(2, rentalId);
      int updated = ps.executeUpdate();
      if (updated == 0) throw new SQLException("No rows updated");
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error closing rental", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }

  public void delete(int id) {
    String sql = "DELETE FROM rentals WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error deleting rental", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }
}
