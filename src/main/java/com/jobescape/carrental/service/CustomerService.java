package com.jobescape.carrental.service;

import com.jobescape.carrental.exception.DuplicateResourceException;
import com.jobescape.carrental.exception.ResourceNotFoundException;
import com.jobescape.carrental.model.Customer;
import com.jobescape.carrental.repository.CustomerRepository;

import java.util.List;

public class CustomerService {
  private final CustomerRepository repo;

  public CustomerService(CustomerRepository repo) { this.repo = repo; }

  public Customer create(Customer customer) {
    customer.validate();
    if (repo.existsByEmail(customer.getEmail()))
      throw new DuplicateResourceException("Customer with this email already exists: " + customer.getEmail());
    return repo.create(customer);
  }

  public List<Customer> getAll() { return repo.getAll(); }

  public Customer getByIdOrThrow(int id) {
    return repo.getById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
  }

  public void update(int id, Customer customer) {
    getByIdOrThrow(id);
    customer.validate();
    repo.update(id, customer);
  }

  public void delete(int id) {
    getByIdOrThrow(id);
    repo.delete(id);
  }
}
