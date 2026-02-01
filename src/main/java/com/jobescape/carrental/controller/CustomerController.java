package com.jobescape.carrental.controller;

import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.service.CustomerService;

public class CustomerController {
  private final CustomerService service;
  public CustomerController(CustomerService service) { this.service = service; }

  public void create(Customer c) { service.create(c); }
  public void list() { service.getAll().forEach(x -> System.out.println(x.describe())); }
  public void update(int id, Customer c) { service.update(id, c); }
  public void delete(int id) { service.delete(id); }
}
