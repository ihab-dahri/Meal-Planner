package fr.univrouen.mealplanner.resources;

public class RecipePatch {

    private Integer rating;
    private Boolean favorite;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }
}