package com.jobescape.carrental.model;

import com.jobescape.carrental.exception.InvalidInputException;

import java.time.LocalDate;

public class Rental extends BaseEntity implements Validatable {
  private Car car;
  private Customer customer;
  private LocalDate startDate;
  private LocalDate endDate;
  private RentalStatus status;

  public Rental(int id, String name, Car car, Customer customer,
                LocalDate startDate, LocalDate endDate, RentalStatus status) {
    super(id, name);
    this.car = car;
    this.customer = customer;
    this.startDate = startDate;
    this.endDate = endDate;
    this.status = status;
    validate();
  }

  @Override public String entityType() { return "Rental"; }

  @Override public String toDisplayString() {
    return "id=" + getId() + ", ref=" + getName() +
           ", carId=" + (car == null ? "null" : car.getId()) +
           ", customerId=" + (customer == null ? "null" : customer.getId()) +
           ", start=" + startDate + ", end=" + endDate + ", status=" + status;
  }

  @Override public void validate() {
    if (car == null) throw new InvalidInputException("car is required");
    if (customer == null) throw new InvalidInputException("customer is required");
    if (startDate == null) throw new InvalidInputException("startDate is required");
    if (status == null) throw new InvalidInputException("status is required");
    if (endDate != null && endDate.isBefore(startDate))
      throw new InvalidInputException("endDate cannot be before startDate");
    if (status == RentalStatus.CLOSED && endDate == null)
      throw new InvalidInputException("endDate is required when status is CLOSED");
  }

  public Car getCar() { return car; }
  public Customer getCustomer() { return customer; }
  public LocalDate getStartDate() { return startDate; }
  public LocalDate getEndDate() { return endDate; }
  public RentalStatus getStatus() { return status; }

  public void close(LocalDate endDate) {
    this.status = RentalStatus.CLOSED;
    this.endDate = endDate;
    validate();
  }
}
