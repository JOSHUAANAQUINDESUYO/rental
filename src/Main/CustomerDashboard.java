package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CustomerDashboard {

    private config conf;
    private Scanner sc;
    private int customerId;

    public CustomerDashboard(config conf, Scanner sc, int customerId) {
        this.conf = conf;
        this.sc = sc;
        this.customerId = customerId;
    }

    public void showCustomerMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- CUSTOMER DASHBOARD ---");
            System.out.println("1. Rent a Car");
            System.out.println("2. View Available Cars");
            System.out.println("3. Logout");
            System.out.print("Enter Action: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    rentCar();
                    break;
                case 2:
                    viewCars();
                    break;
                case 3:
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void viewCars() {
        String qry = "SELECT c.c_id, c.c_brand, c.c_type, c.c_capacity, c.c_plate, c.c_price, u.u_name " +
                     "FROM tbl_car c JOIN tbl_users u ON c.u_id = u.u_id";
        List<Map<String, Object>> results = conf.fetchRecords(qry);

        if (results.isEmpty()) {
            System.out.println("No cars available for rent.");
        } else {
            // Table Header
            System.out.println("--------------------------------------------------------------------------------------------");
            System.out.printf("| %-5s | %-15s | %-15s | %-8s | %-10s | %-8s | %-15s |\n", 
                              "ID", "Brand", "Type", "Capacity", "Plate", "Price", "Owner");
            System.out.println("--------------------------------------------------------------------------------------------");

            // Table Rows
            for (Map<String, Object> car : results) {
                System.out.printf("| %-5s | %-15s | %-15s | %-8s | %-10s | %-8s | %-15s |\n",
                                  car.get("c_id"),
                                  car.get("c_brand"),
                                  car.get("c_type"),
                                  car.get("c_capacity"),
                                  car.get("c_plate"),
                                  car.get("c_price"),
                                  car.get("u_name"));
            }
            System.out.println("--------------------------------------------------------------------------------------------");
        }
    }

    private void rentCar() {
        viewCars();
        System.out.print("Enter Car ID to Rent: ");
        int carId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Pick-up Date (YYYY-MM-DD): ");
        String pickUp = sc.nextLine();
        System.out.print("Enter Return Date (YYYY-MM-DD): ");
        String returnDate = sc.nextLine();

        String sql = "INSERT INTO tbl_records (c_id, u_id, r_pdate, r_rdate, r_status) VALUES (?, ?, ?, ?, ?)";
        conf.addRecord(sql, carId, customerId, pickUp, returnDate, "Pending");

        System.out.println("Rent request sent successfully.");
    }
}
