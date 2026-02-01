package com.jobescape.carrental;

import com.jobescape.carrental.controller.*;
import com.jobescape.carrental.exception.*;
import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.repository.*;
import com.jobescape.carrental.service.*;

import java.time.LocalDate;
import java.util.Scanner;
import java.sql.*;

public class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);

    String url = "jdbc:postgresql://localhost:5432/car_rental_db";
    String user = "postgres";
    String password = "dar200700";

    try {
      Connection conn = DriverManager.getConnection(url, user, password);

      String availableCarsQuery = "SELECT id, name, plate_number, daily_rate FROM cars " +
              "WHERE id NOT IN (SELECT car_id FROM rentals WHERE status = 'ACTIVE')";
      PreparedStatement availableCarsStmt = conn.prepareStatement(availableCarsQuery);
      ResultSet availableCarsResult = availableCarsStmt.executeQuery();

      System.out.println("Available Cars:");
      while (availableCarsResult.next()) {
        String carName = availableCarsResult.getString("name");
        String plateNumber = availableCarsResult.getString("plate_number");
        double dailyRate = availableCarsResult.getDouble("daily_rate");
        System.out.println("Car: " + carName + " | Plate: " + plateNumber + " | Rate: " + dailyRate);
      }

      System.out.print("\nEnter Car Plate Number: ");
      String plateNumber = scanner.nextLine();

      String customerEmail = "";
      boolean emailExists = false;

      do {
        System.out.print("Enter Customer Email: ");
        customerEmail = scanner.nextLine();

        String emailCheckQuery = "SELECT id FROM customers WHERE email = ?";
        PreparedStatement emailCheckStmt = conn.prepareStatement(emailCheckQuery);
        emailCheckStmt.setString(1, customerEmail);
        ResultSet emailCheckResult = emailCheckStmt.executeQuery();

        if (emailCheckResult.next()) {
          System.out.println("Customer email already exists! Please enter a new email.");
          emailExists = true;
        } else {
          emailExists = false;
        }
      } while (emailExists);

      System.out.print("Enter Rental Start Date (YYYY-MM-DD): ");
      String startDate = scanner.nextLine();

      String carQuery = "SELECT id FROM cars WHERE plate_number = ?";
      PreparedStatement carStmt = conn.prepareStatement(carQuery);
      carStmt.setString(1, plateNumber);
      ResultSet carResult = carStmt.executeQuery();

      if (!carResult.next()) {
        System.out.println("Car not found with plate number: " + plateNumber);
        return;
      }

      int carId = carResult.getInt("id");

      String customerQuery = "INSERT INTO customers (name, email, phone) VALUES (?, ?, ?)";
      PreparedStatement customerStmt = conn.prepareStatement(customerQuery);

      System.out.print("Enter Customer Name: ");
      String customerName = scanner.nextLine();

      System.out.print("Enter Customer Phone: ");
      String customerPhone = scanner.nextLine();

      customerStmt.setString(1, customerName);
      customerStmt.setString(2, customerEmail);
      customerStmt.setString(3, customerPhone);

      int rowsAffected = customerStmt.executeUpdate();

      if (rowsAffected > 0) {
        System.out.println("Customer successfully created: " + customerEmail);
      } else {
        System.out.println("Failed to create customer.");
        return;
      }

      String findCustomerIdQuery = "SELECT id FROM customers WHERE email = ?";
      PreparedStatement findCustomerIdStmt = conn.prepareStatement(findCustomerIdQuery);
      findCustomerIdStmt.setString(1, customerEmail);
      ResultSet customerResult = findCustomerIdStmt.executeQuery();

      if (!customerResult.next()) {
        System.out.println("Customer not found after creation!");
        return;
      }

      int customerId = customerResult.getInt("id");

      String rentalQuery = "INSERT INTO rentals (name, car_id, customer_id, start_date, status) VALUES (?, ?, ?, ?, ?)";
      PreparedStatement rentalStmt = conn.prepareStatement(rentalQuery);

      String rentalName = "RENTAL-" + System.currentTimeMillis();
      rentalStmt.setString(1, rentalName);
      rentalStmt.setInt(2, carId);
      rentalStmt.setInt(3, customerId);
      rentalStmt.setDate(4, Date.valueOf(startDate));
      rentalStmt.setString(5, "ACTIVE");

      int rentalRowsAffected = rentalStmt.executeUpdate();

      if (rentalRowsAffected > 0) {
        System.out.println("Rental successfully created for customer: " + customerEmail + " with car: " + plateNumber);
      } else {
        System.out.println("Failed to create rental.");
      }

      conn.close();
    } catch (SQLException e) {
      e.printStackTrace();
    } finally {
      scanner.close();
    }
  }
}
