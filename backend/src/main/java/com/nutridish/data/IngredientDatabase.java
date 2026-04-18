package com.nutridish.data;

import com.nutridish.model.NutritionInfo;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

/**
 * Static database containing nutritional information for various ingredients.
 */
public class IngredientDatabase {
    private static final LinkedHashMap<String, NutritionInfo> db = new LinkedHashMap<>();
    public static final Set<String> custom = new LinkedHashSet<>();

    static {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                IngredientDatabase.class.getResourceAsStream("/ingredients.csv")))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",");
                db.put(p[0].toLowerCase(), new NutritionInfo(
                        Double.parseDouble(p[1]), Double.parseDouble(p[2]),
                        Double.parseDouble(p[3]), Double.parseDouble(p[4]),
                        Double.parseDouble(p[5]), Double.parseDouble(p[6]),
                        Double.parseDouble(p[7])
                ));
            }
        } catch (Exception e) {
            System.err.println("Error loading ingredients database: " + e.getMessage());
        }
    }

    public static NutritionInfo get(String name) {
        return db.get(name.trim().toLowerCase());
    }

    public static boolean has(String name) {
        return db.containsKey(name.trim().toLowerCase());
    }

    public static void addCustom(String name, NutritionInfo info) {
        String key = name.trim().toLowerCase();
        db.put(key, info);
        custom.add(key);
    }

    public static List<String> search(String query) {
        String q = query.trim().toLowerCase();
        List<String> starts = new ArrayList<>();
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

    public static List<String> allSorted() {
        List<String> names = new ArrayList<>(db.keySet());
        Collections.sort(names);
        return names;
    }

    public static int size() { return db.size(); }
}
