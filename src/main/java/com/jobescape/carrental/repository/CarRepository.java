package com.jobescape.carrental.repository;

import com.jobescape.carrental.exception.DatabaseOperationException;
import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarRepository {

  public Car create(Car car) {
    String sql = "INSERT INTO cars(name, plate_number, daily_rate, is_active) VALUES(?,?,?,?) RETURNING id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, car.getName());
      ps.setString(2, car.getPlateNumber());
      ps.setDouble(3, car.getDailyRate());
      ps.setBoolean(4, car.isActive());
      rs = ps.executeQuery();
      if (rs.next()) car.setId(rs.getInt(1));
      return car;
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error creating car", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public List<Car> getAll() {
    String sql = "SELECT id, name, plate_number, daily_rate, is_active FROM cars ORDER BY id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
    List<Car> out = new ArrayList<>();

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      rs = ps.executeQuery();
      while (rs.next()) {
        out.add(new Car(
          rs.getInt("id"),
          rs.getString("name"),
          rs.getString("plate_number"),
          rs.getDouble("daily_rate"),
          rs.getBoolean("is_active")
        ));
      }
      return out;
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error reading cars", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public Optional<Car> getById(int id) {
    String sql = "SELECT id, name, plate_number, daily_rate, is_active FROM cars WHERE id=?";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, id);
      rs = ps.executeQuery();
      if (!rs.next()) return Optional.empty();
      return Optional.of(new Car(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getString("plate_number"),
        rs.getDouble("daily_rate"),
        rs.getBoolean("is_active")
      ));
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error reading car by id", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public boolean existsByPlate(String plate) {
    String sql = "SELECT 1 FROM cars WHERE plate_number=?";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, plate);
      rs = ps.executeQuery();
      return rs.next();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error checking plate", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public void update(int id, Car car) {
    String sql = "UPDATE cars SET name=?, plate_number=?, daily_rate=?, is_active=? WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, car.getName());
      ps.setString(2, car.getPlateNumber());
      ps.setDouble(3, car.getDailyRate());
      ps.setBoolean(4, car.isActive());
      ps.setInt(5, id);

      int updated = ps.executeUpdate();
      if (updated == 0) throw new SQLException("No rows updated");
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error updating car", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }

  public void delete(int id) {
    String sql = "DELETE FROM cars WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error deleting car", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }
}
