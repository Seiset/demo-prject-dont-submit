package controllers;

import java.util.List;

public class CarService {
    private final CarRepository repository;

    public CarService(CarRepository repository) {
        this.repository = repository;
    }

    public Car addCar(String brand, String model, double rentalPrice) {
        Car car = new Car();
        car.setBrand(brand);
        car.setModel(model);
        car.setRentalPrice(rentalPrice);
        // status уже "available" по умолчанию
        return repository.save(car);
    }

    public void printAllCars() {
        List<Car> cars = repository.findAll();
        if (cars.isEmpty()) {
            System.out.println("there's no cars yet.");
        } else {
            for (Car car : cars) {
                System.out.println(car);
            }
        }
    }

    public String rentCar(Long id) {
        Car car = repository.findById(id);
        if (car == null) {
            return "The car with ID " + id + " not found";
        }
        if ("rented".equals(car.getStatus())) {
            return "The car is already rented.";
        }
        boolean updated = repository.updateStatus(id, "rented");
        if (updated) {
            return "The car " + car.getBrand() + " " + car.getModel() + " is successfully rented.";
        } else {
            return "Failed to update car status";
        }
    }
    public String deleteCar(Long id) {
        Car car = repository.findById(id);
        if (car == null) {
            return "Машина с id " + id + " не найдена.";
        }

        // Optional: prevent deleting rented cars (uncomment if you want this rule)
        // if ("rented".equals(car.getStatus())) {
        //     return "Нельзя удалить арендованную машину (id " + id + "). Сначала верните её.";
        // }

        boolean deleted = repository.deleteById(id);
        if (deleted) {
            return "Car is " + car.getBrand() + " " + car.getModel() + " (id " + id + ") successfully deleted.";
        } else {
            return "unable to delete the car (id " + id + ").";
        }
    }public String updateCar(Long id, String newBrand, String newModel, double newRentalPrice, String newStatus) {
        Car car = repository.findById(id);
        if (car == null) {
            return "Машина с id " + id + " не найдена.";
        }

        // Update only provided fields (skip if empty/null)
        if (newBrand != null && !newBrand.trim().isEmpty()) {
            car.setBrand(newBrand);
        }
        if (newModel != null && !newModel.trim().isEmpty()) {
            car.setModel(newModel);
        }
        if (newRentalPrice > 0) {  // only update if positive value entered
            car.setRentalPrice(newRentalPrice);
        }
        if (newStatus != null && !newStatus.trim().isEmpty() &&
                ( "available".equals(newStatus) || "rented".equals(newStatus) )) {
            car.setStatus(newStatus);
        }

        boolean updated = repository.updateCar(car);
        if (updated) {
            return "Машина (id " + id + ") успешно обновлена:\n" + car;
        } else {
            return "Не удалось обновить машину (id " + id + ").";
        }
    }
}