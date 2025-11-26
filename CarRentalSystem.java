import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Car class: demonstrates encapsulation (private fields + getters/setters)
 */
class Car {
    private String carId;
    private String carModel;
    private String carBrand;
    private double basePrice;
    private boolean isAvailable;

    public Car(String carId, String carModel, String carBrand, double basePrice, boolean isAvailable) {
        this.carId = carId;
        this.carModel = carModel;
        this.carBrand = carBrand;
        this.basePrice = basePrice;
        this.isAvailable = isAvailable;
    }

    // Getters (read-only access for consumers)
    public String getCarId() {
        return carId;
    }

    public String getCarModel() {
        return carModel;
    }

    public String getCarBrand() {
        return carBrand;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public boolean getIsAvailable() {
        return isAvailable;
    }

    // Setters (system/admin can use these if needed). Note: CLI will not expose
    // editing to customers.
    public void setCarModel(String carModel) {
        this.carModel = carModel;
    }

    public void setCarBrand(String carBrand) {
        this.carBrand = carBrand;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    private void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    // Methods to change availability (encapsulated behavior)
    public void rentCar() {
        setIsAvailable(false);
    }

    public void returnCar() {
        setIsAvailable(true);
    }

    @Override
    public String toString() {
        return String.format("%s | %s %s | $%.2f/day | %s",
                carId, carBrand, carModel, basePrice, (isAvailable ? "Available" : "Rented"));
    }
}

/**
 * Customer class: encapsulates customer information
 */
class Customer {
    private String id;
    private String name;
    private String driverLicenseNumber;

    public Customer(String id, String name, String driverLicenseNumber) {
        this.id = id;
        this.name = name;
        this.driverLicenseNumber = driverLicenseNumber;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDriverLicenseNumber() {
        return driverLicenseNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDriverLicenseNumber(String dl) {
        this.driverLicenseNumber = dl;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | DL: %s", id, name, driverLicenseNumber);
    }
}

/**
 * Rental class: links Customer + Car for a number of days.
 * Provides confirmation slip output.
 */
class Rental {
    private String rentalId;
    private Car car;
    private Customer customer;
    private int rentalDays;
    private LocalDateTime createdAt;
    private boolean active;

    public Rental(String rentalId, Car car, Customer customer, int rentalDays) {
        this.rentalId = rentalId;
        this.car = car;
        this.customer = customer;
        this.rentalDays = rentalDays;
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    public String getRentalId() {
        return rentalId;
    }

    public Car getCar() {
        return car;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public boolean isActive() {
        return active;
    }

    public double calculateTotalPrice() {
        return car.getBasePrice() * rentalDays;
    }

    public void endRental() {
        if (active) {
            active = false;
            car.returnCar();
        }
    }

    public String confirmationSlip() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "--- Confirmation Slip ---\n" +
                "Rental ID: " + rentalId + "\n" +
                "Date: " + createdAt.format(fmt) + "\n" +
                "Customer: " + customer.getName() + " (" + customer.getId() + ")\n" +
                "Driver License: " + customer.getDriverLicenseNumber() + "\n" +
                "Car: " + car.getCarBrand() + " " + car.getCarModel() + " (" + car.getCarId() + ")\n" +
                "Days: " + rentalDays + "\n" +
                String.format("Total Price: $%.2f\n", calculateTotalPrice()) +
                "Status: " + (active ? "Active" : "Returned") + "\n" +
                "-------------------------";
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Days: %d | $%.2f | %s",
                rentalId, car.getCarId(), customer.getId(), rentalDays, calculateTotalPrice(),
                (active ? "Active" : "Returned"));
    }
}

/**
 * CarRentalSystem: combines data and CLI. This is the single public class
 * requested.
 * Demonstrates OOP usage: encapsulation, association/composition, and
 * responsibility separation.
 */
public class CarRentalSystem {
    private List<Car> cars = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<Rental> rentals = new ArrayList<>();

    private int carCounter = 1;
    private int customerCounter = 1;
    private int rentalCounter = 1;

    private Scanner scanner = new Scanner(System.in);

    // ID helpers
    private String nextCarId() {
        return String.format("C%03d", carCounter++);
    }

    private String nextCustomerId() {
        return String.format("CU%03d", customerCounter++);
    }

    private String nextRentalId() {
        return String.format("R%04d", rentalCounter++);
    }

    // Add data
    public Car addCar(String model, String brand, double basePrice) {
        Car c = new Car(nextCarId(), model, brand, basePrice, true);
        cars.add(c);
        return c;
    }

    public Customer addCustomer(String name, String driverLicense) {
        Customer cu = new Customer(nextCustomerId(), name, driverLicense);
        customers.add(cu);
        return cu;
    }

    // Find helpers
    public Optional<Car> findCarById(String id) {
        return cars.stream().filter(c -> c.getCarId().equalsIgnoreCase(id)).findFirst();
    }

    public Optional<Customer> findCustomerById(String id) {
        return customers.stream().filter(cu -> cu.getId().equalsIgnoreCase(id)).findFirst();
    }

    public Optional<Rental> findRentalById(String id) {
        return rentals.stream().filter(r -> r.getRentalId().equalsIgnoreCase(id)).findFirst();
    }

    // Rental operations
    public Optional<Rental> createRental(String carId, String customerId, int days) {
        Optional<Car> oc = findCarById(carId);
        Optional<Customer> ocust = findCustomerById(customerId);
        if (!oc.isPresent() || !ocust.isPresent())
            return Optional.empty();
        Car car = oc.get();
        Customer customer = ocust.get();
        if (!car.getIsAvailable())
            return Optional.empty();
        car.rentCar();
        Rental r = new Rental(nextRentalId(), car, customer, days);
        rentals.add(r);
        return Optional.of(r);
    }

    public boolean returnRental(String rentalId) {
        Optional<Rental> or = findRentalById(rentalId);
        if (!or.isPresent())
            return false;
        Rental r = or.get();
        if (!r.isActive())
            return false;
        r.endRental();
        return true;
    }

    // CLI
    private void printMenu() {
        System.out.println();
        System.out.println("=== Car Rental System ===");
        System.out.println("1) Add Car");
        System.out.println("2) Add Customer");
        System.out.println("3) List Cars");
        System.out.println("4) List Customers");
        System.out.println("5) Create Rental");
        System.out.println("6) List Rentals");
        System.out.println("7) Return Rental");
        System.out.println("8) Exit");
    }

    private String readLine(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    // Seed some data
    private void seed() {
        addCar("Camry", "Toyota", 50.0);
        addCar("Civic", "Honda", 45.0);
        addCar("Model 3", "Tesla", 120.0);
        addCustomer("John Doe", "D1234567");
        addCustomer("Jane Smith", "D9876543");
    }

    private void run() {
        seed();
        boolean run = true;
        while (run) {
            printMenu();
            int choice = readInt("Choose:");
            switch (choice) {
                case 1 -> { // add car
                    System.out.println("-- Add Car --");
                    String model = readLine("Model:");
                    String brand = readLine("Brand:");
                    double price = readDouble("Base price per day:");
                    Car c = addCar(model, brand, price);
                    System.out.println("Added: " + c);
                }
                case 2 -> { // add customer
                    System.out.println("-- Add Customer --");
                    String name = readLine("Name:");
                    String dl = readLine("Driver License:");
                    Customer cu = addCustomer(name, dl);
                    System.out.println("Added: " + cu);
                }
                case 3 -> { // list cars
                    System.out.println("-- Cars --");
                    cars.forEach(System.out::println);
                }
                case 4 -> { // list customers
                    System.out.println("-- Customers --");
                    customers.forEach(System.out::println);
                }
                case 5 -> { // create rental
                    System.out.println("-- Create Rental --");
                    System.out.println("Available cars:");
                    cars.stream().filter(Car::getIsAvailable).forEach(System.out::println);
                    String carId = readLine("Car ID:");
                    String customerId = readLine("Customer ID:");
                    int days = readInt("Days:");
                    Optional<Rental> or = createRental(carId, customerId, days);
                    if (or.isPresent()) {
                        Rental r = or.get();
                        System.out.println("Rental created. Confirmation slip below:\n");
                        System.out.println(r.confirmationSlip());
                    } else {
                        System.out.println("Failed to create rental. Check IDs or availability.");
                    }
                }
                case 6 -> { // list rentals
                    System.out.println("-- Rentals --");
                    rentals.forEach(System.out::println);
                }
                case 7 -> { // return
                    System.out.println("-- Return Rental --");
                    String rid = readLine("Rental ID:");
                    boolean ok = returnRental(rid);
                    System.out.println(ok ? "Returned." : "Failed to return. Check ID or already returned.");
                }
                case 8 -> run = false;
                default -> System.out.println("Invalid option.");
            }
        }
        System.out.println("Bye.");
    }

    public static void main(String[] args) {
        new CarRentalSystem().run();
    }
}
