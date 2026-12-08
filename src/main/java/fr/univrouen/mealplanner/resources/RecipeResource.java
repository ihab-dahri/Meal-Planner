package fr.univrouen.mealplanner.resources;

import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.model.RecipeRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("recipes")
@RequestScoped
public class RecipeResource {

    @Inject
    private RecipeRepository recipeRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Recipe> getRecipes() {
        return recipeRepository.findAll();
    }
}