package Main;

import Config.config;
import java.util.*;

public class main {

    private static int safeIntInput(Scanner sc, String message) {
        while (true) {
            System.out.print(message);
            if (sc.hasNextInt()) {
                return sc.nextInt();
            } else {
                System.out.println("⚠️ Invalid input! Please enter a number only.");
                sc.next(); 
            }
        }
    }

    public static void main(String[] args) {
        config con = new config();
        config.connectDB();

        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.println("======================");

            int choice = safeIntInput(sc, "Enter choice: ");

            switch (choice) {
                case 1:  login(con, sc);
                case 2 :register(con, sc);
                case 3: {
                    System.out.println("Exiting program...");
                    System.exit(0);
                }
                default: System.out.println("Invalid choice! Please choose 1-3.");
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }

    
    private static void login(config con, Scanner sc) {
        System.out.print("Enter email: ");
        String email = sc.next();

        System.out.print("Enter password: ");
        String password = sc.next();

        String hashPass = con.hashPassword(password);
        String query = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";

        List<Map<String, Object>> result = con.fetchRecords(query, email, hashPass);

        if (result.isEmpty()) {
            System.out.println("❌ INVALID CREDENTIALS");
            return;
        }

        Map<String, Object> user = result.get(0);
        String status = user.get("u_status").toString();
        String type = user.get("u_type").toString();

        if (status.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Account is Pending, Contact the Admin!");
            return;
        }

        System.out.println("✅ LOGIN SUCCESS!");

        if (type.equalsIgnoreCase("Admin")) {
            System.out.println("👑 WELCOME TO ADMIN DASHBOARD");
            new admin(); 
        } else if (type.equalsIgnoreCase("Foodie")) {
            System.out.println("🍽️ WELCOME TO FOODIE DASHBOARD");
            Foodie foodie = new Foodie();
            foodie.foodieDashboard(status);
        } else {
            System.out.println("Unknown account type: " + type);
        }
    }

    private static void register(config con, Scanner sc) {
        System.out.print("Enter user name: ");
        String name = sc.next();

        System.out.print("Enter user email: ");
        String email = sc.next();


        while (true) {
            String checkQuery = "SELECT * FROM tbl_users WHERE u_email = ?";
            List<Map<String, Object>> result = con.fetchRecords(checkQuery, email);
            if (result.isEmpty()) break;

            System.out.print("⚠️ Email already exists. Enter another Email: ");
            email = sc.next();
        }

        int type;
        do {
            type = safeIntInput(sc, "Enter user type (1 - Admin / 2 - Foodie): ");
            if (type < 1 || type > 2) {
                System.out.println("⚠️ Invalid choice! Please select 1 or 2.");
            }
        } while (type < 1 || type > 2);

        String userType = (type == 1) ? "Admin" : "Foodie";

        System.out.print("Enter password: ");
        String password = sc.next();

        String hashedPassword = con.hashPassword(password);

        String insertSQL = "INSERT INTO tbl_users(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(insertSQL, name, email, userType, "Pending", hashedPassword);

        System.out.println("✅ Registration successful! Wait for admin approval.");
    }
}
