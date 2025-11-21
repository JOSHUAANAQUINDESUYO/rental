
package Main;

import Config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class main {

    // Display all users in table format
    public static void viewUsers() {
        String Query = "SELECT * FROM tbl_users";
        config conf = new config();
        List<Map<String, Object>> records = conf.fetchRecords(Query);

        if (records.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        // Print table header
        System.out.printf("%-4s %-15s %-12s %-20s %-20s %-10s %-10s%n",
                "ID", "Name", "Contact", "Email", "Address", "Type", "Status");
        System.out.println("---------------------------------------------------------------------------------------");

        // Print rows
        for (Map<String, Object> row : records) {
            System.out.printf("%-4s %-15s %-12s %-20s %-20s %-10s %-10s%n",
                    row.get("u_id"),
                    row.get("u_name"),
                    row.get("u_contact"),
                    row.get("u_email"),
                    row.get("u_add"),
                    row.get("u_type"),
                    row.get("u_status"));
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config conf = new config();
        conf.connectDB();
        int choice;
        char cont;

        do {
            System.out.println("===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    System.out.print("Enter email: ");
                    String em = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pas = sc.nextLine();

                    // Hash password
                    String hashedPas = config.hashPassword(pas);

                    // Fetch user
                    String qry = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = conf.fetchRecords(qry, em, hashedPas);

                    if (result.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS");
                        break;
                    }

                    Map<String, Object> user = result.get(0);
                    String stat = user.get("u_status").toString();
                    String type = user.get("u_type").toString();
                    int userId = Integer.parseInt(user.get("u_id").toString());

                    if (stat.equals("Pending")) {
                        System.out.println("Account is Pending, Contact the Admin!");
                        break;
                    }

                    System.out.println("LOGIN SUCCESS!");

                    switch (type) {
                        case "Admin":
                            adminMenu(conf);
                            break;
                        case "Owner":
                            OwnerDashboard ownerDash = new OwnerDashboard(conf, sc, userId);
                            ownerDash.showOwnerMenu();
                            break;
                        case "Customer":
                            CustomerDashboard customerDash = new CustomerDashboard(conf, sc, userId);
                            customerDash.showCustomerMenu();
                            break;
                        default:
                            System.out.println("Unknown user type.");
                    }
                    break;

                case 2:
                    registerUser(conf, sc);
                    break;

                case 3:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.nextLine().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }

    // Admin dashboard menu
    private static void adminMenu(config conf) {
        Scanner sc = new Scanner(System.in);
        boolean adminLoggedIn = true;
        while (adminLoggedIn) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Manage Transactions");
            System.out.println("2. Approve Account");
            System.out.println("3. View Users");
            System.out.println("4. Update Users");
            System.out.println("5. Delete Users");
            System.out.println("6. Logout");
            System.out.print("Enter Action: ");
            int action = Integer.parseInt(sc.nextLine());

            switch (action) {
                case 1:
                    manageTransactions(conf);
                    break;
                case 2:
                    viewUsers();
                    System.out.print("Enter ID to Approve: ");
                    int ids = Integer.parseInt(sc.nextLine());
                    String sql = "UPDATE tbl_users SET u_status = 'Approved' WHERE u_id = ?";
                    conf.updateRecord(sql, ids);
                    break;
                case 3:
                    viewUsers();
                    break;
                case 4:
                    System.out.println("Update Users feature here...");
                    break;
                case 5:
                    viewUsers();
                    System.out.print("Enter ID to Delete: ");
                    int delId = Integer.parseInt(sc.nextLine());
                    String deleteSql = "DELETE FROM tbl_users WHERE u_id = ?";
                    conf.updateRecord(deleteSql, delId);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    adminLoggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    // Admin transaction management
    private static void manageTransactions(config conf) {
        Scanner sc = new Scanner(System.in);
        boolean managing = true;

        while (managing) {
            System.out.println("\n--- TRANSACTION MANAGEMENT ---");
            System.out.println("1. View Transactions");
            System.out.println("2. Delete Transaction");
            System.out.println("3. Back");
            System.out.print("Enter Action: ");
            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    String qry = "SELECT r.r_id, u.u_name AS customer, o.u_name AS owner, c.c_brand, c.c_type, r.r_pdate, r.r_rdate, r.r_status " +
             "FROM tbl_records r " +
             "JOIN tbl_users u ON r.u_id = u.u_id " +
             "JOIN tbl_car c ON r.c_id = c.c_id " +
             "JOIN tbl_users o ON c.u_id = o.u_id";
                    conf.viewRecords(qry, new String[]{"ID", "Customer", "Owner", "Car Brand", "Car Type", "Pick-up Date", "Return Date", "Status"},
                       new String[]{"r_id", "customer", "owner", "c_brand", "c_type", "r_pdate", "r_rdate", "r_status"});


                case 2:
                    System.out.print("Enter Transaction ID to Delete: ");
                    int rId = Integer.parseInt(sc.nextLine());
                    String sql = "DELETE FROM tbl_records WHERE r_id = ?";
                    conf.updateRecord(sql, rId);
                    System.out.println("Transaction deleted.");
                    break;
                case 3:
                    managing = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    // User registration
    private static void registerUser(config conf, Scanner sc) {
        System.out.print("Enter user name: ");
        String name = sc.nextLine();
        System.out.print("Enter Contact Number: ");
        int contact = Integer.parseInt(sc.nextLine());
        System.out.print("Enter user email: ");
        String email = sc.nextLine();
        System.out.print("Enter user address: ");
        String address = sc.nextLine();

        // Check if email exists
        while (true) {
            String checkQry = "SELECT * FROM tbl_users WHERE u_email = ?";
            List<Map<String, Object>> res = conf.fetchRecords(checkQry, email);
            if (res.isEmpty()) break;
            System.out.print("Email already exists, Enter another email: ");
            email = sc.nextLine();
        }

        System.out.print("Enter user type (1 - Admin / 2 - Owner / 3 - Customer): ");
        int uType = Integer.parseInt(sc.nextLine());
        String typeStr = uType == 1 ? "Admin" : uType == 2 ? "Owner" : "Customer";

        System.out.print("Enter Password: ");
        String pass = sc.nextLine();
        String hashedPass = config.hashPassword(pass);

        String insertSql = "INSERT INTO tbl_users (u_name, u_contact, u_email, u_add, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?, ?, ?)";
        conf.addRecord(insertSql, name, contact, email, address, typeStr, "Pending", hashedPass);

        System.out.println("Registration successful! Please login.");
    }
}
