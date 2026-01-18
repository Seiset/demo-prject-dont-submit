package controllers;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class CarRepository {
    private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "0000";  // ← измени на свой пароль

    // Создание таблицы (выполняется один раз при запуске)
    public void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS cars (
                    id BIGSERIAL PRIMARY KEY,
                    brand VARCHAR(100) NOT NULL,
                    model VARCHAR(100) NOT NULL,
                    rental_price DOUBLE PRECISION NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'available'
                )
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Table is created");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Car save(Car car) {
        String sql = "INSERT INTO cars (brand, model, rental_price, status) VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, car.getBrand());
            pstmt.setString(2, car.getModel());
            pstmt.setDouble(3, car.getRentalPrice());
            pstmt.setString(4, car.getStatus());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                car.setId(rs.getLong("id"));
            }
            return car;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Car car = new Car(
                        rs.getLong("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getDouble("rental_price"),
                        rs.getString("status")
                );
                cars.add(car);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cars;
    }

    public Car findById(Long id) {
        String sql = "SELECT * FROM cars WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Car(
                        rs.getLong("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getDouble("rental_price"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStatus(Long id, String newStatus) {
        String sql = "UPDATE cars SET status = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setLong(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM cars WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;  // true if at least one row was deleted
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean updateCar(Car car) {
        if (car.getId() == null) {
            return false;
        }

        String sql = """
        UPDATE cars 
        SET brand = ?, 
            model = ?, 
            rental_price = ?, 
            status = ? 
        WHERE id = ?
        """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, car.getBrand());
            pstmt.setString(2, car.getModel());
            pstmt.setDouble(3, car.getRentalPrice());
            pstmt.setString(4, car.getStatus());
            pstmt.setLong(5, car.getId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;  // true if update succeeded
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}