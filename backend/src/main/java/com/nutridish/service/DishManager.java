package com.nutridish.service;

import com.nutridish.model.Dish;
import com.nutridish.ui.ReportBuilder;
import com.nutridish.util.ColorUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manages saving and retrieving dishes.
 */
public class DishManager {
    private List<Dish> saved = new ArrayList<>();

    public void save(Dish dish) {
        // update if exists
        for (int i = 0; i < saved.size(); i++) {
            if (saved.get(i).name.equalsIgnoreCase(dish.name)) {
                saved.set(i, dish);
                System.out.println("  Dish updated: " + ColorUtils.w(dish.name));
                return;
            }
        }
        saved.add(dish);
        System.out.println("  Saved: " + ColorUtils.w(dish.name));
    }

    public Dish get(String name) {
        for (Dish d : saved)
            if (d.name.equalsIgnoreCase(name)) return d;
        return null;
    }

    public Dish getByIndex(int i) {
        return (i >= 1 && i <= saved.size()) ? saved.get(i - 1) : null;
    }

    public boolean delete(int index) {
        if (index < 1 || index > saved.size()) return false;
        String name = saved.remove(index - 1).name;
        System.out.println("  Removed: " + name);
        return true;
    }

    public List<Dish> all() { return saved; }
    public int count()      { return saved.size(); }

    public void list() {
        if (saved.isEmpty()) {
            System.out.println("  No saved dishes yet.");
            return;
        }
        ReportBuilder.line('-', 14);
        System.out.println("  SAVED DISHES");
        ReportBuilder.line('-', 14);
        for (int i = 0; i < saved.size(); i++) {
            System.out.printf("  %s  ", ColorUtils.g(String.format("[%d]", i + 1)));
            ReportBuilder.printQuick(saved.get(i));
        }
        ReportBuilder.line('-', 14);
    }

    public Dish highestCalorie() {
        return saved.stream().max(Comparator.comparingDouble(
            d -> d.totalNutrition().calories())).orElse(null);
    }

    public Dish highestProtein() {
        return saved.stream().max(Comparator.comparingDouble(
            d -> d.totalNutrition().proteins())).orElse(null);
    }
}
