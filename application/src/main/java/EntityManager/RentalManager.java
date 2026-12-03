package EntityManager;

import java.sql.*;
import java.time.LocalDate;
import DataAccess.DatabaseConnection;

public class RentalManager {

    public int rentRobot(int customerID, int robotID,
            String checkoutDate, String dueDate,
            double rentalFees) {

        // Validate dates and rental fees
        try {
            LocalDate checkout = LocalDate.parse(checkoutDate);
            LocalDate due = LocalDate.parse(dueDate);

            if (due.isBefore(checkout)) {
                System.out.println("Invalid due date.");
                return -1;
            }
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return -1;
        }

        if (!Double.isFinite(rentalFees) || rentalFees < 0) {
            System.out.println("Invalid rental fees.");
            return -1;
        }

        Connection conn = DatabaseConnection.conn;

        if (conn == null) {
            System.out.println("No database connection.");
            return -1;
        }

        String robotSQL = "SELECT * FROM Equipment E "
                + "JOIN Robot R ON E.EquipmentID = R.EquipmentID "
                + "WHERE E.EquipmentID = ? "
                + "AND E.Status = 'In Storage'";

        String rentalSQL = "SELECT * FROM Rentals "
                + "WHERE RobotEquipmentID = ? "
                + "AND ReturnDate IS NULL";

        String customerSQL = "SELECT * FROM Customer "
                + "WHERE UserID = ?";

        String idSQL = "SELECT MAX(RentalID) FROM Rentals";

        String insertSQL = "INSERT INTO Rentals "
                + "(RentalID, CheckoutDate, DueDate, ReturnDate, "
                + "RentalFees, CustomerID, RobotEquipmentID) "
                + "VALUES (?, ?, ?, NULL, ?, ?, ?)";

        String updateSQL = "UPDATE Equipment "
                + "SET Status = 'Active' "
                + "WHERE EquipmentID = ? "
                + "AND Status = 'In Storage'";

        int rentalID = 1;

        try {
            conn.setAutoCommit(false);

            // Check robot availability
            try (PreparedStatement stmt =
                    conn.prepareStatement(robotSQL)) {

                stmt.setInt(1, robotID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Robot is unavailable.");
                    }
                }
            }

            // Check for an existing active rental
            try (PreparedStatement stmt =
                    conn.prepareStatement(rentalSQL)) {

                stmt.setInt(1, robotID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Robot is already rented.");
                    }
                }
            }

            // Verify customer exists
            try (PreparedStatement stmt =
                    conn.prepareStatement(customerSQL)) {

                stmt.setInt(1, customerID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Customer does not exist.");
                    }
                }
            }

            // Generate rental ID
            try (PreparedStatement stmt =
                    conn.prepareStatement(idSQL);
                    ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    rentalID = rs.getInt(1) + 1;
                }
            }

            // Insert rental
            try (PreparedStatement stmt =
                    conn.prepareStatement(insertSQL)) {

                stmt.setInt(1, rentalID);
                stmt.setString(2, checkoutDate);
                stmt.setString(3, dueDate);
                stmt.setDouble(4, rentalFees);
                stmt.setInt(5, customerID);
                stmt.setInt(6, robotID);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Rental could not be created.");
                }
            }

            // Update robot status
            try (PreparedStatement stmt =
                    conn.prepareStatement(updateSQL)) {

                stmt.setInt(1, robotID);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Robot status could not be updated.");
                }
            }

            conn.commit();
            return rentalID;

        } catch (SQLException e) {
            System.out.println(e.getMessage());

            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            return -1;

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
    public int scheduleDelivery(int customerID, int rentalID,
            int carID, String deliveryDate) {

        // Validate date format
        try {
            LocalDate.parse(deliveryDate);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return -1;
        }

        Connection conn = DatabaseConnection.conn;

        if (conn == null) {
            System.out.println("No database connection.");
            return -1;
        }

        String rentalSQL = "SELECT * FROM Rentals "
                + "WHERE RentalID = ? "
                + "AND CustomerID = ? "
                + "AND ReturnDate IS NULL "
                + "AND ? BETWEEN CheckoutDate AND DueDate";

        String carSQL = "SELECT * FROM DriverlessCar D "
                + "JOIN Equipment E ON D.EquipmentID = E.EquipmentID "
                + "WHERE D.EquipmentID = ? "
                + "AND E.Status IN ('Active', 'In Storage')";

        String duplicateSQL = "SELECT * FROM DeliveryPickup "
                + "WHERE RentalID = ? "
                + "AND Type = 'Delivery'";

        String conflictSQL = "SELECT * FROM DeliveryPickup "
                + "WHERE CarEquipmentID = ? "
                + "AND Date = ? "
                + "AND Status = 'Pending'";

        String idSQL = "SELECT MAX(DeliveryPickupID) "
                + "FROM DeliveryPickup";

        String insertSQL = "INSERT INTO DeliveryPickup "
                + "(DeliveryPickupID, RentalID, CarEquipmentID, "
                + "Type, Date, Status) "
                + "VALUES (?, ?, ?, 'Delivery', ?, 'Pending')";

        int deliveryID = 1;

        try {
            conn.setAutoCommit(false);

            // Verify rental and customer
            try (PreparedStatement stmt =
                    conn.prepareStatement(rentalSQL)) {

                stmt.setInt(1, rentalID);
                stmt.setInt(2, customerID);
                stmt.setString(3, deliveryDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Invalid rental, customer, or delivery date.");
                    }
                }
            }

            // Verify driverless car
            try (PreparedStatement stmt =
                    conn.prepareStatement(carSQL)) {

                stmt.setInt(1, carID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Driverless car is unavailable.");
                    }
                }
            }

            // Check for duplicate delivery
            try (PreparedStatement stmt =
                    conn.prepareStatement(duplicateSQL)) {

                stmt.setInt(1, rentalID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Delivery already scheduled for this rental.");
                    }
                }
            }

            // Check for conflicting vehicle assignment
            try (PreparedStatement stmt =
                    conn.prepareStatement(conflictSQL)) {

                stmt.setInt(1, carID);
                stmt.setString(2, deliveryDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Car is already scheduled for this date.");
                    }
                }
            }

            // Generate delivery ID
            try (PreparedStatement stmt =
                    conn.prepareStatement(idSQL);
                    ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    deliveryID = rs.getInt(1) + 1;
                }
            }

            // Insert delivery record
            try (PreparedStatement stmt =
                    conn.prepareStatement(insertSQL)) {

                stmt.setInt(1, deliveryID);
                stmt.setInt(2, rentalID);
                stmt.setInt(3, carID);
                stmt.setString(4, deliveryDate);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Delivery could not be scheduled.");
                }
            }

            conn.commit();
            return deliveryID;

        } catch (SQLException e) {
            System.out.println(e.getMessage());

            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            return -1;

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public int schedulePickup(int customerID, int rentalID,
            int carID, String pickupDate) {

        // Validate date format
        try {
            LocalDate.parse(pickupDate);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return -1;
        }

        Connection conn = DatabaseConnection.conn;

        if (conn == null) {
            System.out.println("No database connection.");
            return -1;
        }

        String rentalSQL = "SELECT * FROM Rentals "
                + "WHERE RentalID = ? "
                + "AND CustomerID = ? "
                + "AND ReturnDate IS NULL "
                + "AND ? >= CheckoutDate";

        String carSQL = "SELECT * FROM DriverlessCar D "
                + "JOIN Equipment E ON D.EquipmentID = E.EquipmentID "
                + "WHERE D.EquipmentID = ? "
                + "AND E.Status IN ('Active', 'In Storage')";

        String deliverySQL = "SELECT * FROM DeliveryPickup "
                + "WHERE RentalID = ? "
                + "AND Type = 'Delivery' "
                + "AND Date > ?";

        String duplicateSQL = "SELECT * FROM DeliveryPickup "
                + "WHERE RentalID = ? "
                + "AND Type = 'Pickup'";

        String conflictSQL = "SELECT * FROM DeliveryPickup "
                + "WHERE CarEquipmentID = ? "
                + "AND Date = ? "
                + "AND Status = 'Pending'";

        String idSQL = "SELECT MAX(DeliveryPickupID) "
                + "FROM DeliveryPickup";

        String insertSQL = "INSERT INTO DeliveryPickup "
                + "(DeliveryPickupID, RentalID, CarEquipmentID, "
                + "Type, Date, Status) "
                + "VALUES (?, ?, ?, 'Pickup', ?, 'Pending')";

        int pickupID = 1;

        try {
            conn.setAutoCommit(false);

            // Verify rental and customer
            try (PreparedStatement stmt =
                    conn.prepareStatement(rentalSQL)) {

                stmt.setInt(1, rentalID);
                stmt.setInt(2, customerID);
                stmt.setString(3, pickupDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Invalid rental, customer, or pickup date.");
                    }
                }
            }

            // Verify driverless car
            try (PreparedStatement stmt =
                    conn.prepareStatement(carSQL)) {

                stmt.setInt(1, carID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Driverless car is unavailable.");
                    }
                }
            }

            // Ensure pickup is not before delivery
            try (PreparedStatement stmt =
                    conn.prepareStatement(deliverySQL)) {

                stmt.setInt(1, rentalID);
                stmt.setString(2, pickupDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Pickup cannot occur before delivery.");
                    }
                }
            }

            // Check for duplicate pickup
            try (PreparedStatement stmt =
                    conn.prepareStatement(duplicateSQL)) {

                stmt.setInt(1, rentalID);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Pickup already scheduled for this rental.");
                    }
                }
            }

            // Check for conflicting vehicle assignment
            try (PreparedStatement stmt =
                    conn.prepareStatement(conflictSQL)) {

                stmt.setInt(1, carID);
                stmt.setString(2, pickupDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                                "Car is already scheduled for this date.");
                    }
                }
            }

            // Generate pickup ID
            try (PreparedStatement stmt =
                    conn.prepareStatement(idSQL);
                    ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    pickupID = rs.getInt(1) + 1;
                }
            }

            // Insert pickup record
            try (PreparedStatement stmt =
                    conn.prepareStatement(insertSQL)) {

                stmt.setInt(1, pickupID);
                stmt.setInt(2, rentalID);
                stmt.setInt(3, carID);
                stmt.setString(4, pickupDate);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Pickup could not be scheduled.");
                }
            }

            conn.commit();
            return pickupID;

        } catch (SQLException e) {
            System.out.println(e.getMessage());

            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            return -1;

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public boolean returnEquipment(int rentalID, String returnDate) {

        // Validate date format
        try {
            LocalDate.parse(returnDate);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return false;
        }

        Connection conn = DatabaseConnection.conn;

        if (conn == null) {
            System.out.println("No database connection.");
            return false;
        }

        String rentalSQL = "SELECT RobotEquipmentID FROM Rentals "
                + "WHERE RentalID = ? "
                + "AND ReturnDate IS NULL "
                + "AND ? >= CheckoutDate";

        String returnSQL = "UPDATE Rentals "
                + "SET ReturnDate = ? "
                + "WHERE RentalID = ? "
                + "AND ReturnDate IS NULL "
                + "AND ? >= CheckoutDate";

        String updateSQL = "UPDATE Equipment "
                + "SET Status = 'In Storage' "
                + "WHERE EquipmentID = ? "
                + "AND NOT EXISTS ("
                + "SELECT * FROM Rentals "
                + "WHERE RobotEquipmentID = Equipment.EquipmentID "
                + "AND ReturnDate IS NULL)";

        int robotID;

        try {
            conn.setAutoCommit(false);

            // Verify rental and obtain robot ID
            try (PreparedStatement stmt =
                    conn.prepareStatement(rentalSQL)) {

                stmt.setInt(1, rentalID);
                stmt.setString(2, returnDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Invalid rental, return date, "
                                + "or equipment already returned.");
                    }

                    robotID = rs.getInt("RobotEquipmentID");
                }
            }

            // Record the return date
            try (PreparedStatement stmt =
                    conn.prepareStatement(returnSQL)) {

                stmt.setString(1, returnDate);
                stmt.setInt(2, rentalID);
                stmt.setString(3, returnDate);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Rental could not be updated.");
                }
            }

            // Make robot available again
            try (PreparedStatement stmt =
                    conn.prepareStatement(updateSQL)) {

                stmt.setInt(1, robotID);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException(
                            "Robot status could not be updated.");
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println(e.getMessage());

            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            return false;

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
