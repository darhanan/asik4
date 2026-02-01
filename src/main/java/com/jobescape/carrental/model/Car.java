package com.jobescape.carrental.model;

import com.jobescape.carrental.exception.InvalidInputException;

public class Car extends BaseEntity implements Validatable, PricedItem {
  private String plateNumber;
  private double dailyRate;
  private boolean active;

  public Car(int id, String name, String plateNumber, double dailyRate, boolean active) {
    super(id, name);
    this.plateNumber = plateNumber;
    this.dailyRate = dailyRate;
    this.active = active;
    validate();
  }

  @Override public String entityType() { return "Car"; }

  @Override public String toDisplayString() {
    return "id=" + getId() + ", name=" + getName() +
           ", plate=" + plateNumber + ", rate=" + dailyRate + ", active=" + active;
  }

  @Override public double getDailyRate() { return dailyRate; }

  @Override public void validate() {
    if (plateNumber == null || plateNumber.trim().isEmpty())
      throw new InvalidInputException("plateNumber must not be empty");
    if (dailyRate <= 0)
      throw new InvalidInputException("dailyRate must be > 0");
  }

  public String getPlateNumber() { return plateNumber; }
  public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; validate(); }

  public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; validate(); }
  public boolean isActive() { return active; }
  public void setActive(boolean active) { this.active = active; }
}
