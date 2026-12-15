package fr.univrouen.mealplanner.model;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class MenuRepository {

    public static final List<String> DAYS =
            List.of("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday");

    private final Map<String, MealSlot> slots = new HashMap<>();

    public List<MealSlot> findAll() {
        List<MealSlot> result = new ArrayList<>(slots.values());
        result.sort(Comparator.comparing((MealSlot s) -> DAYS.indexOf(s.getDay()))
                .thenComparing(s -> s.getMeal().equals("lunch") ? 0 : 1));
        return result;
    }

    public boolean put(MealSlot slot) {
        String key = slot.getDay() + "/" + slot.getMeal();
        boolean created = !slots.containsKey(key);
        slots.put(key, slot);
        return created;
    }

    public boolean delete(String day, String meal) {
        return slots.remove(day + "/" + meal) != null;
    }

    public void clear() {
        slots.clear();
    }

    public MealSlot findByRecipe(int recipeId) {
        for (MealSlot slot : findAll()) {
            if (slot.getRecipeId() == recipeId) {
                return slot;
            }
        }
        return null;
    }
}