package com.nutridish.model;

/**
 * Data model for Nutritional Information.
 */
public record NutritionInfo(
        double calories, double carbs, double proteins,
        double fats, double sugar, double fiber, double sodium
) {
    public NutritionInfo scaleByGrams(double grams) {
        double f = grams / 100.0;
        return new NutritionInfo(calories * f, carbs * f, proteins * f,
                                 fats * f, sugar * f, fiber * f, sodium * f);
    }

    public NutritionInfo add(NutritionInfo o) {
        return new NutritionInfo(
            calories + o.calories(), carbs + o.carbs(), proteins + o.proteins(),
            fats + o.fats(), sugar + o.sugar(), fiber + o.fiber(), sodium + o.sodium()
        );
    }
}
