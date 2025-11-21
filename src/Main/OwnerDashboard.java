package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class OwnerDashboard {

    private config conf;
    private Scanner sc;
    private int ownerId;

    public OwnerDashboard(config conf, Scanner sc, int ownerId) {
        this.conf = conf;
        this.sc = sc;
        this.ownerId = ownerId;
    }

    public void showOwnerMenu() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- OWNER DASHBOARD ---");
            System.out.println("1. View Rent Requests");
            System.out.println("2. Confirm Payment");
            System.out.println("3. Add Car to Rent");
            System.out.println("4. Edit Car Info");
            System.out.println("5. Delete Car");
            System.out.println("6. Logout");
            System.out.print("Enter Action: ");
            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    viewRentRequests();
                    break;
                case 2:
                    confirmPayments();
                    break;
                case 3:
                    addCar();
                    break;
                case 4:
                    editCar();
                    break;
                case 5:
                    deleteCar();
                    break;
                case 6:
                    System.out.println("Logging out...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void viewRentRequests() {
        String qry = "SELECT r.r_id, u.u_name, u.u_contact, r.r_pdate, r.r_rdate, r.r_status, c.c_brand, c.c_type " +
             "FROM tbl_records r " +
             "JOIN tbl_users u ON r.u_id = u.u_id " +
             "JOIN tbl_car c ON r.c_id = c.c_id " +
             "WHERE c.u_id = ? AND r.r_status = 'Pending'";
        
            List<Map<String, Object>> results = conf.fetchRecords(qry, ownerId);
            
        results.forEach(r -> System.out.println("Request ID: " + r.get("r_id") +
        ", Customer: " + r.get("u_name") +
        ", Contact: " + r.get("u_contact") +
        ", Car: " + r.get("c_brand") + " " + r.get("c_type") +
        ", Pick-up Date: " + r.get("r_pdate") +
        ", Return Date: " + r.get("r_rdate") +
        ", Status: " + r.get("r_status")));


        System.out.print("Enter Request ID to Approve: ");
        int rId = Integer.parseInt(sc.nextLine());
        String sql = "UPDATE tbl_records SET r_status = 'Approved' WHERE r_id = ?";
        conf.updateRecord(sql, rId);
        System.out.println("Rent request approved.");
    }

    private void confirmPayments() {
        String qry = "SELECT r.r_id, u.u_name, u.u_contact, r.r_pdate, r.r_rdate, r.r_status, c.c_brand, c.c_type " +
             "FROM tbl_records r " +
             "JOIN tbl_users u ON r.u_id = u.u_id " +
             "JOIN tbl_car c ON r.c_id = c.c_id " +
             "WHERE c.u_id = ? AND r.r_status = 'Pending'";
        
            List<Map<String, Object>> results = conf.fetchRecords(qry, ownerId);
            
        results.forEach(r -> System.out.println("Request ID: " + r.get("r_id") +
        ", Customer: " + r.get("u_name") +
        ", Contact: " + r.get("u_contact") +
        ", Car: " + r.get("c_brand") + " " + r.get("c_type") +
        ", Pick-up Date: " + r.get("r_pdate") +
        ", Return Date: " + r.get("r_rdate") +
        ", Status: " + r.get("r_status")));

        System.out.print("Enter Request ID to Confirm Payment: ");
        int rId = Integer.parseInt(sc.nextLine());
        String sql = "UPDATE tbl_records SET r_status = 'Paid' WHERE r_id = ?";
        conf.updateRecord(sql, rId);
        System.out.println("Payment confirmed.");
    }

    private void addCar() {
        System.out.print("Enter Car Brand: ");
        String brand = sc.nextLine();
        System.out.print("Enter Car Type/Model: ");
        String type = sc.nextLine();
        System.out.print("Enter Capacity: ");
        int capacity = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Plate Number: ");
        String plate = sc.nextLine();
        System.out.print("Enter Rent Price: ");
        double price = Double.parseDouble(sc.nextLine());

        String sql = "INSERT INTO tbl_car (u_id, c_brand, c_type, c_capacity, c_plate, c_price) VALUES (?, ?, ?, ?, ?, ?)";
        conf.addRecord(sql, ownerId, brand, type, capacity, plate, price);
        System.out.println("Car added successfully.");
    }

    private void editCar() {
        String qry = "SELECT * FROM tbl_car WHERE u_id = ?";
        List<Map<String, Object>> cars = conf.fetchRecords(qry, ownerId);
        if (cars.isEmpty()) {
            System.out.println("No cars to edit.");
            return;
        }

        System.out.printf("%-4s %-12s %-12s %-12s%n", "ID", "Brand", "Type", "Plate");
        for (Map<String, Object> c : cars) {
            System.out.printf("%-4s %-12s %-12s %-12s%n", c.get("c_id"), c.get("c_brand"), c.get("c_type"), c.get("c_plate"));
        }

        System.out.print("Enter Car ID to Edit: ");
        int cId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter new Brand: ");
        String brand = sc.nextLine();
        System.out.print("Enter new Type: ");
        String type = sc.nextLine();
        System.out.print("Enter new Capacity: ");
        int capacity = Integer.parseInt(sc.nextLine());
        System.out.print("Enter new Plate: ");
        String plate = sc.nextLine();
        System.out.print("Enter new Rent Price: ");
        double price = Double.parseDouble(sc.nextLine());

        String sql = "UPDATE tbl_car SET c_brand = ?, c_type = ?, c_capacity = ?, c_plate = ?, c_price = ? WHERE c_id = ?";
        conf.updateRecord(sql, brand, type, capacity, plate, price, cId);
        System.out.println("Car updated successfully.");
    }

    private void deleteCar() {
        String qry = "SELECT * FROM tbl_car WHERE u_id = ?";
        List<Map<String, Object>> cars = conf.fetchRecords(qry, ownerId);
        if (cars.isEmpty()) {
            System.out.println("No cars to delete.");
            return;
        }

        System.out.printf("%-4s %-12s %-12s%n", "ID", "Brand", "Type");
        for (Map<String, Object> c : cars) {
            System.out.printf("%-4s %-12s %-12s%n", c.get("c_id"), c.get("c_brand"), c.get("c_type"));
        }

        System.out.print("Enter Car ID to Delete: ");
        int cId = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM tbl_car WHERE c_id = ?";
        conf.updateRecord(sql, cId);
        System.out.println("Car deleted successfully.");
    }
}
