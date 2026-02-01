package com.jobescape.carrental.service;

import com.jobescape.carrental.exception.InvalidInputException;
import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.repository.RentalRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class RentalService {
  private final RentalRepository repo;
  private final CarService carService;
  private final CustomerService customerService;

  public RentalService(RentalRepository repo, CarService carService, CustomerService customerService) {
    this.repo = repo;
    this.carService = carService;
    this.customerService = customerService;
  }

  public void createRental(int carId, int customerId, String refName, LocalDate startDate) {
    if (refName == null || refName.trim().isEmpty()) throw new InvalidInputException("rental name(ref) required");
    if (startDate == null) throw new InvalidInputException("startDate required");

    Car car = carService.getByIdOrThrow(carId);
    Customer customer = customerService.getByIdOrThrow(customerId);

    if (!car.isActive()) throw new InvalidInputException("Car is not active, cannot be rented");
    if (repo.existsActiveRentalForCar(carId)) throw new InvalidInputException("Car already has an ACTIVE rental");

    repo.create(carId, customerId, refName.trim(), startDate);
  }

  public List<Map<String,Object>> listRentals() {
    return repo.getAllJoined();
  }

  public void closeRental(int rentalId, LocalDate endDate) {
    if (endDate == null) throw new InvalidInputException("endDate required");
    repo.closeRental(rentalId, endDate);
  }

  public void deleteRental(int id) {
    repo.delete(id);
  }
}
