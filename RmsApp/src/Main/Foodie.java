package Main;

import Config.config;
import java.util.Scanner;

public class Foodie {

    private final Scanner sc = new Scanner(System.in);
    private final config con = new config();

   
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                int num = sc.nextInt();
                sc.nextLine();
                return num;
            } else {
                System.out.println("❌ Invalid input! Please enter a number.");
                sc.nextLine();
            }
        }
    }

    private boolean askContinue() {
        System.out.println("\nDo you want to continue in this menu?");
        System.out.println("1. Yes");
        System.out.println("2. Back to Main Menu");
        int choice = readInt("Enter choice: ");
        return choice == 1;
    }

    public void foodieDashboard(String userName) {
        int choice;
        do {
            System.out.println("\n===== FOODIE DASHBOARD =====");
            System.out.println("Welcome, " + userName + "!");
            System.out.println("1. Recipes Dashboard");
            System.out.println("2. Ingredients Dashboard");
            System.out.println("3. Instructions Dashboard");
            System.out.println("4. Exit");

            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 : recipeDashboard(userName); break;
                case 2 : ingredientDashboard(); break;
                case 3 : instructionsDashboard(userName); break;
                case 4 : System.out.println("Exiting Foodie Dashboard..."); break;
                default : System.out.println("❌ Invalid choice. Try again."); break;
            }

        } while (choice != 5);
    }

    

    private void recipeDashboard(String userName) {
        boolean continueMenu;
        do {
            System.out.println("\n--- RECIPE DASHBOARD ---");
            System.out.println("1. Add Recipe");
            System.out.println("2. View My Recipes");
            System.out.println("3. Update Recipe");
            System.out.println("4. Delete Recipe");
            System.out.println("5. Back to Main Menu");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 : addRecipe(userName);
                case 2 : viewRecipes(userName);
                case 3 : updateRecipe(userName);
                case 4 : deleteRecipe(userName);
                case 5 : {
                    System.out.println("Returning to Main Menu...");
                    return;
                }
                default : System.out.println("❌ Invalid choice. Try again.");
            }

            continueMenu = askContinue();
        } while (continueMenu);
    }

    private void addRecipe(String userName) {
        boolean continueAdd;
        do {
            System.out.print("Enter Recipe Description: ");
            String desc = sc.nextLine();

            System.out.print("Enter Cooking Time (minutes): ");
            String cookTime = sc.nextLine();

            System.out.print("Enter Number of Servings: ");
            String servings = sc.nextLine();

            String sqlRecipe = "INSERT INTO tbl_recipes (u_name, r_description, r_cookingtime, r_servings) VALUES (?, ?, ?, ?)";
            con.addRecord(sqlRecipe, userName, desc, cookTime, servings);

            int recipeId = con.getLastInsertId();

            
            String sqlIngredients = "SELECT ingredients_id, name FROM tbl_ingredients";
            String[] headers = {"ID", "Name"};
            String[] columns = {"ingredients_id", "name"};
            con.viewRecords(sqlIngredients, headers, columns);

            System.out.println("Enter ingredient IDs for this recipe, separated by commas (e.g., 1,3,5):");
            String[] ingredientIds = sc.nextLine().split(",");

            for (String ingIdStr : ingredientIds) {
                int ingId = Integer.parseInt(ingIdStr.trim());
                String sqlLink = "INSERT INTO tbl_recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?)";
                con.addRecord(sqlLink, recipeId, ingId);
            }

            System.out.println("✅ Recipe added successfully with ingredients!");
            continueAdd = askContinue();
        } while (continueAdd);
    }

    private void viewRecipes(String userName) {
        String sql = "SELECT r_id, r_description, r_cookingtime, r_servings FROM tbl_recipes WHERE u_name=?";
        String[] headers = {"ID", "Description", "Cooking Time", "Servings"};
        String[] columns = {"r_id", "r_description", "r_cookingtime", "r_servings"};
        con.viewRecords(sql, headers, columns, userName);
    }

    private void updateRecipe(String userName) {
        boolean continueUpdate;
        do {
            viewRecipes(userName);
            int id = readInt("Enter Recipe ID to Update (or 0 to cancel): ");
            if (id == 0) return;

            System.out.print("New Description: ");
            String desc = sc.nextLine();
            System.out.print("New Cooking Time: ");
            String time = sc.nextLine();
            System.out.print("New Servings: ");
            String serv = sc.nextLine();

            String sql = "UPDATE tbl_recipes SET r_description=?, r_cookingtime=?, r_servings=? WHERE r_id=? AND u_name=?";
            con.updateRecord(sql, desc, time, serv, id, userName);

            System.out.println("✅ Recipe updated successfully!");
            continueUpdate = askContinue();
        } while (continueUpdate);
    }

    private void deleteRecipe(String userName) {
        boolean continueDelete;
        do {
            viewRecipes(userName);
            int id = readInt("Enter Recipe ID to Delete (or 0 to cancel): ");
            if (id == 0) return;

            String sql = "DELETE FROM tbl_recipes WHERE r_id=? AND u_name=?";
            con.deleteRecord(sql, id, userName);

            System.out.println("✅ Recipe deleted successfully!");
            continueDelete = askContinue();
        } while (continueDelete);
    }

   
    private void ingredientDashboard() {
        boolean continueMenu;
        do {
            System.out.println("\n--- INGREDIENT DASHBOARD ---");
            System.out.println("1. Add Ingredient");
            System.out.println("2. View Ingredients");
            System.out.println("3. Update Ingredient");
            System.out.println("4. Delete Ingredient");
            System.out.println("5. Back to Main Menu");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 : addIngredient();
                case 2 : viewIngredients();
                case 3 : updateIngredient();
                case 4 : deleteIngredient();
                case 5 : {
                    System.out.println("Returning to Main Menu...");
                    return;
                }
                default : System.out.println("❌ Invalid choice. Try again.");
            }

            continueMenu = askContinue();
        } while (continueMenu);
    }

    private void addIngredient() {
        boolean continueAdd;
        do {
            System.out.print("Ingredient Name: ");
            String name = sc.nextLine();
            System.out.print("Quantity: ");
            String qty = sc.nextLine();
            System.out.print("Unit: ");
            String unit = sc.nextLine();

            String sql = "INSERT INTO tbl_ingredients (name, quantity, unit) VALUES (?, ?, ?)";
            con.addRecord(sql, name, qty, unit);

            System.out.println("✅ Ingredient added successfully!");
            continueAdd = askContinue();
        } while (continueAdd);
    }

    private void viewIngredients() {
        String sql = "SELECT ingredients_id, name, quantity, unit FROM tbl_ingredients";
        String[] headers = {"ID", "Name", "Quantity", "Unit"};
        String[] columns = {"ingredients_id", "name", "quantity", "unit"};
        con.viewRecords(sql, headers, columns);
    }

    private void updateIngredient() {
        boolean continueUpdate;
        do {
            viewIngredients();
            int id = readInt("Enter Ingredient ID to Update (or 0 to cancel): ");
            if (id == 0) return;

            System.out.print("New Name: ");
            String name = sc.nextLine();
            System.out.print("New Quantity: ");
            String qty = sc.nextLine();
            System.out.print("New Unit: ");
            String unit = sc.nextLine();

            String sql = "UPDATE tbl_ingredients SET name=?, quantity=?, unit=? WHERE ingredients_id=?";
            con.updateRecord(sql, name, qty, unit, id);

            System.out.println("✅ Ingredient updated successfully!");
            continueUpdate = askContinue();
        } while (continueUpdate);
    }

    private void deleteIngredient() {
        boolean continueDelete;
        do {
            viewIngredients();
            int id = readInt("Enter Ingredient ID to Delete (or 0 to cancel): ");
            if (id == 0) return;

            String sql = "DELETE FROM tbl_ingredients WHERE ingredients_id=?";
            con.deleteRecord(sql, id);

            System.out.println("✅ Ingredient deleted successfully!");
            continueDelete = askContinue();
        } while (continueDelete);
    }


    private void instructionsDashboard(String userName) {
        boolean continueMenu;
        do {
            System.out.println("\n--- INSTRUCTIONS DASHBOARD ---");
            System.out.println("1. Add Instruction");
            System.out.println("2. View Instructions");
            System.out.println("3. Update Instruction");
            System.out.println("4. Delete Instruction");
            System.out.println("5. Back to Main Menu");

            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 : addInstruction(userName); 
                case 2 : viewInstructions(userName); 
                case 3 : updateInstructions(userName);
                case 4 : deleteInstructions(userName);
                case 5 : { return; }
                default : System.out.println("❌ Invalid choice. Try again.");
            }

            continueMenu = askContinue();
        } while (continueMenu);
    }

    private void addInstruction(String userName) {
        viewRecipes(userName);
        int recipeId = readInt("Enter Recipe ID to add instructions: ");

        boolean continueAdd;
        int stepNumber = 1;
        do {
            System.out.print("Step " + stepNumber + " description: ");
            String desc = sc.nextLine();

            String sql = "INSERT INTO tbl_instructions (recipe_id, step_number, description) VALUES (?, ?, ?)";
            con.addRecord(sql, recipeId, stepNumber, desc);

            System.out.println("✅ Instruction added!");
            stepNumber++;
            continueAdd = askContinue();
        } while (continueAdd);
    }

    private void viewInstructions(String userName) {
        System.out.println("\n===== VIEW RECIPE INSTRUCTIONS =====");
        viewRecipes(userName);

        int recipeId = readInt("Enter Recipe ID to view instructions (or 0 to cancel): ");
        if (recipeId == 0) return;

        String sql = "SELECT step_number, description FROM tbl_instructions WHERE recipe_id=? ORDER BY step_number";
        String[] headers = {"Step", "Description"};
        String[] columns = {"step_number", "description"};

        con.viewRecords(sql, headers, columns, recipeId);
        System.out.println("\n✅ End of instructions for this recipe.");
        askContinue();
    }

    private void updateInstructions(String userName) {
        System.out.println("\n===== UPDATE RECIPE INSTRUCTIONS =====");
        viewRecipes(userName);

        int recipeId = readInt("Enter Recipe ID to update instructions (or 0 to cancel): ");
        if (recipeId == 0) return;

        boolean continueUpdate;
        do {
            String sqlView = "SELECT step_number, description FROM tbl_instructions WHERE recipe_id=? ORDER BY step_number";
            String[] headers = {"Step", "Description"};
            String[] columns = {"step_number", "description"};
            con.viewRecords(sqlView, headers, columns, recipeId);

            int stepNumber = readInt("Enter Step Number to update (or 0 to cancel): ");
            if (stepNumber == 0) return;

            System.out.print("Enter new description for step " + stepNumber + ": ");
            String newDesc = sc.nextLine();

            String sqlUpdate = "UPDATE tbl_instructions SET description=? WHERE recipe_id=? AND step_number=?";
            con.updateRecord(sqlUpdate, newDesc, recipeId, stepNumber);

            System.out.println("✅ Step " + stepNumber + " updated successfully!");
            continueUpdate = askContinue();
        } while (continueUpdate);
    }

    private void deleteInstructions(String userName) {
        System.out.println("\n===== DELETE RECIPE INSTRUCTIONS =====");
        viewRecipes(userName);

        int recipeId = readInt("Enter Recipe ID to delete instructions (or 0 to cancel): ");
        if (recipeId == 0) return;

        boolean continueDelete;
        do {
            String sqlView = "SELECT step_number, description FROM tbl_instructions WHERE recipe_id=? ORDER BY step_number";
            String[] headers = {"Step", "Description"};
            String[] columns = {"step_number", "description"};
            con.viewRecords(sqlView, headers, columns, recipeId);

            int stepNumber = readInt("Enter Step Number to delete (or 0 to cancel): ");
            if (stepNumber == 0) return;

            String sqlDelete = "DELETE FROM tbl_instructions WHERE recipe_id=? AND step_number=?";
            con.deleteRecord(sqlDelete, recipeId, stepNumber);

            System.out.println("✅ Step " + stepNumber + " deleted successfully!");
            continueDelete = askContinue();
        } while (continueDelete);
    }
}
