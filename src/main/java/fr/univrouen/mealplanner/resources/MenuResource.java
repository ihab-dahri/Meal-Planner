package fr.univrouen.mealplanner.resources;

import fr.univrouen.mealplanner.model.MealSlot;
import fr.univrouen.mealplanner.model.MenuRepository;
import fr.univrouen.mealplanner.model.RecipeRepository;
import fr.univrouen.mealplanner.model.WeeklyMenu;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("menu")
@RequestScoped
public class MenuResource {

    private static final String SLOT_PATH =
            "{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}";

    @Inject
    private MenuRepository menuRepository;

    @Inject
    private RecipeRepository recipeRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMenu() {
        WeeklyMenu menu = new WeeklyMenu(WeeklyMenu.currentWeek(), menuRepository.findAll());
        return Response.ok(menu).build();
    }

    @PUT
    @Path(SLOT_PATH)
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putSlot(@PathParam("day") String day, @PathParam("meal") String meal,
                            MealSlot slot, @Context UriInfo uriInfo) {
        if (slot == null) {
            return RecipeResource.error(400, "request body is required");
        }
        if (recipeRepository.findById(slot.getRecipeId()) == null) {
            return RecipeResource.error(400, "Recipe " + slot.getRecipeId() + " not found");
        }
        if (slot.getServings() <= 0) {
            return RecipeResource.error(400, "servings must be greater than 0");
        }
        slot.setDay(day);
        slot.setMeal(meal);
        boolean created = menuRepository.put(slot);
        if (created) {
            return Response.created(uriInfo.getAbsolutePath()).entity(slot).build();
        }
        return Response.ok(slot).build();
    }

    @DELETE
    @Path(SLOT_PATH)
    public Response deleteSlot(@PathParam("day") String day, @PathParam("meal") String meal) {
        if (!menuRepository.delete(day, meal)) {
            return RecipeResource.error(404, "No recipe for " + day + " " + meal);
        }
        return Response.noContent().build();
    }

    @DELETE
    public Response clearMenu() {
        menuRepository.clear();
        return Response.noContent().build();
    }
}