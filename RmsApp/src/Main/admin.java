package Main;

import Config.config;
import java.util.Scanner;

public class admin {

    Scanner sc = new Scanner(System.in);
    config con = new config();

    // View Students
    public static void viewStudents() {
        String Query = "SELECT s_id, s_name, sbj_desc, final, "
                     + "CASE WHEN final >= 75 THEN 'Pass' ELSE 'Fail' END AS remarks "
                     + "FROM tbl_grades "
                     + "JOIN tbl_students ON tbl_grades.s_id = tbl_students.s_id "
                     + "JOIN tbl_subjects ON tbl_grades.sbj_id = tbl_subjects.sbj_id";

        String[] votersHeaders = {"SID", "Name", "Subject", "Final", "Remarks"};
        String[] votersColumns = {"s_id", "s_name", "sbj_desc", "final", "remarks"};

        config conf = new config();
        conf.viewRecords(Query, votersHeaders, votersColumns);
    }

    public static void viewUsers() {
        String Query = "SELECT * FROM tbl_users";
        String[] votersHeaders = {"ID", "Name", "Email", "Type", "Status"};
        String[] votersColumns = {"u_id", "u_name", "u_email", "u_type", "u_status"};

        config conf = new config();
        conf.viewRecords(Query, votersHeaders, votersColumns);
    }

    public static void viewSubjects() {
        String Query = "SELECT * FROM tbl_subjects";
        String[] subjHeaders = {"Subject ID", "Code", "Description"};
        String[] subjColumns = {"sbj_id", "sbj_code", "sbj_desc"};

        config conf = new config();
        conf.viewRecords(Query, subjHeaders, subjColumns);
    }

    public admin() {

        while (true) {  // 🔁 MAIN MENU LOOP
            System.out.println("\n==============================");
            System.out.println("   WELCOME TO ADMIN DASHBOARD");
            System.out.println("==============================");
            System.out.println("1. View Users");
            System.out.println("2. Approved Accounts");
            System.out.println("3. User Management");
            System.out.println("4. Exit");
            System.out.print("Enter Action: ");
            int respo = sc.nextInt();

            switch (respo) {
                case 1:
                    viewUsers();
                    break;

                case 2:
                    System.out.println("\n--- PENDING ACCOUNTS ---");
                    String pendingQuery = "SELECT * FROM tbl_users WHERE u_status = 'Pending'";
                    String[] pHeaders = {"ID", "Name", "Email", "Type", "Status"};
                    String[] pColumns = {"u_id", "u_name", "u_email", "u_type", "u_status"};

                    con.viewRecords(pendingQuery, pHeaders, pColumns);

                    System.out.print("Enter User ID to Approve (0 to cancel): ");
                    int approveId = sc.nextInt();

                    if (approveId != 0) {
                        String approveSQL = "UPDATE tbl_users SET u_status = ? WHERE u_id = ?";
                        con.updateRecord(approveSQL, "Approved", approveId);
                        System.out.println("User approved successfully.");
                    }
                    break;

                case 3:
                    while (true) {  // 🔁 USER MANAGEMENT SUBMENU LOOP
                        System.out.println("\n--- USER MANAGEMENT ---");
                        System.out.println("1. Add User");
                        System.out.println("2. View Users");
                        System.out.println("3. Update User");
                        System.out.println("4. Delete User");
                        System.out.println("5. Back to Main Menu");
                        System.out.print("Enter Action: ");
                        int userAction = sc.nextInt();
                        sc.nextLine();

                        if (userAction == 5) break;

                        switch (userAction) {
                            case 1:
                                System.out.println("\n--- Add New User ---");
                                System.out.print("Enter Name: ");
                                String newName = sc.nextLine();
                                System.out.print("Enter Email: ");
                                String newEmail = sc.nextLine();
                                System.out.print("Enter User Type: ");
                                String newType = sc.nextLine();
                                System.out.print("Enter Password: ");
                                String newPass = sc.nextLine();

                                String insertSQL = "INSERT INTO tbl_users(u_name, u_email, u_type, u_pass) VALUES (?, ?, ?, ?)";
                                con.addRecord(insertSQL, newName, newEmail, newType, newPass);
                                System.out.println("User added successfully.");
                                break;

                            case 2:
                                System.out.println("\n--- View All Users ---");
                                String viewSQL = "SELECT * FROM tbl_users";
                                String[] headers = {"ID", "Name", "Email", "Type", "Password"};
                                String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_pass"};
                                con.viewRecords(viewSQL, headers, columns);
                                break;

                            case 3:
                                System.out.println("\n--- Update User ---");
                                System.out.print("Enter User ID to update: ");
                                int updateId = sc.nextInt();
                                sc.nextLine();

                                System.out.print("Enter New Name: ");
                                String updName = sc.nextLine();
                                System.out.print("Enter New Email: ");
                                String updEmail = sc.nextLine();

                                String updateSQL = "UPDATE tbl_users SET u_name = ?, u_email = ? WHERE u_id = ?";
                                con.updateRecord(updateSQL, updName, updEmail, updateId);
                                System.out.println("User updated successfully.");
                                break;

                            case 4:
                                System.out.println("\n--- Delete User ---");
                                System.out.print("Enter User ID to delete: ");
                                int delId = sc.nextInt();
                                sc.nextLine();

                                String deleteSQL = "DELETE FROM tbl_users WHERE u_id = ?";
                                con.deleteRecord(deleteSQL, delId);
                                System.out.println("User deleted successfully.");
                                break;

                            default:
                                System.out.println("Invalid User Management Action.");
                                break;                         
                        }
                    }
                    break;

                case 4:
                    System.out.println("Exiting Admin Dashboard...");
                    System.exit(0);

                default:
                    System.out.println("Invalid Option.");
            }
        }
    }
}
