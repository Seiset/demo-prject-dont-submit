import controllers.Car;
import controllers.CarService;
import controllers.CarRepository;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Подключаем драйвер вручную (можно убрать в Java 8+)
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Postgres is not found !");
            e.printStackTrace();
            return;
        }

        CarRepository repository = new CarRepository();
        CarService service = new CarService(repository);

        // Создаём таблицу, если её ещё нет
        repository.createTableIfNotExists();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== Car Rental System ===");
            System.out.println("1. Add a car");
            System.out.println("2. Show all cars");
            System.out.println("3. Rent a car");
            System.out.println("4. Delete a car");
            System.out.println("5. Update a car");
            System.out.println("6. Exit");
            System.out.print("Choose an action: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Brand: ");
                    String brand = scanner.nextLine();
                    System.out.print("Model: ");
                    String model = scanner.nextLine();
                    System.out.print("Rental price per day: ");
                    double price;
                    try {
                        price = Double.parseDouble(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid price format!");
                        break;
                    }
                    Car added = service.addCar(brand, model, price);
                    System.out.println("Car added: " + added);
                    break;

                case "2":
                    service.printAllCars();
                    break;

                case "3":
                    System.out.print("Enter car ID to rent: ");
                    try {
                        Long id = Long.parseLong(scanner.nextLine());
                        String result = service.rentCar(id);
                        System.out.println(result);
                        System.out.println("\nUpdated car list:");
                        service.printAllCars();
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID! Enter a number.");
                    }
                    break;

                case "4":
                    System.out.print("Enter car ID to delete: ");
                    try {
                        Long id = Long.parseLong(scanner.nextLine());
                        String result = service.deleteCar(id);
                        System.out.println(result);
                        System.out.println("\nUpdated car list:");
                        service.printAllCars();
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID! Enter a number.");
                    }
                    break;

                case "5":
                    System.out.print("Enter car ID to update: ");
                    Long id;
                    try {
                        id = Long.parseLong(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID! Enter a number.");
                        break;
                    }

                    Car existing = repository.findById(id);  // Show current values
                    if (existing == null) {
                        System.out.println("Car not found.");
                        break;
                    }

                    System.out.println("Current car: " + existing);
                    System.out.println("Leave field empty (press Enter) if you don't want to change it.");

                    System.out.print("New brand: ");
                    String newBrand = scanner.nextLine().trim();

                    System.out.print("New model: ");
                    String newModel = scanner.nextLine().trim();

                    System.out.print("New rental price (or Enter to skip): ");
                    String priceInput = scanner.nextLine().trim();
                    double newPrice = 0;
                    if (!priceInput.isEmpty()) {
                        try {
                            newPrice = Double.parseDouble(priceInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid price format – price not changed.");
                        }
                    }

                    System.out.print("New status (available/rented or Enter to skip): ");
                    String newStatus = scanner.nextLine().trim();

                    String result = service.updateCar(id, newBrand, newModel, newPrice, newStatus);
                    System.out.println(result);

                    System.out.println("\nUpdated car list:");
                    service.printAllCars();
                    break;

                case "6":
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}