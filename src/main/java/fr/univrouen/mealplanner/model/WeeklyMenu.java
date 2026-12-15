package fr.univrouen.mealplanner.model;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;

public class WeeklyMenu {

    private String week;
    private List<MealSlot> slots = new ArrayList<>();

    public WeeklyMenu() {
    }

    public WeeklyMenu(String week, List<MealSlot> slots) {
        this.week = week;
        this.slots = slots;
    }

    public static String currentWeek() {
        LocalDate today = LocalDate.now();
        return String.format("%d-W%02d", today.get(IsoFields.WEEK_BASED_YEAR), today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    }

    public String getWeek() {
        return week;
    }

    public void setWeek(String week) {
        this.week = week;
    }

    public List<MealSlot> getSlots() {
        return slots;
    }

    public void setSlots(List<MealSlot> slots) {
        this.slots = slots;
    }
}