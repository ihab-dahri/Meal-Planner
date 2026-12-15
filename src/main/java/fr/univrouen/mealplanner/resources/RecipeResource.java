package fr.univrouen.mealplanner.resources;

import fr.univrouen.mealplanner.model.Recipe;
import fr.univrouen.mealplanner.model.RecipeRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import fr.univrouen.mealplanner.model.MealSlot;
import fr.univrouen.mealplanner.model.MenuRepository;

@Path("recipes")
@RequestScoped
public class RecipeResource {

    @Inject
    private RecipeRepository recipeRepository;
    @Inject
    private MenuRepository menuRepository;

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

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipe(Recipe recipe, @Context UriInfo uriInfo) {
        if (recipe == null) {
            return error(400, "request body is required");
        }
        String problem = recipe.validate();
        if (problem != null) {
            return error(400, problem);
        }
        recipeRepository.add(recipe);
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(recipe.getId())).build();
        return Response.created(uri).entity(recipe).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response createRecipeFromForm(@FormParam("title") String title,
                                         @FormParam("prepTime") Integer prepTime,
                                         @FormParam("servings") Integer servings,
                                         @FormParam("tags") String tags,
                                         @Context UriInfo uriInfo) {
        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setPrepTime(prepTime == null ? 0 : prepTime);
        recipe.setServings(servings == null ? 0 : servings);
        List<String> tagList = new ArrayList<>();
        if (tags != null) {
            for (String tag : tags.split(",")) {
                if (!tag.isBlank()) {
                    tagList.add(tag.trim().toLowerCase());
                }
            }
        }
        recipe.setTags(tagList);
        String problem = recipe.validate();
        if (problem != null) {
            return error(400, problem);
        }
        recipeRepository.add(recipe);
        URI page = uriInfo.getBaseUri().resolve("../recipe.html?id=" + recipe.getId());
        return Response.seeOther(page).build();
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response replaceRecipe(@PathParam("id") int id, Recipe recipe) {
        if (recipeRepository.findById(id) == null) {
            return error(404, "Recipe " + id + " not found");
        }
        if (recipe == null) {
            return error(400, "request body is required");
        }
        String problem = recipe.validate();
        if (problem != null) {
            return error(400, problem);
        }
        return Response.ok(recipeRepository.update(id, recipe)).build();
    }

    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchRecipe(@PathParam("id") int id, RecipePatch patch) {
        Recipe recipe = recipeRepository.findById(id);
        if (recipe == null) {
            return error(404, "Recipe " + id + " not found");
        }
        if (patch == null || (patch.getRating() == null && patch.getFavorite() == null)) {
            return error(400, "rating or favorite is required");
        }
        if (patch.getRating() != null && (patch.getRating() < 1 || patch.getRating() > 5)) {
            return error(400, "rating must be between 1 and 5");
        }
        if (patch.getRating() != null) {
            recipe.setRating(patch.getRating());
        }
        if (patch.getFavorite() != null) {
            recipe.setFavorite(patch.getFavorite());
        }
        return Response.ok(recipe).build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteRecipe(@PathParam("id") int id) {
        if (recipeRepository.findById(id) == null) {
            return error(404, "Recipe " + id + " not found");
        }
        MealSlot slot = menuRepository.findByRecipe(id);
        if (slot != null) {
            return error(409, "Recipe " + id + " is used in this week's menu ("
                    + slot.getDay() + ", " + slot.getMeal() + ")");
        }
        recipeRepository.delete(id);
        return Response.noContent().build();
    }

    static Response error(int status, String message) {
        return Response.status(status)
                .entity(new ErrorMessage(status, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}