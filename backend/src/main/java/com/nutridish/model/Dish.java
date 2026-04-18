package com.nutridish.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Data model for a Dish, composed of multiple Ingredients.
 */
public class Dish {
    public String name;
    public int servings;
    public List<Ingredient> ingredients = new ArrayList<>();

    public Dish(String name, int servings) {
        this.name = name;
        this.servings = Math.max(1, servings);
    }

    public void add(Ingredient i) {
        ingredients.add(i);
    }

    public boolean remove(int index) {
        if (index < 0 || index >= ingredients.size()) return false;
        ingredients.remove(index);
        return true;
    }

    public boolean edit(int index, double newGrams) {
        if (index < 0 || index >= ingredients.size()) return false;
        ingredients.get(index).grams = newGrams;
        return true;
    }

    public NutritionInfo totalNutrition() {
        NutritionInfo t = new NutritionInfo(0, 0, 0, 0, 0, 0, 0);
        for (Ingredient i : ingredients) {
            t = t.add(i.actual());
        }
        return t;
    }

    public NutritionInfo perServing() {
        NutritionInfo t = totalNutrition();
        return t.scaleByGrams(100.0 / servings);
    }

    public double totalWeight() {
        double w = 0;
        for (Ingredient i : ingredients) {
            w += i.grams;
        }
        return w;
    }
}
