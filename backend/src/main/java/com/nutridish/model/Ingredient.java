package com.nutridish.model;

/**
 * Data model for an Ingredient.
 */
public class Ingredient {
    public String name;
    public double grams;
    public NutritionInfo per100g;

    public Ingredient(String name, double grams, NutritionInfo per100g) {
        this.name = name;
        this.grams = grams;
        this.per100g = per100g;
    }

    public NutritionInfo actual() {
        return per100g.scaleByGrams(grams);
    }
}
