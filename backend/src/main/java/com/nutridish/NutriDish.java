package com.nutridish;

import java.util.List;
import java.util.Scanner;

import com.nutridish.data.IngredientDatabase;
import com.nutridish.model.Dish;
import com.nutridish.model.Ingredient;
import com.nutridish.model.NutritionInfo;
import com.nutridish.service.DishManager;
import com.nutridish.ui.ReportBuilder;
import com.nutridish.util.ColorUtils;

/**
 * Main application entry point.
 */
public class NutriDish {

    static Scanner     sc      = new Scanner(System.in);
    static DishManager manager = new DishManager();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("  > Enter choice: ");
            switch (choice) {
                case 1: createDish();        break;
                case 2: viewSaved();         break;
                case 3: browseDatabase();    break;
                case 4: addCustom();         break;
                case 0:
                    System.out.println("\n  Thank you for using NutriDish! Stay healthy!\n");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
        sc.close();
    }

    // -- CREATE DISH ---------------------------------------------
    static void createDish() {
        System.out.println();
        ReportBuilder.line('-', 15);
        System.out.println(ColorUtils.bold("  CREATE A DISH"));
        ReportBuilder.line('-', 15);

        System.out.print("  Dish name: ");
        String dishName = sc.nextLine().trim();
        if (dishName.isEmpty()) { System.out.println("  Name cannot be empty."); return; }

        int servings = readInt("  Servings (default 1): ");
        if (servings < 1) servings = 1;

        Dish dish = new Dish(dishName, servings);

        System.out.println("\n  Commands: 'done' to finish  |  'edit' to modify an ingredient");
        System.out.println("            'remove' to delete  |  'list' to see current dish\n");

        while (true) {
            System.out.print("  > Ingredient (or command): ");
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("done"))    break;
            if (input.equals("list"))  { printCurrentList(dish); continue; }
            if (input.equals("edit"))  { editIngredient(dish);   continue; }
            if (input.equals("remove")){ removeIngredient(dish); continue; }
            if (input.isEmpty())        continue;

            // Smart search
            List<String> matches = IngredientDatabase.search(input);

            NutritionInfo nutrition;
            String finalName;

            if (matches.isEmpty()) {
                System.out.println(ColorUtils.r("  [NOT FOUND] \"" + input + "\""));
                System.out.print("  Add it manually? (y/n): ");
                if (!sc.nextLine().trim().equalsIgnoreCase("y")) continue;
                finalName = input;
                nutrition = promptNutrition(input);
                IngredientDatabase.addCustom(finalName, nutrition);
                System.out.println(ColorUtils.g("  [ADDED] \"" + finalName + "\" saved to database."));
            } else if (matches.size() == 1 || matches.get(0).equals(input)) {
                finalName = matches.get(0);
                nutrition = IngredientDatabase.get(finalName);
                System.out.println("  Found: " + ColorUtils.w(ReportBuilder.capitalise(finalName))
                    + ColorUtils.f(String.format("  (%.0f kcal/100g)", nutrition.calories())));
            } else {
                // Show suggestions
                System.out.println("  Did you mean:");
                int show = Math.min(matches.size(), 8);
                for (int i = 0; i < show; i++) {
                    NutritionInfo ni = IngredientDatabase.get(matches.get(i));
                    System.out.printf("  %s  %-24s %s%n",
                        ColorUtils.g(String.format("[%d]", i + 1)),
                        ReportBuilder.capitalise(matches.get(i)),
                        ColorUtils.o(String.format("%.0f kcal/100g", ni.calories())));
                }
                int pick = readInt("  Pick number (0 to cancel): ");
                if (pick < 1 || pick > show) continue;
                finalName = matches.get(pick - 1);
                nutrition = IngredientDatabase.get(finalName);
            }

            double grams = readDouble("  Weight in grams: ");
            if (grams <= 0) { System.out.println("  Must be > 0."); continue; }

            // Show preview before adding
            NutritionInfo preview = nutrition.scaleByGrams(grams);
            System.out.printf("  %s  %s | %s | %s | %s | %s%n",
                "Preview:",
                ColorUtils.o(String.format("%.1f kcal", preview.calories())),
                ColorUtils.m(String.format("Carbs %.1fg",   preview.carbs())),
                ColorUtils.g(String.format("Protein %.1fg", preview.proteins())),
                ColorUtils.b(String.format("Fat %.1fg",     preview.fats())),
                ColorUtils.y(String.format("Sugar %.1fg",   preview.sugar())));

            dish.add(new Ingredient(finalName, grams, nutrition));
            System.out.println("  Added: " + ReportBuilder.capitalise(finalName)
                + ColorUtils.f(String.format("  (%.0fg)", grams)));

            // Running total
            NutritionInfo running = dish.totalNutrition();
            System.out.printf("  %s  %s  %s%n",
                "Running total →",
                ColorUtils.o(String.format("%.0f kcal", running.calories())),
                ColorUtils.f(String.format("| %d ingredient%s | %.0fg",
                    dish.ingredients.size(),
                    dish.ingredients.size() == 1 ? "" : "s",
                    dish.totalWeight())));
            System.out.println();
        }

        if (dish.ingredients.isEmpty()) {
            System.out.println("  No ingredients added. Dish not saved.");
            return;
        }

        ReportBuilder.printFull(dish);

        System.out.print("  Save this dish? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) manager.save(dish);
    }

    static void printCurrentList(Dish dish) {
        if (dish.ingredients.isEmpty()) {
            System.out.println("  No ingredients yet."); return;
        }
        ReportBuilder.line('-', 22);
        System.out.println("  Current Ingredients:");
        for (int i = 0; i < dish.ingredients.size(); i++) {
            Ingredient ing = dish.ingredients.get(i);
            NutritionInfo a = ing.actual();
            System.out.printf("  %s  %-22s %s %s%n",
                ColorUtils.g(String.format("[%d]", i + 1)),
                ReportBuilder.capitalise(ing.name),
                ColorUtils.f(String.format("%.0fg", ing.grams)),
                ColorUtils.o(String.format("→ %.0f kcal", a.calories())));
        }
        NutritionInfo rt = dish.totalNutrition();
        ReportBuilder.line('-', 22);
        System.out.printf("  %s  %s  %s%n",
            "TOTAL",
            ColorUtils.o(String.format("%.0f kcal", rt.calories())),
            ColorUtils.f(String.format("(%.0fg)", dish.totalWeight())));
    }

    static void editIngredient(Dish dish) {
        if (dish.ingredients.isEmpty()) {
            System.out.println("  No ingredients to edit."); return;
        }
        printCurrentList(dish);
        int idx = readInt("  Enter number to edit (0 to cancel): ");
        if (idx < 1 || idx > dish.ingredients.size()) return;
        Ingredient ing = dish.ingredients.get(idx - 1);
        System.out.printf("  Editing: %s  (current: %.0fg)%n",
            ColorUtils.w(ReportBuilder.capitalise(ing.name)), ing.grams);
        double newGrams = readDouble("  New weight in grams: ");
        if (newGrams <= 0) { System.out.println("  Must be > 0."); return; }
        dish.edit(idx - 1, newGrams);
        System.out.println("  Updated: " + ReportBuilder.capitalise(ing.name)
            + ColorUtils.f(String.format(" → %.0fg", newGrams)));
    }

    static void removeIngredient(Dish dish) {
        if (dish.ingredients.isEmpty()) {
            System.out.println("  No ingredients to remove."); return;
        }
        printCurrentList(dish);
        int idx = readInt("  Enter number to remove (0 to cancel): ");
        if (idx < 1 || idx > dish.ingredients.size()) return;
        String name = dish.ingredients.get(idx - 1).name;
        dish.remove(idx - 1);
        System.out.println("  Removed: " + ReportBuilder.capitalise(name));
    }

    // -- VIEW SAVED ----------------------------------------------
    static void viewSaved() {
        if (manager.count() == 0) {
            System.out.println("\n  No saved dishes yet."); return;
        }
        manager.list();
        int idx = readInt("  > Enter number to view (0 to cancel): ");
        Dish dish = manager.getByIndex(idx);
        if (dish == null) return;
        ReportBuilder.printFull(dish);

        System.out.print("  Delete this dish? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) manager.delete(idx);
    }

    // -- TOP DISHES ----------------------------------------------
    static void topDishes() {
        System.out.println();
        ReportBuilder.line('-', 12);
        System.out.println("  TOP DISHES");
        ReportBuilder.line('-', 12);
        Dish hc = manager.highestCalorie();
        Dish hp = manager.highestProtein();
        if (hc == null) { System.out.println("  No saved dishes yet."); return; }
        System.out.printf("  %s  %s %s%n",
            "Highest Calorie:",
            ColorUtils.w(ReportBuilder.capitalise(hc.name)),
            ColorUtils.o(String.format("(%.0f kcal)", hc.totalNutrition().calories())));
        System.out.printf("  %s  %s %s%n",
            "Highest Protein:",
            ColorUtils.w(ReportBuilder.capitalise(hp.name)),
            ColorUtils.g(String.format("(%.1fg protein)", hp.totalNutrition().proteins())));
        ReportBuilder.line('-', 12);
    }

    // -- BROWSE DATABASE -----------------------------------------
    static void browseDatabase() {
        System.out.println();
        ReportBuilder.line('-', 21);
        System.out.printf("  INGREDIENT DATABASE" + "  (%d items)%n",
            IngredientDatabase.size());
        ReportBuilder.line('-', 21);

        System.out.print("  Search (or Enter to show all): ");
        String q = sc.nextLine().trim();
        List<String> names = q.isEmpty()
            ? IngredientDatabase.allSorted()
            : IngredientDatabase.search(q);

        if (names.isEmpty()) {
            System.out.println(ColorUtils.r("  No results for \"" + q + "\"")); return;
        }

        int col = 0;
        for (String name : names) {
            NutritionInfo n = IngredientDatabase.get(name);
            String tag = IngredientDatabase.custom.contains(name) ? " *" : "";
            System.out.printf("  %-24s%s %s",
                ReportBuilder.capitalise(name) + tag,
                ColorUtils.o(String.format("%4.0f", n.calories())),
                "kcal");
            if (++col % 2 == 0) System.out.println();
            else System.out.printf("  %s", "");
        }
        if (col % 2 != 0) System.out.println();
        ReportBuilder.line('-', 21);
        System.out.println("  * = custom ingredient");
    }

    // -- ADD CUSTOM ----------------------------------------------
    static void addCustom() {
        System.out.println();
        ReportBuilder.line('-', 23);
        System.out.println("  ADD CUSTOM INGREDIENT");
        ReportBuilder.line('-', 23);
        System.out.print("  Ingredient name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) return;
        if (IngredientDatabase.has(name)) {
            System.out.println(ColorUtils.r("  \"" + name + "\" already exists."));
            return;
        }
        NutritionInfo info = promptNutrition(name);
        IngredientDatabase.addCustom(name, info);
        System.out.println(ColorUtils.g("   \"" + name + "\" added to database!"));
    }

    static NutritionInfo promptNutrition(String name) {
        System.out.println("  Enter values per 100g for: " + ColorUtils.w(name));
        double cal    = readDouble("    Calories (kcal) : ");
        double carbs  = readDouble("    Carbs (g)       : ");
        double prot   = readDouble("    Protein (g)     : ");
        double fat    = readDouble("    Fat (g)         : ");
        double sugar  = readDouble("    Sugar (g)       : ");
        double fiber  = readDouble("    Fiber (g)       : ");
        double sodium = readDouble("    Sodium (mg)     : ");
        return new NutritionInfo(cal, carbs, prot, fat, sugar, fiber, sodium);
    }

    // -- HELPERS -------------------------------------------------
    static int readInt(String prompt) {
        System.out.print(prompt);
        try { return (int) Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    static double readDouble(String prompt) {
        System.out.print(prompt);
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }

    static void printBanner() {
        System.out.println();
        System.out.println("  --------------------------------------------------");
        System.out.println("    NUTRIDISH  -  Know What You Eat");
        System.out.println("    Java Nutritional Analysis  |  150+ Ingredients");
        System.out.println("  --------------------------------------------------");
        System.out.println();
    }

    static void printMenu() {
        System.out.println();
        ReportBuilder.line('-', 11);
        System.out.println("  MAIN MENU");
        ReportBuilder.line('-', 11);
        System.out.println("  [1]  Create & Analyze New Dish");
        System.out.println("  [2]  View All Saved Dishes / Delete");
        System.out.println("  [3]  Browse Ingredient Database");
        System.out.println("  [4]  Add Custom Ingredient");
        System.out.println("  [0]  Exit");
        ReportBuilder.line('-', 36);
    }
}
