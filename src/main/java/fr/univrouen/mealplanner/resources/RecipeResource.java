package fr.univrouen.mealplanner.resources;

import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.model.RecipeRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("recipes")
@RequestScoped
public class RecipeResource {

    @Inject
    private RecipeRepository recipeRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(@QueryParam("q") String keyword,
                               @QueryParam("tag") String tag,
                               @QueryParam("maxTime") Integer maxTime) {
        if (maxTime != null && maxTime <= 0) {
            return error(400, "maxTime must be greater than 0");
        }
        List<Recipe> recipes = recipeRepository.search(keyword, tag, maxTime);
        return Response.ok(recipes).build();
    }

    @GET
    @Path("{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response getRecipe(@PathParam("id") int id, @QueryParam("servings") Integer servings) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            return error(404, "Recipe " + id + " not found");
        }
        if (servings == null) {
            return Response.ok(recipe).build();
        }
        if (servings <= 0) {
            return error(400, "servings must be greater than 0");
        }
        return Response.ok(recipe.scaledTo(servings)).build();
    }

    static Response error(int status, String message) {
        return Response.status(status)
                .entity(new ErrorMessage(status, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}