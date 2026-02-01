package com.jobescape.carrental.controller;

import com.jobescape.carrental.model.Car;
import com.jobescape.carrental.service.CarService;

public class CarController {
  private final CarService service;
  public CarController(CarService service) { this.service = service; }

  public void create(Car car) { service.create(car); }
  public void list() { service.getAll().forEach(c -> System.out.println(c.describe())); }
  public void update(int id, Car car) { service.update(id, car); }
  public void delete(int id) { service.delete(id); }
}
