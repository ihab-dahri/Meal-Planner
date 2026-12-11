package fr.univrouen.mealplanner.model;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@ApplicationScoped
public class RecipeRepository {

    private final Map<Integer, Recipe> recipes = new LinkedHashMap<>();
    private int nextId = 1;

    @PostConstruct
    public void init() {
        try (InputStream in = getClass().getResourceAsStream("/recipes.json");
             Jsonb jsonb = JsonbBuilder.create()) {
            Recipe[] list = jsonb.fromJson(in, Recipe[].class);
            for (Recipe recipe : list) {
                recipes.put(recipe.getId(), recipe);
                nextId = Math.max(nextId, recipe.getId() + 1);
            }
        } catch (Exception e) {
            System.out.println("Impossible de lire recipes.json : " + e.getMessage());
        }
    }

    public List<Recipe> findAll() {
        return new ArrayList<>(recipes.values());
    }

    public Recipe findById(int id) {
        return recipes.get(id);
    }

    public Recipe add(Recipe recipe) {
        recipe.setId(nextId);
        recipes.put(nextId, recipe);
        nextId++;
        return recipe;
    }

    public Recipe update(int id, Recipe recipe) {
        recipe.setId(id);
        recipes.put(id, recipe);
        return recipe;
    }

    public void delete(int id) {
        recipes.remove(id);
    }
        public List<Recipe> search(String keyword, String tag, Integer maxTime) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : recipes.values()) {
            if (keyword != null && !recipe.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                continue;
            }
            if (tag != null && !tag.isBlank() && !recipe.getTags().contains(tag)) {
                continue;
            }
            if (maxTime != null && recipe.getPrepTime() > maxTime) {
                continue;
            }
            result.add(recipe);
        }
        return result;
    }
        public List<TagCount> countTags() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Recipe recipe : recipes.values()) {
            for (String tag : recipe.getTags()) {
                counts.put(tag, counts.getOrDefault(tag, 0) + 1);
            }
        }
        List<TagCount> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            result.add(new TagCount(entry.getKey(), entry.getValue()));
        }
        return result;
    }
}