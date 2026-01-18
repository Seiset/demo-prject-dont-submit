package  controllers;
public class Car {
    private Long id;
    private String brand;
    private String model;
    private double rentalPrice;
    private String status;  // "available" или "rented"

    // Конструкторы
    public Car() {
        this.status = "available";
    }

    public Car(Long id, String brand, String model, double rentalPrice, String status) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.rentalPrice = rentalPrice;
        this.status = status != null ? status : "available";
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public double getRentalPrice() { return rentalPrice; }
    public void setRentalPrice(double rentalPrice) { this.rentalPrice = rentalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Car{" +
                "id=" + id +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", rentalPrice=" + rentalPrice +
                ", status='" + status + '\'' +
                '}';
    }
}