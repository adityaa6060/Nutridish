import java.util.*;

// ===============================================================
//  ANSI COLOR CONSTANTS
// ===============================================================
class C {
    static final String RESET   = "";
    static final String BOLD    = "";
    static final String DIM     = "";
    static final String GREEN   = "";
    static final String LGREEN  = "";
    static final String ORANGE  = "";
    static final String BLUE    = "";
    static final String YELLOW  = "";
    static final String PURPLE  = "";
    static final String RED     = "";
    static final String MUTED   = "";
    static final String FAINT   = "";
    static final String WHITE   = "";
    static final String BG_CARD = "";
    static final String BG_DARK = "";

    static String g(String s)   { return s; }
    static String o(String s)   { return s; }
    static String b(String s)   { return s; }
    static String y(String s)   { return s; }
    static String p(String s)   { return s; }
    static String r(String s)   { return s; }
    static String m(String s)   { return s; }
    static String f(String s)   { return s; }
    static String w(String s)   { return s; }
    static String bold(String s){ return s; }
}

// ===============================================================
//  NUTRITION INFO
// ===============================================================
class NutritionInfo {
    double calories, carbs, proteins, fats, sugar, fiber, sodium;

    NutritionInfo(double cal, double carbs, double prot,
                  double fats, double sugar, double fiber, double sodium) {
        this.calories  = cal;
        this.carbs     = carbs;
        this.proteins  = prot;
        this.fats      = fats;
        this.sugar     = sugar;
        this.fiber     = fiber;
        this.sodium    = sodium;
    }

    NutritionInfo scaleByGrams(double grams) {
        double f = grams / 100.0;
        return new NutritionInfo(calories*f, carbs*f, proteins*f,
                                 fats*f, sugar*f, fiber*f, sodium*f);
    }

    NutritionInfo add(NutritionInfo o) {
        return new NutritionInfo(
            calories + o.calories, carbs + o.carbs, proteins + o.proteins,
            fats + o.fats, sugar + o.sugar, fiber + o.fiber, sodium + o.sodium
        );
    }
}

// ===============================================================
//  INGREDIENT
// ===============================================================
class Ingredient {
    String        name;
    double        grams;
    NutritionInfo per100g;

    Ingredient(String name, double grams, NutritionInfo per100g) {
        this.name   = name;
        this.grams  = grams;
        this.per100g = per100g;
    }

    NutritionInfo actual() { return per100g.scaleByGrams(grams); }
}

// ===============================================================
//  DISH
// ===============================================================
class Dish {
    String           name;
    int              servings;
    List<Ingredient> ingredients = new ArrayList<>();

    Dish(String name, int servings) {
        this.name     = name;
        this.servings = Math.max(1, servings);
    }

    void add(Ingredient i) { ingredients.add(i); }

    boolean remove(int index) {
        if (index < 0 || index >= ingredients.size()) return false;
        ingredients.remove(index);
        return true;
    }

    boolean edit(int index, double newGrams) {
        if (index < 0 || index >= ingredients.size()) return false;
        ingredients.get(index).grams = newGrams;
        return true;
    }

    NutritionInfo totalNutrition() {
        NutritionInfo t = new NutritionInfo(0,0,0,0,0,0,0);
        for (Ingredient i : ingredients) t = t.add(i.actual());
        return t;
    }

    NutritionInfo perServing() {
        NutritionInfo t = totalNutrition();
        return t.scaleByGrams(100.0 / servings);
    }

    double totalWeight() {
        double w = 0;
        for (Ingredient i : ingredients) w += i.grams;
        return w;
    }
}

// ===============================================================
//  INGREDIENT DATABASE  (matches website — 150+ ingredients)
// ===============================================================
class IngredientDatabase {
    private static final LinkedHashMap<String, NutritionInfo> db = new LinkedHashMap<>();
    static final Set<String> custom = new LinkedHashSet<>();

    static {
        // Grains
        add("rice",               130, 28.0,  2.7,  0.3,  0.0,  0.4,    1.0);
        add("brown rice",         112, 23.5,  2.6,  0.9,  0.4,  1.8,    5.0);
        add("basmati rice",       121, 25.2,  3.5,  0.4,  0.0,  0.2,    1.0);
        add("pasta",              158, 31.0,  5.8,  0.9,  0.6,  1.8,    1.0);
        add("whole wheat pasta",  124, 26.5,  5.3,  0.5,  0.8,  3.9,    3.0);
        add("bread",              265, 49.0,  9.0,  3.2,  5.0,  2.7,  480.0);
        add("whole wheat bread",  247, 41.0, 13.0,  3.4,  5.6,  7.0,  400.0);
        add("white bread",        267, 50.0,  8.9,  3.2,  5.6,  2.3,  490.0);
        add("oats",               389, 66.0, 17.0,  7.0,  1.0, 11.0,    2.0);
        add("flour",              364, 76.0, 10.0,  1.0,  0.3,  2.7,    2.0);
        add("whole wheat flour",  340, 72.0, 13.0,  2.5,  0.4, 10.7,    2.0);
        add("noodles",            138, 25.0,  4.5,  2.1,  0.4,  1.0,    5.0);
        add("cornstarch",         381, 91.3,  0.3,  0.1,  0.0,  0.9,    9.0);
        add("quinoa",             120, 21.3,  4.4,  1.9,  0.9,  2.8,    7.0);
        add("bulgur",              83, 18.6,  3.1,  0.2,  0.1,  4.5,    5.0);
        add("couscous",           112, 23.2,  3.8,  0.2,  0.1,  1.4,    5.0);
        add("barley",             123, 28.2,  2.3,  0.4,  0.3,  3.8,    3.0);
        add("semolina",           360, 73.0, 13.0,  1.0,  0.9,  3.9,    1.0);
        add("poha",               333, 77.0,  6.8,  0.5,  0.0,  1.4,   16.0);
        add("idli",                58, 11.4,  2.0,  0.3,  0.0,  0.5,  142.0);
        add("dosa",               168, 27.3,  3.6,  3.7,  0.5,  1.2,  183.0);
        add("chapati",            297, 52.0,  9.5,  5.0,  0.0,  4.3,  320.0);
        add("naan",               310, 56.0,  9.0,  5.0,  1.5,  2.0,  480.0);
        add("paratha",            326, 47.0,  8.5, 12.0,  0.5,  2.8,  350.0);
        add("pita bread",         275, 55.7,  9.1,  1.2,  0.8,  2.2,  536.0);
        add("tortilla",           218, 38.0,  6.0,  4.8,  2.0,  2.5,  400.0);
        add("cornflakes",         357, 84.0,  7.5,  0.4, 10.0,  2.0,  580.0);
        add("muesli",             363, 66.0,  9.6,  6.0, 22.0,  6.0,  180.0);
        // Proteins
        add("chicken breast",     165,  0.0, 31.0,  3.6,  0.0,  0.0,   74.0);
        add("chicken",            165,  0.0, 31.0,  3.6,  0.0,  0.0,   74.0);
        add("chicken thigh",      209,  0.0, 26.0, 10.9,  0.0,  0.0,   88.0);
        add("chicken wings",      203,  0.0, 30.5,  8.1,  0.0,  0.0,   77.0);
        add("beef",               250,  0.0, 26.0, 16.0,  0.0,  0.0,   72.0);
        add("ground beef",        254,  0.0, 17.2, 20.0,  0.0,  0.0,   75.0);
        add("mutton",             294,  0.0, 25.0, 21.0,  0.0,  0.0,   72.0);
        add("lamb",               282,  0.0, 25.0, 20.0,  0.0,  0.0,   75.0);
        add("pork",               242,  0.0, 27.0, 14.0,  0.0,  0.0,   62.0);
        add("bacon",              541,  1.4, 37.0, 42.0,  0.0,  0.0, 1717.0);
        add("sausage",            301,  2.5, 12.0, 27.0,  0.7,  0.0,  820.0);
        add("fish",               206,  0.0, 22.0, 12.0,  0.0,  0.0,   59.0);
        add("salmon",             208,  0.0, 20.0, 13.0,  0.0,  0.0,   59.0);
        add("tuna",               132,  0.0, 28.0,  1.0,  0.0,  0.0,   37.0);
        add("shrimp",              99,  0.9, 24.0,  0.3,  0.0,  0.0,  111.0);
        add("crab",                97,  0.0, 19.5,  1.8,  0.0,  0.0,  293.0);
        add("sardines",           208,  0.0, 25.0, 11.0,  0.0,  0.0,  505.0);
        add("cod",                 82,  0.0, 18.0,  0.7,  0.0,  0.0,   54.0);
        add("egg",                155,  1.1, 13.0, 11.0,  1.1,  0.0,  124.0);
        add("egg white",           52,  0.7, 11.0,  0.2,  0.7,  0.0,  166.0);
        add("tofu",                76,  1.9,  8.0,  4.8,  0.5,  0.3,    7.0);
        add("tempeh",             193,  9.4, 19.0, 10.8,  0.0,  0.0,    9.0);
        add("whey protein",       370,  6.0, 80.0,  4.0,  3.0,  0.0,  130.0);
        // Dairy
        add("milk",                61,  4.8,  3.2,  3.3,  5.1,  0.0,   43.0);
        add("skim milk",           34,  5.0,  3.4,  0.1,  5.0,  0.0,   44.0);
        add("cheese",             402,  1.3, 25.0, 33.0,  0.5,  0.0,  621.0);
        add("cheddar cheese",     403,  1.3, 25.0, 33.0,  0.5,  0.0,  621.0);
        add("mozzarella",         280,  2.2, 28.0, 17.0,  1.0,  0.0,  627.0);
        add("butter",             717,  0.1,  0.9, 81.0,  0.1,  0.0,   11.0);
        add("cream",              340,  2.8,  2.1, 36.0,  3.0,  0.0,   35.0);
        add("sour cream",         198,  4.3,  2.4, 19.4,  4.3,  0.0,   53.0);
        add("yogurt",              59,  3.6,  3.5,  3.3,  3.2,  0.0,   36.0);
        add("greek yogurt",        97,  3.6, 10.0,  5.0,  3.2,  0.0,   36.0);
        add("paneer",             265,  3.6, 18.0, 20.0,  3.3,  0.0,   32.0);
        add("ghee",               900,  0.0,  0.0,100.0,  0.0,  0.0,    0.0);
        add("condensed milk",     321, 54.0,  7.9,  8.7, 54.0,  0.0,  127.0);
        add("cottage cheese",      98,  3.4, 11.1,  4.3,  2.7,  0.0,  364.0);
        // Vegetables
        add("potato",              77, 17.0,  2.0,  0.1,  0.8,  2.2,    6.0);
        add("sweet potato",        86, 20.1,  1.6,  0.1,  4.2,  3.0,   55.0);
        add("onion",               40,  9.3,  1.1,  0.1,  4.2,  1.7,    4.0);
        add("tomato",              18,  3.9,  0.9,  0.2,  2.6,  1.2,    5.0);
        add("garlic",             149, 33.0,  6.4,  0.5,  1.0,  2.1,   17.0);
        add("ginger",              80, 18.0,  1.8,  0.8,  1.7,  2.0,   13.0);
        add("carrot",              41,  9.6,  0.9,  0.2,  4.7,  2.8,   69.0);
        add("spinach",             23,  3.6,  2.9,  0.4,  0.4,  2.2,   79.0);
        add("broccoli",            34,  6.6,  2.8,  0.4,  1.7,  2.6,   33.0);
        add("cauliflower",         25,  5.0,  1.9,  0.3,  1.9,  2.0,   30.0);
        add("cabbage",             25,  5.8,  1.3,  0.1,  3.2,  2.5,   18.0);
        add("capsicum",            31,  6.0,  1.0,  0.3,  4.2,  2.1,    4.0);
        add("mushroom",            22,  3.3,  3.1,  0.3,  2.0,  1.0,    5.0);
        add("peas",                81, 14.0,  5.4,  0.4,  5.7,  5.1,    5.0);
        add("cucumber",            15,  3.6,  0.7,  0.1,  1.7,  0.5,    2.0);
        add("corn",                86, 19.0,  3.2,  1.2,  3.2,  2.7,   15.0);
        add("eggplant",            25,  5.9,  1.0,  0.2,  3.5,  3.0,    2.0);
        add("zucchini",            17,  3.1,  1.2,  0.3,  2.5,  1.0,    8.0);
        add("celery",              16,  3.0,  0.7,  0.2,  1.3,  1.6,   80.0);
        add("beetroot",            43,  9.6,  1.6,  0.2,  6.8,  2.8,   78.0);
        add("lettuce",             15,  2.9,  1.4,  0.2,  1.9,  1.3,   28.0);
        add("kale",                49,  8.8,  4.3,  0.9,  2.3,  3.6,   38.0);
        add("asparagus",           20,  3.9,  2.2,  0.1,  1.9,  2.1,    2.0);
        add("green beans",         31,  7.1,  1.8,  0.1,  3.3,  3.4,    6.0);
        add("okra",                33,  7.5,  1.9,  0.2,  1.5,  3.2,    7.0);
        add("bitter gourd",        17,  3.7,  1.0,  0.2,  0.0,  2.8,    5.0);
        add("bottle gourd",        14,  3.4,  0.2,  0.0,  0.0,  0.5,    2.0);
        add("drumstick",           37,  8.5,  2.1,  0.2,  0.0,  3.2,   42.0);
        add("spring onion",        32,  7.3,  1.8,  0.2,  2.3,  2.6,   16.0);
        add("turnip",              28,  6.4,  0.9,  0.1,  3.8,  1.8,   67.0);
        add("radish",              16,  3.4,  0.7,  0.1,  1.9,  1.6,   39.0);
        // Legumes
        add("lentils",            116, 20.0,  9.0,  0.4,  1.8,  7.9,    2.0);
        add("red lentils",        116, 20.0,  9.0,  0.5,  2.0,  8.0,    5.0);
        add("chickpeas",          164, 27.0,  9.0,  2.6,  4.8,  7.6,   24.0);
        add("kidney beans",       127, 22.8,  8.7,  0.5,  0.3,  6.4,    2.0);
        add("black beans",        132, 23.7,  8.9,  0.5,  0.3,  8.7,    1.0);
        add("soybean",            173,  9.9, 17.0,  9.0,  0.0,  6.0,    2.0);
        add("mung beans",         347, 63.0, 24.0,  1.2,  6.6, 16.3,   15.0);
        add("dal",                343, 60.0, 22.0,  1.6,  2.5, 15.0,   30.0);
        add("rajma",              127, 22.8,  8.7,  0.5,  0.3,  6.4,    2.0);
        add("chana dal",          372, 60.0, 22.0,  5.0,  2.5, 18.0,   30.0);
        add("moong dal",          347, 63.0, 24.0,  1.2,  6.6, 16.3,   15.0);
        // Oils
        add("olive oil",          884,  0.0,  0.0,100.0,  0.0,  0.0,    2.0);
        add("vegetable oil",      884,  0.0,  0.0,100.0,  0.0,  0.0,    0.0);
        add("coconut oil",        862,  0.0,  0.0, 98.0,  0.0,  0.0,    0.0);
        add("mustard oil",        884,  0.0,  0.0,100.0,  0.0,  0.0,    0.0);
        add("sunflower oil",      884,  0.0,  0.0,100.0,  0.0,  0.0,    0.0);
        add("sesame oil",         884,  0.0,  0.0,100.0,  0.0,  0.0,    0.0);
        // Condiments
        add("soy sauce",           53,  5.0,  8.1,  0.1,  1.7,  0.8, 5493.0);
        add("ketchup",            112, 28.0,  1.3,  0.1, 22.4,  0.3,  907.0);
        add("mayonnaise",         680,  0.6,  1.0, 75.0,  0.4,  0.0,  635.0);
        add("mustard",             66,  5.8,  3.7,  3.7,  0.9,  3.3, 1135.0);
        add("hot sauce",           11,  0.5,  0.4,  0.6,  0.1,  0.2, 2190.0);
        add("tomato paste",        82, 19.0,  4.3,  0.5, 12.0,  4.1,   59.0);
        add("tomato sauce",        29,  7.0,  1.6,  0.1,  4.5,  1.5,  325.0);
        add("hummus",             177, 14.3,  7.9,  9.6,  0.3,  6.0,  379.0);
        add("peanut butter",      588, 20.0, 25.0, 50.0,  9.2,  6.0,  417.0);
        add("honey",              304, 82.0,  0.3,  0.0, 82.0,  0.2,    4.0);
        add("maple syrup",        260, 67.0,  0.0,  0.1, 60.0,  0.0,   12.0);
        add("salt",                 0,  0.0,  0.0,  0.0,  0.0,  0.0,38758.0);
        add("sugar",              387,100.0,  0.0,  0.0,100.0,  0.0,    1.0);
        add("brown sugar",        380, 98.0,  0.0,  0.0, 97.0,  0.0,   28.0);
        add("vinegar",             18,  0.0,  0.0,  0.0,  0.0,  0.0,    2.0);
        // Spices
        add("turmeric",           354, 65.0,  8.0,  9.9,  3.2, 21.0,   38.0);
        add("cumin",              375, 44.0, 18.0, 22.0,  2.3, 10.5,  168.0);
        add("coriander powder",   298, 55.0, 12.4, 17.8,  0.0, 41.9,   35.0);
        add("red chili powder",   282, 50.0, 13.0, 14.0,  7.2, 27.0,   76.0);
        add("garam masala",       379, 50.0, 13.0, 15.0,  3.0, 16.0,   83.0);
        add("chili powder",       282, 50.0, 13.0, 14.0,  7.2, 27.0,   76.0);
        add("black pepper",       251, 64.0, 10.0,  3.3,  0.6, 26.5,   20.0);
        add("cinnamon",           247, 81.0,  4.0,  1.2,  2.2, 53.1,   10.0);
        add("coriander",          298, 55.0, 12.4, 17.8,  0.0, 41.9,   35.0);
        add("cardamom",           311, 68.0, 10.8,  6.7,  0.0, 28.0,   18.0);
        add("fenugreek",          323, 58.4, 23.0,  6.4,  0.0, 24.6,   67.0);
        add("mustard seeds",      508, 28.1, 26.1, 36.2,  0.0, 12.2,   13.0);
        add("oregano",            265, 69.0,  9.0,  4.3,  4.1, 42.5,   25.0);
        add("basil",               23,  2.7,  3.2,  0.6,  0.3,  1.6,    4.0);
        add("paprika",            282, 54.0, 14.1, 12.9, 10.3, 34.9,   68.0);
        add("cloves",             274, 65.5,  6.0, 13.0,  2.4, 33.9,  277.0);
        add("bay leaves",         313, 75.0,  7.6,  8.4,  0.0, 26.3,   23.0);
        add("star anise",         337, 50.0, 18.0, 16.0,  0.0, 15.0,   16.0);
        add("thyme",              101, 24.4,  5.6,  1.7,  0.0, 14.0,    9.0);
        add("asafoetida",         297, 67.8,  4.0,  1.1,  0.0,  0.0,  220.0);
        // Fruits
        add("banana",              89, 23.0,  1.1,  0.3, 12.2,  2.6,    1.0);
        add("apple",               52, 14.0,  0.3,  0.2, 10.4,  2.4,    1.0);
        add("lemon",               29,  9.3,  1.1,  0.3,  2.5,  2.8,    2.0);
        add("mango",               60, 15.0,  0.8,  0.4, 13.7,  1.6,    1.0);
        add("orange",              47, 12.0,  0.9,  0.1,  9.4,  2.4,    0.0);
        add("strawberry",          32,  7.7,  0.7,  0.3,  4.9,  2.0,    1.0);
        add("blueberry",           57, 14.5,  0.7,  0.3, 10.0,  2.4,    1.0);
        add("grapes",              69, 18.1,  0.7,  0.2, 15.5,  0.9,    2.0);
        add("watermelon",          30,  7.6,  0.6,  0.2,  6.2,  0.4,    1.0);
        add("pineapple",           50, 13.1,  0.5,  0.1,  9.9,  1.4,    1.0);
        add("papaya",              43, 11.0,  0.5,  0.3,  7.8,  1.7,    8.0);
        add("guava",               68, 14.3,  2.6,  1.0,  8.9,  5.4,    2.0);
        add("pomegranate",         83, 19.0,  1.7,  1.2, 13.7,  4.0,    3.0);
        add("dates",              277, 75.0,  1.8,  0.2, 66.5,  6.7,    1.0);
        add("coconut",            354, 15.2,  3.3, 33.5,  6.2,  9.0,   20.0);
        add("avocado",            160,  9.0,  2.0, 15.0,  0.7,  6.7,    7.0);
        add("kiwi",                61, 14.7,  1.1,  0.5,  9.0,  3.0,    3.0);
        // Nuts & Seeds
        add("almonds",            579, 22.0, 21.0, 50.0,  4.4, 12.5,    1.0);
        add("peanuts",            567, 16.0, 26.0, 49.0,  4.7,  8.5,   18.0);
        add("sesame seeds",       573, 23.0, 17.0, 50.0,  0.3, 11.8,   11.0);
        add("cashews",            553, 30.2, 18.2, 43.9,  5.9,  3.3,   12.0);
        add("walnuts",            654, 14.0, 15.2, 65.2,  2.6,  6.7,    2.0);
        add("pistachios",         562, 28.0, 20.2, 45.4,  7.7, 10.3,    1.0);
        add("chia seeds",         486, 42.1, 16.5, 30.7,  0.0, 34.4,   16.0);
        add("flax seeds",         534, 28.9, 18.3, 42.2,  1.6, 27.3,   30.0);
        add("sunflower seeds",    584, 20.0, 20.8, 51.5,  2.6,  8.6,    9.0);
        add("pumpkin seeds",      559, 11.0, 30.2, 49.1,  1.4,  6.0,    7.0);
        // Misc
        add("dark chocolate",     546, 63.0,  5.0, 31.3, 48.0, 10.9,   20.0);
        add("cocoa powder",       228, 57.9, 19.6, 13.7,  1.8, 37.0,   21.0);
        add("coconut milk",       230,  5.5,  2.3, 23.8,  3.3,  2.2,   15.0);
        add("almond milk",         17,  0.6,  0.6,  1.1,  0.0,  0.5,  115.0);
        add("oat milk",            47,  7.7,  1.0,  1.5,  4.4,  0.8,   85.0);
    }

    private static void add(String n, double cal, double carbs, double prot,
                             double fat, double sugar, double fiber, double sodium) {
        db.put(n.toLowerCase(), new NutritionInfo(cal, carbs, prot, fat, sugar, fiber, sodium));
    }

    static NutritionInfo get(String name) {
        return db.get(name.trim().toLowerCase());
    }

    static boolean has(String name) {
        return db.containsKey(name.trim().toLowerCase());
    }

    static void addCustom(String name, NutritionInfo info) {
        String key = name.trim().toLowerCase();
        db.put(key, info);
        custom.add(key);
    }

    // Smart search: starts-with first, then contains — matching website behaviour
    static List<String> search(String query) {
        String q = query.trim().toLowerCase();
        List<String> starts   = new ArrayList<>();
        List<String> contains = new ArrayList<>();
        for (String key : db.keySet()) {
            if (key.startsWith(q)) starts.add(key);
            else if (key.contains(q)) contains.add(key);
        }
        Collections.sort(starts);
        Collections.sort(contains);
        List<String> result = new ArrayList<>(starts);
        result.addAll(contains);
        return result;
    }

    static List<String> allSorted() {
        List<String> names = new ArrayList<>(db.keySet());
        Collections.sort(names);
        return names;
    }

    static int size() { return db.size(); }
}

// ===============================================================
//  REPORT BUILDER
// ===============================================================
class ReportBuilder {

    static void printFull(Dish dish) {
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
            String.format("%.0f kcal", total.calories));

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
                a.calories,
                a.carbs,
                a.proteins,
                a.fats,
                a.sugar
            );
        }
        line('-', 72);
        System.out.printf("  %-20s %7.0f %8.1f %8.1f %8.1f %8.1f %8.1f%n",
            "TOTAL",
            wt,
            total.calories,
            total.carbs,
            total.proteins,
            total.fats,
            total.sugar
        );

        // Full macros (plain text, no graph)
        System.out.println();
        System.out.printf("  %-14s %.1f g%n",   "Carbohydrates:", total.carbs);
        System.out.printf("  %-14s %.1f g%n",   "Protein:",       total.proteins);
        System.out.printf("  %-14s %.1f g%n",   "Fat:",           total.fats);
        System.out.printf("  %-14s %.1f g%n",   "Sugar:",         total.sugar);
        System.out.printf("  %-14s %.1f g%n",   "Fiber:",         total.fiber);
        System.out.printf("  %-14s %.1f mg%n",  "Sodium:",        total.sodium);

        // Macro ratio
        double macroSum = total.carbs + total.proteins + total.fats;
        if (macroSum > 0) {
            System.out.printf("%n  Macro Ratio  ->  Carbs %.0f%%  Protein %.0f%%  Fat %.0f%%%n",
                (total.carbs    / macroSum) * 100,
                (total.proteins / macroSum) * 100,
                (total.fats     / macroSum) * 100);
        }

        // Per serving
        if (dish.servings > 1) {
            System.out.println();
            line('-', 13);
            System.out.printf("  PER SERVING" + "  (÷ %d)%n", dish.servings);
            line('-', 13);
            NutritionInfo ps = dish.perServing();
            System.out.printf("  %-10s %.0f kcal%n",  "Calories:", ps.calories);
            System.out.printf("  %-10s %.1f g%n",      "Carbs:",    ps.carbs);
            System.out.printf("  %-10s %.1f g%n",      "Protein:",  ps.proteins);
            System.out.printf("  %-10s %.1f g%n",      "Fat:",      ps.fats);
            System.out.printf("  %-10s %.1f g%n",      "Sugar:",    ps.sugar);
            System.out.printf("  %-10s %.1f g%n",      "Fiber:",    ps.fiber);
            System.out.printf("  %-10s %.1f mg%n",     "Sodium:",   ps.sodium);
        }

        line('-', 72);
        System.out.println();
    }

    static void printQuick(Dish dish) {
        NutritionInfo t = dish.totalNutrition();
        System.out.printf("  %s | %s | %s | %s | %s%n",
            C.w(capitalise(dish.name)),
            C.o(String.format("%.0f kcal", t.calories)),
            C.m(String.format("C:%.1fg",   t.carbs)),
            C.g(String.format("P:%.1fg",   t.proteins)),
            C.b(String.format("F:%.1fg",   t.fats))
        );
    }

    private static void macroBar(String label, double val, double max, String unit, String color) {
        int barWidth = 20;
        int filled   = (max > 0) ? (int) Math.min((val / max) * barWidth, barWidth) : 0;
        String filled_str = "█".repeat(filled);
        String empty_str  = "░".repeat(barWidth - filled);
        // Pad the plain label to fixed width BEFORE adding color codes
        String paddedLabel = String.format("%-14s", label);
        String valueStr    = String.format("%7.1f %-2s", val, unit);
        System.out.println("  " + paddedLabel + "  " + color + filled_str + empty_str + "  " + color + valueStr);
    }

    static List<String> healthBadges(NutritionInfo n) {
        List<String> badges = new ArrayList<>();
        if (n.proteins >= 20)  badges.add(" [HIGH PROTEIN] ");
        if (n.calories < 300)  badges.add(" [LOW CALORIE] ");
        if (n.fiber >= 8)      badges.add(" [GOOD FIBER] ");
        if (n.sugar > 25)      badges.add(" [HIGH SUGAR] ");
        if (n.sodium > 600)    badges.add(" [HIGH SODIUM] ");
        if (n.calories > 800)  badges.add(" [HIGH CALORIE] ");
        return badges;
    }

    static void line(char ch, int len) {
        System.out.println("  " + String.valueOf(ch).repeat(len));
    }

    static String capitalise(String s) {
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

// ===============================================================
//  DISH MANAGER
// ===============================================================
class DishManager {
    private List<Dish> saved = new ArrayList<>();

    void save(Dish dish) {
        // update if exists
        for (int i = 0; i < saved.size(); i++) {
            if (saved.get(i).name.equalsIgnoreCase(dish.name)) {
                saved.set(i, dish);
                System.out.println("  Dish updated: " + C.w(dish.name));
                return;
            }
        }
        saved.add(dish);
        System.out.println("  Saved: " + C.w(dish.name));
    }

    Dish get(String name) {
        for (Dish d : saved)
            if (d.name.equalsIgnoreCase(name)) return d;
        return null;
    }

    Dish getByIndex(int i) {
        return (i >= 1 && i <= saved.size()) ? saved.get(i - 1) : null;
    }

    boolean delete(int index) {
        if (index < 1 || index > saved.size()) return false;
        String name = saved.remove(index - 1).name;
        System.out.println("  Removed: " + name);
        return true;
    }

    List<Dish> all() { return saved; }
    int count()      { return saved.size(); }

    void list() {
        if (saved.isEmpty()) {
            System.out.println("  No saved dishes yet.");
            return;
        }
        ReportBuilder.line('-', 14);
        System.out.println("  SAVED DISHES");
        ReportBuilder.line('-', 14);
        for (int i = 0; i < saved.size(); i++) {
            System.out.printf("  %s  ", C.g(String.format("[%d]", i + 1)));
            ReportBuilder.printQuick(saved.get(i));
        }
        ReportBuilder.line('-', 14);
    }

    Dish highestCalorie() {
        return saved.stream().max(Comparator.comparingDouble(
            d -> d.totalNutrition().calories)).orElse(null);
    }

    Dish highestProtein() {
        return saved.stream().max(Comparator.comparingDouble(
            d -> d.totalNutrition().proteins)).orElse(null);
    }
}

// ===============================================================
//  MAIN
// ===============================================================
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
        System.out.println(C.bold("  CREATE A DISH"));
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
                System.out.println(C.r("  [NOT FOUND] \"" + input + "\""));
                System.out.print("  Add it manually? (y/n): ");
                if (!sc.nextLine().trim().equalsIgnoreCase("y")) continue;
                finalName = input;
                nutrition = promptNutrition(input);
                IngredientDatabase.addCustom(finalName, nutrition);
                System.out.println(C.g("  [ADDED] \"" + finalName + "\" saved to database."));
            } else if (matches.size() == 1 || matches.get(0).equals(input)) {
                finalName = matches.get(0);
                nutrition = IngredientDatabase.get(finalName);
                System.out.println("  Found: " + C.w(ReportBuilder.capitalise(finalName))
                    + C.f(String.format("  (%.0f kcal/100g)", nutrition.calories)));
            } else {
                // Show suggestions
                System.out.println("  Did you mean:");
                int show = Math.min(matches.size(), 8);
                for (int i = 0; i < show; i++) {
                    NutritionInfo ni = IngredientDatabase.get(matches.get(i));
                    System.out.printf("  %s  %-24s %s%n",
                        C.g(String.format("[%d]", i + 1)),
                        ReportBuilder.capitalise(matches.get(i)),
                        C.o(String.format("%.0f kcal/100g", ni.calories)));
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
                C.o(String.format("%.1f kcal", preview.calories)),
                C.m(String.format("Carbs %.1fg",   preview.carbs)),
                C.g(String.format("Protein %.1fg", preview.proteins)),
                C.b(String.format("Fat %.1fg",     preview.fats)),
                C.y(String.format("Sugar %.1fg",   preview.sugar)));

            dish.add(new Ingredient(finalName, grams, nutrition));
            System.out.println("  Added: " + ReportBuilder.capitalise(finalName)
                + C.f(String.format("  (%.0fg)", grams)));

            // Running total
            NutritionInfo running = dish.totalNutrition();
            System.out.printf("  %s  %s  %s%n",
                "Running total →",
                C.o(String.format("%.0f kcal", running.calories)),
                C.f(String.format("| %d ingredient%s | %.0fg",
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
                C.g(String.format("[%d]", i + 1)),
                ReportBuilder.capitalise(ing.name),
                C.f(String.format("%.0fg", ing.grams)),
                C.o(String.format("→ %.0f kcal", a.calories)));
        }
        NutritionInfo rt = dish.totalNutrition();
        ReportBuilder.line('-', 22);
        System.out.printf("  %s  %s  %s%n",
            "TOTAL",
            C.o(String.format("%.0f kcal", rt.calories)),
            C.f(String.format("(%.0fg)", dish.totalWeight())));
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
            C.w(ReportBuilder.capitalise(ing.name)), ing.grams);
        double newGrams = readDouble("  New weight in grams: ");
        if (newGrams <= 0) { System.out.println("  Must be > 0."); return; }
        dish.edit(idx - 1, newGrams);
        System.out.println("  Updated: " + ReportBuilder.capitalise(ing.name)
            + C.f(String.format(" → %.0fg", newGrams)));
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
            C.w(ReportBuilder.capitalise(hc.name)),
            C.o(String.format("(%.0f kcal)", hc.totalNutrition().calories)));
        System.out.printf("  %s  %s %s%n",
            "Highest Protein:",
            C.w(ReportBuilder.capitalise(hp.name)),
            C.g(String.format("(%.1fg protein)", hp.totalNutrition().proteins)));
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
            System.out.println(C.r("  No results for \"" + q + "\"")); return;
        }

        int col = 0;
        for (String name : names) {
            NutritionInfo n = IngredientDatabase.get(name);
            String tag = IngredientDatabase.custom.contains(name) ? " *" : "";
            System.out.printf("  %-24s%s %s",
                ReportBuilder.capitalise(name) + tag,
                C.o(String.format("%4.0f", n.calories)),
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
            System.out.println(C.r("  \"" + name + "\" already exists."));
            return;
        }
        NutritionInfo info = promptNutrition(name);
        IngredientDatabase.addCustom(name, info);
        System.out.println(C.g("   \"" + name + "\" added to database!"));
    }

    static NutritionInfo promptNutrition(String name) {
        System.out.println("  Enter values per 100g for: " + C.w(name));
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