package com.jobescape.carrental.model;

import com.jobescape.carrental.exception.InvalidInputException;

public class Customer extends BaseEntity implements Validatable {
  private String email;
  private String phone;

  public Customer(int id, String name, String email, String phone) {
    super(id, name);
    this.email = email;
    this.phone = phone;
    validate();
  }

  @Override public String entityType() { return "Customer"; }

  @Override public String toDisplayString() {
    return "id=" + getId() + ", name=" + getName() + ", email=" + email + ", phone=" + phone;
  }

  @Override public void validate() {
    if (email == null || !email.contains("@")) throw new InvalidInputException("invalid email");
    if (phone == null || phone.trim().isEmpty()) throw new InvalidInputException("phone must not be empty");
  }

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; validate(); }

  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; validate(); }
}
