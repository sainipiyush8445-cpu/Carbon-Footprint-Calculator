package com.ecocalc.model;

import java.util.List;

/**
 * Response model for the EcoCalc v2 calculation result.
 * Contains per-category breakdowns, badges, suggestions, and benchmarks.
 */
public class FootprintResult {

    private int total;
    private TransportationResult transportation;
    private EnergyResult energy;
    private FoodResult food;
    private ShoppingResult shopping;
    private String overallGrade;
    private int treesNeeded;
    private int offsetCostMonthlyInr;
    private Benchmarks benchmarks;
    private List<Badge> badges;
    private List<Suggestion> suggestions;

    // ── Nested Result Classes ───────────────────────────────────────────

    public static class TransportationResult {
        private int co2;
        private int fuelCostMonthly;
        private int score;

        public TransportationResult() {}

        public TransportationResult(int co2, int fuelCostMonthly, int score) {
            this.co2 = co2;
            this.fuelCostMonthly = fuelCostMonthly;
            this.score = score;
        }

        public int getCo2() { return co2; }
        public void setCo2(int co2) { this.co2 = co2; }
        public int getFuelCostMonthly() { return fuelCostMonthly; }
        public void setFuelCostMonthly(int fuelCostMonthly) { this.fuelCostMonthly = fuelCostMonthly; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
    }

    public static class EnergyResult {
        private int co2;
        private int kwhPerMonth;
        private int billEstimate;
        private int score;

        public EnergyResult() {}

        public EnergyResult(int co2, int kwhPerMonth, int billEstimate, int score) {
            this.co2 = co2;
            this.kwhPerMonth = kwhPerMonth;
            this.billEstimate = billEstimate;
            this.score = score;
        }

        public int getCo2() { return co2; }
        public void setCo2(int co2) { this.co2 = co2; }
        public int getKwhPerMonth() { return kwhPerMonth; }
        public void setKwhPerMonth(int kwhPerMonth) { this.kwhPerMonth = kwhPerMonth; }
        public int getBillEstimate() { return billEstimate; }
        public void setBillEstimate(int billEstimate) { this.billEstimate = billEstimate; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
    }

    public static class FoodResult {
        private int co2;
        private int waterLitresPerYear;
        private int score;

        public FoodResult() {}

        public FoodResult(int co2, int waterLitresPerYear, int score) {
            this.co2 = co2;
            this.waterLitresPerYear = waterLitresPerYear;
            this.score = score;
        }

        public int getCo2() { return co2; }
        public void setCo2(int co2) { this.co2 = co2; }
        public int getWaterLitresPerYear() { return waterLitresPerYear; }
        public void setWaterLitresPerYear(int waterLitresPerYear) { this.waterLitresPerYear = waterLitresPerYear; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
    }

    public static class ShoppingResult {
        private int co2;
        private int plasticWasteKgPerYear;
        private int score;

        public ShoppingResult() {}

        public ShoppingResult(int co2, int plasticWasteKgPerYear, int score) {
            this.co2 = co2;
            this.plasticWasteKgPerYear = plasticWasteKgPerYear;
            this.score = score;
        }

        public int getCo2() { return co2; }
        public void setCo2(int co2) { this.co2 = co2; }
        public int getPlasticWasteKgPerYear() { return plasticWasteKgPerYear; }
        public void setPlasticWasteKgPerYear(int plasticWasteKgPerYear) { this.plasticWasteKgPerYear = plasticWasteKgPerYear; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
    }

    public static class Benchmarks {
        private int india;
        private int world;
        private int paris;

        public Benchmarks() {}

        public Benchmarks(int india, int world, int paris) {
            this.india = india;
            this.world = world;
            this.paris = paris;
        }

        public int getIndia() { return india; }
        public void setIndia(int india) { this.india = india; }
        public int getWorld() { return world; }
        public void setWorld(int world) { this.world = world; }
        public int getParis() { return paris; }
        public void setParis(int paris) { this.paris = paris; }
    }

    public static class Badge {
        private String id;
        private String name;
        private String icon;
        private boolean earned;
        private String description;

        public Badge() {}

        public Badge(String id, String name, String icon, boolean earned, String description) {
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.earned = earned;
            this.description = description;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
        public boolean isEarned() { return earned; }
        public void setEarned(boolean earned) { this.earned = earned; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class Suggestion {
        private String text;
        private int savingsCo2;
        private int savingsInr;
        private String category;

        public Suggestion() {}

        public Suggestion(String text, int savingsCo2, int savingsInr, String category) {
            this.text = text;
            this.savingsCo2 = savingsCo2;
            this.savingsInr = savingsInr;
            this.category = category;
        }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public int getSavingsCo2() { return savingsCo2; }
        public void setSavingsCo2(int savingsCo2) { this.savingsCo2 = savingsCo2; }
        public int getSavingsInr() { return savingsInr; }
        public void setSavingsInr(int savingsInr) { this.savingsInr = savingsInr; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }

    // ── Top-Level Getters & Setters ─────────────────────────────────────

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public TransportationResult getTransportation() { return transportation; }
    public void setTransportation(TransportationResult transportation) { this.transportation = transportation; }

    public EnergyResult getEnergy() { return energy; }
    public void setEnergy(EnergyResult energy) { this.energy = energy; }

    public FoodResult getFood() { return food; }
    public void setFood(FoodResult food) { this.food = food; }

    public ShoppingResult getShopping() { return shopping; }
    public void setShopping(ShoppingResult shopping) { this.shopping = shopping; }

    public String getOverallGrade() { return overallGrade; }
    public void setOverallGrade(String overallGrade) { this.overallGrade = overallGrade; }

    public int getTreesNeeded() { return treesNeeded; }
    public void setTreesNeeded(int treesNeeded) { this.treesNeeded = treesNeeded; }

    public int getOffsetCostMonthlyInr() { return offsetCostMonthlyInr; }
    public void setOffsetCostMonthlyInr(int offsetCostMonthlyInr) { this.offsetCostMonthlyInr = offsetCostMonthlyInr; }

    public Benchmarks getBenchmarks() { return benchmarks; }
    public void setBenchmarks(Benchmarks benchmarks) { this.benchmarks = benchmarks; }

    public List<Badge> getBadges() { return badges; }
    public void setBadges(List<Badge> badges) { this.badges = badges; }

    public List<Suggestion> getSuggestions() { return suggestions; }
    public void setSuggestions(List<Suggestion> suggestions) { this.suggestions = suggestions; }
}
