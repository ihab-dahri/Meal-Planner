package fr.univrouen.mealplanner.model;

import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "recipe")
public class Recipe {

    private int id;
    private String title;
    private String description;
    private int prepTime;
    private int servings;
    private List<String> tags = new ArrayList<>();
    private int rating;
    private boolean favorite;
    private List<Ingredient> ingredients = new ArrayList<>();
    private List<String> steps = new ArrayList<>();

    public Recipe() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(int prepTime) {
        this.prepTime = prepTime;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }
        public Recipe scaledTo(int newServings) {
        Recipe copy = new Recipe();
        copy.setId(id);
        copy.setTitle(title);
        copy.setDescription(description);
        copy.setPrepTime(prepTime);
        copy.setServings(newServings);
        copy.setTags(new ArrayList<>(tags));
        copy.setRating(rating);
        copy.setFavorite(favorite);
        copy.setSteps(new ArrayList<>(steps));
        for (Ingredient ingredient : ingredients) {
            double quantity = Math.round(ingredient.getQuantity() * newServings / servings * 100) / 100.0;
            copy.getIngredients().add(new Ingredient(ingredient.getName(), quantity, ingredient.getUnit(), ingredient.getCategory()));
        }
        return copy;
    }
        public String validate() {
        if (title == null || title.isBlank()) {
            return "title is required";
        }
        if (prepTime <= 0) {
            return "prepTime must be greater than 0";
        }
        if (servings <= 0) {
            return "servings must be greater than 0";
        }
        if (rating < 0 || rating > 5) {
            return "rating must be between 1 and 5";
        }
        if (tags == null || ingredients == null || steps == null) {
            return "tags, ingredients and steps must not be null";
        }
        for (Ingredient ingredient : ingredients) {
            if (ingredient.getName() == null || ingredient.getName().isBlank()) {
                return "each ingredient must have a name";
            }
            if (ingredient.getQuantity() <= 0) {
                return "ingredient " + ingredient.getName() + " must have a quantity greater than 0";
            }
        }
        return null;
    }
}