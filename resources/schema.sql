DROP TABLE IF EXISTS rentals;
DROP TABLE IF EXISTS cars;
DROP TABLE IF EXISTS customers;

CREATE TABLE cars (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  plate_number VARCHAR(20) NOT NULL UNIQUE,
  daily_rate NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0),
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE customers (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  phone VARCHAR(40) NOT NULL
);

CREATE TABLE rentals (
  id SERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  car_id INT NOT NULL REFERENCES cars(id) ON DELETE RESTRICT,
  customer_id INT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
  start_date DATE NOT NULL,
  end_date DATE NULL,
  status VARCHAR(20) NOT NULL
);

CREATE INDEX idx_rentals_car_status ON rentals(car_id, status);

-- Optional sample data
INSERT INTO cars (name, plate_number, daily_rate) VALUES
('Toyota Camry', 'KZ-777-AAA', 45.00),
('Hyundai Accent', 'KZ-123-BBB', 30.00);

INSERT INTO customers (name, email, phone) VALUES
('Aruzhan', 'aruzhan@mail.com', '+7 701 000 0000'),
('Dias', 'dias@mail.com', '+7 702 000 0000');

INSERT INTO rentals (name, car_id, customer_id, start_date, end_date, status)
VALUES ('RENTAL-2026-0001', 1, 1, '2026-01-20', NULL, 'ACTIVE');
