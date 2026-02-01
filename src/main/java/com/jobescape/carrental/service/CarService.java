package com.jobescape.carrental.service;

import com.jobescape.carrental.exception.DuplicateResourceException;
import com.jobescape.carrental.exception.ResourceNotFoundException;
import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.repository.CarRepository;

import java.util.List;

public class CarService {
  private final CarRepository repo;

  public CarService(CarRepository repo) { this.repo = repo; }

  public Car create(Car car) {
    car.validate();
    if (repo.existsByPlate(car.getPlateNumber()))
      throw new DuplicateResourceException("Car with this plate already exists: " + car.getPlateNumber());
    return repo.create(car);
  }

  public List<Car> getAll() { return repo.getAll(); }

  public Car getByIdOrThrow(int id) {
    return repo.getById(id).orElseThrow(() -> new ResourceNotFoundException("Car not found: " + id));
  }

  public void update(int id, Car car) {
    getByIdOrThrow(id);
    car.validate();
    repo.update(id, car);
  }

  public void delete(int id) {
    getByIdOrThrow(id);
    repo.delete(id);
  }
}
