package com.jobescape.carrental.model;

import com.jobescape.carrental.exception.InvalidInputException;

public abstract class BaseEntity {
  private int id;
  private String name;

  protected BaseEntity(int id, String name) {
    this.id = id;
    setName(name);
  }

  public abstract String entityType();
  public abstract String toDisplayString();

  public String describe() {
    return "[" + entityType() + "] " + toDisplayString();
  }

  public int getId() { return id; }
  public void setId(int id) {
    if (id < 0) throw new InvalidInputException("id must be >= 0");
    this.id = id;
  }

  public String getName() { return name; }
  public void setName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new InvalidInputException("name must not be empty");
    }
    this.name = name.trim();
  }
}
