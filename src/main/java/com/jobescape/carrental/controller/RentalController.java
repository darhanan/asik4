package com.jobescape.carrental.controller;

import com.jobescape.carrental.service.RentalService;

import java.time.LocalDate;

public class RentalController {
  private final RentalService service;
  public RentalController(RentalService service) { this.service = service; }

  public void create(int carId, int customerId, String refName, LocalDate startDate) {
    service.createRental(carId, customerId, refName, startDate);
  }

  public void list() {
    service.listRentals().forEach(System.out::println);
  }

  public void close(int rentalId, LocalDate endDate) {
    service.closeRental(rentalId, endDate);
  }

  public void delete(int id) {
    service.deleteRental(id);
  }
}
