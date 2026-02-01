package com.jobescape.carrental.repository;

import com.jobescape.carrental.exception.DatabaseOperationException;
import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository {

  public Customer create(Customer customer) {
    String sql = "INSERT INTO customers(name, email, phone) VALUES(?,?,?) RETURNING id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, customer.getName());
      ps.setString(2, customer.getEmail());
      ps.setString(3, customer.getPhone());
      rs = ps.executeQuery();
      if (rs.next()) customer.setId(rs.getInt(1));
      return customer;
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error creating customer", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public boolean existsByEmail(String email) {
    String sql = "SELECT 1 FROM customers WHERE email=?";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, email);
      rs = ps.executeQuery();
      return rs.next();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error checking email", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public List<Customer> getAll() {
    String sql = "SELECT id, name, email, phone FROM customers ORDER BY id";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
    List<Customer> out = new ArrayList<>();

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      rs = ps.executeQuery();
      while (rs.next()) {
        out.add(new Customer(
          rs.getInt("id"),
          rs.getString("name"),
          rs.getString("email"),
          rs.getString("phone")
        ));
      }
      return out;
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error reading customers", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public Optional<Customer> getById(int id) {
    String sql = "SELECT id, name, email, phone FROM customers WHERE id=?";
    Connection c = null; PreparedStatement ps = null; ResultSet rs = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, id);
      rs = ps.executeQuery();
      if (!rs.next()) return Optional.empty();
      return Optional.of(new Customer(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getString("email"),
        rs.getString("phone")
      ));
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error reading customer by id", e);
    } finally {
      DatabaseConnection.closeQuietly(rs, ps, c);
    }
  }

  public void update(int id, Customer customer) {
    String sql = "UPDATE customers SET name=?, email=?, phone=? WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setString(1, customer.getName());
      ps.setString(2, customer.getEmail());
      ps.setString(3, customer.getPhone());
      ps.setInt(4, id);
      int updated = ps.executeUpdate();
      if (updated == 0) throw new SQLException("No rows updated");
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error updating customer", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }

  public void delete(int id) {
    String sql = "DELETE FROM customers WHERE id=?";
    Connection c = null; PreparedStatement ps = null;

    try {
      c = DatabaseConnection.getConnection();
      ps = c.prepareStatement(sql);
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new DatabaseOperationException("DB error deleting customer", e);
    } finally {
      DatabaseConnection.closeQuietly(null, ps, c);
    }
  }
}
