Car Rental CLI — README
========================

Overview
--------
This is a simple command-line Car Rental System implemented in Java. It demonstrates core OOP concepts (encapsulation, association, and responsibility separation) and provides a small interactive CLI so a customer can rent a car and receive a confirmation slip.

Files
-----
- `CarRentalSystem.java` — Single-file implementation containing 4 classes:
  - `Car` — represents a car and its properties (encapsulated).
  - `Customer` — represents a customer with their details.
  - `Rental` — represents a rental record and can produce a confirmation slip.
  - `CarRentalSystem` — the CLI and program entry point (contains in-memory lists and operations).

Design & OOP Concepts
---------------------
- Encapsulation: All class attributes are `private`. Access is provided via getters (and setters where appropriate). The `Car` class exposes `rentCar()` and `returnCar()` methods to change availability rather than letting external code flip flags directly.
- Abstraction / Responsibility Separation: `Car`, `Customer`, and `Rental` encapsulate their own data and behaviors. `CarRentalSystem` coordinates those objects and contains CLI logic.
- Association / Composition: `Rental` associates a `Customer` with a `Car` for N days. The system holds collections of these objects.

Note: This sample doesn't implement inheritance or polymorphism because the domain here doesn't require multiple related types (e.g., `Vehicle` as a base class). If you add other vehicle types later, you can introduce inheritance (e.g., `Vehicle -> Car, Truck`).

Features
--------
- Add cars and customers
- List cars/customers
- Create a rental (if the car is available)
- Return a rental
- On successful rental creation, the system prints a human-friendly confirmation slip with rental ID, date, customer and car details, days and price.

How to run
----------
Open a terminal, change to the project directory and run:

```bash
javac CarRentalSystem.java
java CarRentalSystem
```

Try the interactive menu. Some demo data is seeded on startup (3 cars, 2 customers).

Extending the project
---------------------
- Persist data to files or a database.
- Move each class to its own `.java` file and a proper package.
- Add user authentication and role-based access (admin vs customer) to prevent customers from editing car details.
- Add unit tests for the core logic.

Contact / Notes
---------------
This README is written to be approachable and human-friendly — if you'd like, I can split classes into separate files, add persistence, or add a simple admin interface next.