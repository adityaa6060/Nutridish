package com.nutridish.ui;

import com.nutridish.model.Dish;
import com.nutridish.model.Ingredient;
import com.nutridish.model.NutritionInfo;
import com.nutridish.util.ColorUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to generate and print nutritional reports.
 */
public class ReportBuilder {

    public static void printFull(Dish dish) {
        NutritionInfo total = dish.totalNutrition();
        double wt           = dish.totalWeight();

        line('-', 32);
        System.out.println("  NUTRIDISH - NUTRITIONAL REPORT");
        line('-', 32);

        System.out.printf("  %-10s %s%n",  "Dish    :", capitalise(dish.name));
        System.out.printf("  %-10s %d%n",  "Servings:", dish.servings);
        System.out.printf("  %-10s %.0fg%n","Weight  :", wt);
        System.out.printf("  %-10s %d ingredients%n", "Items   :", dish.ingredients.size());

        // Health badges
        List<String> badges = healthBadges(total);
        if (!badges.isEmpty()) {
            System.out.println();
            System.out.print("  ");
            for (String b : badges) System.out.print(b + "  ");
            System.out.println();
        }

        // Calorie callout
        System.out.println();
        System.out.printf("  %s  %s%n",
            "Total Calories :",
            String.format("%.0f kcal", total.calories()));

        // Ingredient breakdown table
        System.out.println();
        line('-', 22);
        System.out.println("  INGREDIENT BREAKDOWN");
        line('-', 22);
        System.out.printf("  %-20s %7s %8s %8s %8s %8s %8s%n",
            "Ingredient", "Qty(g)", "Cal", "Carbs", "Protein", "Fat", "Sugar");
        line('-', 72);

        for (Ingredient i : dish.ingredients) {
            NutritionInfo a = i.actual();
            System.out.printf("  %-20s %7.0f %8.1f %8.1f %8.1f %8.1f %8.1f%n",
                capitalise(i.name),
                i.grams,
                a.calories(),
                a.carbs(),
                a.proteins(),
                a.fats(),
                a.sugar()
            );
        }
        line('-', 72);
        System.out.printf("  %-20s %7.0f %8.1f %8.1f %8.1f %8.1f %8.1f%n",
            "TOTAL",
            wt,
            total.calories(),
            total.carbs(),
            total.proteins(),
            total.fats(),
            total.sugar()
        );

        // Full macros (plain text, no graph)
        System.out.println();
        System.out.printf("  %-14s %.1f g%n",   "Carbohydrates:", total.carbs());
        System.out.printf("  %-14s %.1f g%n",   "Protein:",       total.proteins());
        System.out.printf("  %-14s %.1f g%n",   "Fat:",           total.fats());
        System.out.printf("  %-14s %.1f g%n",   "Sugar:",         total.sugar());
        System.out.printf("  %-14s %.1f g%n",   "Fiber:",         total.fiber());
        System.out.printf("  %-14s %.1f mg%n",  "Sodium:",        total.sodium());

        // Macro ratio
        double macroSum = total.carbs() + total.proteins() + total.fats();
        if (macroSum > 0) {
            System.out.printf("%n  Macro Ratio  ->  Carbs %.0f%%  Protein %.0f%%  Fat %.0f%%%n",
                (total.carbs()    / macroSum) * 100,
                (total.proteins() / macroSum) * 100,
                (total.fats()     / macroSum) * 100);
        }

        // Per serving
        if (dish.servings > 1) {
            System.out.println();
            line('-', 13);
            System.out.printf("  PER SERVING" + "  (÷ %d)%n", dish.servings);
            line('-', 13);
            NutritionInfo ps = dish.perServing();
            System.out.printf("  %-10s %.0f kcal%n",  "Calories:", ps.calories());
            System.out.printf("  %-10s %.1f g%n",      "Carbs:",    ps.carbs());
            System.out.printf("  %-10s %.1f g%n",      "Protein:",  ps.proteins());
            System.out.printf("  %-10s %.1f g%n",      "Fat:",      ps.fats());
            System.out.printf("  %-10s %.1f g%n",      "Sugar:",    ps.sugar());
            System.out.printf("  %-10s %.1f g%n",      "Fiber:",    ps.fiber());
            System.out.printf("  %-10s %.1f mg%n",     "Sodium:",   ps.sodium());
        }

        line('-', 72);
        System.out.println();
    }

    public static void printQuick(Dish dish) {
        NutritionInfo t = dish.totalNutrition();
        System.out.printf("  %s | %s | %s | %s | %s%n",
            ColorUtils.w(capitalise(dish.name)),
            ColorUtils.o(String.format("%.0f kcal", t.calories())),
            ColorUtils.m(String.format("C:%.1fg",   t.carbs())),
            ColorUtils.g(String.format("P:%.1fg",   t.proteins())),
            ColorUtils.b(String.format("F:%.1fg",   t.fats()))
        );
    }

    public static List<String> healthBadges(NutritionInfo n) {
        List<String> badges = new ArrayList<>();
        if (n.proteins() >= 20)  badges.add(" [HIGH PROTEIN] ");
        if (n.calories() < 300)  badges.add(" [LOW CALORIE] ");
        if (n.fiber() >= 8)      badges.add(" [GOOD FIBER] ");
        if (n.sugar() > 25)      badges.add(" [HIGH SUGAR] ");
        if (n.sodium() > 600)    badges.add(" [HIGH SODIUM] ");
        if (n.calories() > 800)  badges.add(" [HIGH CALORIE] ");
        return badges;
    }

    public static void line(char ch, int len) {
        System.out.println("  " + String.valueOf(ch).repeat(len));
    }

    public static String capitalise(String s) {
        if (s == null || s.isEmpty()) return s;
        String[] words = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty())
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }
}
