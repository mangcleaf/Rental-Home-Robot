package MenuOptions;
import EntityManager.RentalManager;
import java.util.Scanner;

public class RentalMenu {
    private Scanner scanner;
    private RentalManager rentalManager;

    public RentalMenu(Scanner scanner) {
        this.scanner = scanner;
        this.rentalManager = new RentalManager();
    }

    private void clearConsole(){
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private void pause(){
        System.out.println("");
        System.out.println("Press [ENTER] to go back.");
        scanner.nextLine();
        clearConsole();
    }

    private Integer readInt(String prompt){
        while (true) {
            System.out.print(prompt);

            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid Number!!! Try again");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }


    private void rentRobot() {
        clearConsole();

        System.out.println("Rent Robot");
        System.out.println("");

        int customerID = readInt("Please enter Customer ID: ");
        int robotID = readInt("Please enter Robot Equipment ID: ");

        System.out.print("Please enter Checkout Date (YYYY-MM-DD): ");
        String checkoutDate = scanner.nextLine();

        System.out.print("Please enter Due Date (YYYY-MM-DD): ");
        String dueDate = scanner.nextLine();

        double rentalFees = readDouble("Please enter Rental Fees: ");

        int rentalID = rentalManager.rentRobot(
                customerID, robotID, checkoutDate,
                dueDate, rentalFees);

        if (rentalID != -1) {
            System.out.println("Robot rented successfully!");
            System.out.println("Rental ID: " + rentalID);
        } else {
            System.out.println("Rental unsuccessful.");
        }
    }

    private void returnEquipment() {
        clearConsole();

        System.out.println("Return Equipment");
        System.out.println("");

        int rentalID = readInt("Please enter Rental ID: ");

        System.out.print("Please enter Return Date (YYYY-MM-DD): ");
        String returnDate = scanner.nextLine();

        boolean success = rentalManager.returnEquipment(
                rentalID, returnDate);

        if (success) {
            System.out.println("Equipment returned successfully!");
        } else {
            System.out.println("Equipment return unsuccessful.");
        }
    }

    private void scheduleDelivery() {
        clearConsole();

        System.out.println("Schedule Robot Delivery");
        System.out.println("");

        int customerID = readInt("Please enter Customer ID: ");
        int rentalID = readInt("Please enter Rental ID: ");
        int carID = readInt(
                "Please enter Driverless Car Equipment ID: ");

        System.out.print("Please enter Delivery Date (YYYY-MM-DD): ");
        String deliveryDate = scanner.nextLine();

        int deliveryID = rentalManager.scheduleDelivery(
                customerID, rentalID, carID, deliveryDate);

        if (deliveryID != -1) {
            System.out.println("Delivery scheduled successfully!");
            System.out.println("Delivery ID: " + deliveryID);
        } else {
            System.out.println("Delivery scheduling unsuccessful.");
        }
    }


    private void schedulePickup() {
        clearConsole();

        System.out.println("Schedule Robot Pickup");
        System.out.println("");

        int customerID = readInt("Please enter Customer ID: ");
        int rentalID = readInt("Please enter Rental ID: ");
        int carID = readInt(
                "Please enter Driverless Car Equipment ID: ");

        System.out.print("Please enter Pickup Date (YYYY-MM-DD): ");
        String pickupDate = scanner.nextLine();

        int pickupID = rentalManager.schedulePickup(
                customerID, rentalID, carID, pickupDate);

        if (pickupID != -1) {
            System.out.println("Pickup scheduled successfully!");
            System.out.println("Pickup ID: " + pickupID);
        } else {
            System.out.println("Pickup scheduling unsuccessful.");
        }
    }

    private void printMenu(){
        clearConsole();

        System.out.println("Rental Menu");
        System.out.println("");

        System.out.println("1. Rent Robot");
        System.out.println("2. Return Equipment");
        System.out.println("3. Schedule Robot Delivery");
        System.out.println("4. Schedule Robot Pickup");
        System.out.println("0. Back");

        System.out.println("");
    }

    public void display(){
        while (true) {
            printMenu();
            
            Integer choice = readInt("Please enter your choice: ");

            
            switch (choice) {
                case 1:
                    rentRobot();
                    pause();
                    break;

                case 2:
                    returnEquipment();
                    pause();
                    break;

                case 3:
                    scheduleDelivery();
                    pause();
                    break;

                case 4:
                    schedulePickup();
                    pause();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid selection.");
                    pause();
                    break;
            }

        }
    }
}
