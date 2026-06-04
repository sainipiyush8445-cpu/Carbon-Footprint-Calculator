package com.ecocalc.service;

import com.ecocalc.model.FootprintRequest;
import com.ecocalc.model.FootprintResult;
import com.ecocalc.model.FootprintResult.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * EcoCalc v2 — India-specific Carbon Footprint Calculator.
 * Emission factors sourced from IPCC, BEE India, CEA, MoEFCC.
 * All CO₂ values in kg/year unless noted.
 */
@Service
public class CalculatorService {

    // ── India Grid & Fuel Constants ──────────────────────────────────────
    private static final double GRID_FACTOR = 0.82;       // kg CO₂/kWh (India coal-heavy grid)
    private static final double ELEC_RATE   = 8.0;         // ₹/kWh avg India

    // Fuel CO₂ per litre / kg
    private static final double PETROL_CO2_PER_L  = 2.3;
    private static final double DIESEL_CO2_PER_L  = 2.68;
    private static final double CNG_CO2_PER_KG    = 1.5;
    private static final double CNG_KM_PER_KG     = 20.0;
    private static final double EV_KWH_PER_KM     = 0.15;

    // Fuel prices (₹)
    private static final double PETROL_PRICE = 105.0;
    private static final double DIESEL_PRICE = 92.0;
    private static final double CNG_PRICE    = 80.0;

    // Public transport (kg CO₂ per passenger-km)
    private static final double BUS_FACTOR   = 0.027;
    private static final double METRO_FACTOR = 0.018;
    private static final double FLIGHT_FACTOR = 0.255;

    // ── Appliance Wattages ──────────────────────────────────────────────
    private static final Map<Integer, Double> STAR_MULTIPLIER = Map.of(
        1, 1.4, 2, 1.2, 3, 1.0, 4, 0.75, 5, 0.6
    );

    // ── Food (kg CO₂ per serving) ───────────────────────────────────────
    private static final double RED_MEAT_CO2    = 6.0;
    private static final double CHICKEN_CO2     = 2.5;
    private static final double FISH_CO2        = 1.5;
    private static final double DAIRY_CO2       = 0.5;
    private static final double RICE_CO2        = 0.4;
    private static final double ROTI_CO2        = 0.1;
    private static final double FAST_FOOD_CO2   = 3.0;
    private static final double BOTTLED_WATER_ANNUAL = 180 * 0.08; // 14.4 kg CO₂

    // Water footprint (litres per kg or serving)
    private static final double WATER_RED_MEAT   = 15000;
    private static final double WATER_CHICKEN    = 4300;
    private static final double WATER_RICE       = 2500;
    private static final double WATER_VEG        = 300;

    // ── Shopping (kg CO₂ per ₹1000) ─────────────────────────────────────
    private static final double CLOTH_FAST       = 15.0;
    private static final double CLOTH_SUST       = 8.0;
    private static final double ELEC_NEW         = 20.0;
    private static final double ELEC_REFURB      = 5.0;
    private static final double GENERAL_GOODS    = 10.0;
    private static final double PLASTIC_BAG_CO2  = 0.04;
    private static final double PLASTIC_BOTTLE_CO2 = 0.08;
    private static final double ONLINE_PKG_CO2   = 0.5;

    // ── Benchmarks ──────────────────────────────────────────────────────
    public static final int BENCH_INDIA = 1900;
    public static final int BENCH_WORLD = 4800;
    public static final int BENCH_PARIS = 2300;

    // ═══════════════════════════════════════════════════════════════════
    //  MAIN CALCULATION
    // ═══════════════════════════════════════════════════════════════════

    public FootprintResult calculate(FootprintRequest r) {
        FootprintResult result = new FootprintResult();

        // ── 1. Transportation ───────────────────────────────────────────
        int commuteDays = Math.max(0, 5 - r.getWfhDaysPerWeek());
        double commuteDaysYear = commuteDays * 52.0;

        double carCo2 = 0, carFuelCost = 0;
        if (r.isUsesCar() && r.getCarKmPerDay() > 0) {
            double kmYear = r.getCarKmPerDay() * commuteDaysYear;
            int mileage = Math.max(1, r.getCarMileage());
            switch (r.getCarFuelType()) {
                case "petrol":
                    carCo2 = (kmYear / mileage) * PETROL_CO2_PER_L;
                    carFuelCost = (kmYear / mileage) * PETROL_PRICE / 12.0;
                    break;
                case "diesel":
                    carCo2 = (kmYear / mileage) * DIESEL_CO2_PER_L;
                    carFuelCost = (kmYear / mileage) * DIESEL_PRICE / 12.0;
                    break;
                case "cng":
                    double cngKg = kmYear / CNG_KM_PER_KG;
                    carCo2 = cngKg * CNG_CO2_PER_KG;
                    carFuelCost = cngKg * CNG_PRICE / 12.0;
                    break;
                case "electric":
                    double kwh = kmYear * EV_KWH_PER_KM;
                    carCo2 = kwh * GRID_FACTOR;
                    carFuelCost = kwh * ELEC_RATE / 12.0;
                    break;
                case "hybrid":
                    carCo2 = (kmYear / mileage) * PETROL_CO2_PER_L * 0.6;
                    carFuelCost = (kmYear / mileage) * PETROL_PRICE * 0.6 / 12.0;
                    break;
            }
            if (r.getCarpoolPassengers() > 1) {
                carCo2 /= r.getCarpoolPassengers();
                carFuelCost /= r.getCarpoolPassengers();
            }
        }

        double bikeCo2 = 0, bikeFuelCost = 0;
        if (r.isUsesBikeScooter() && r.getBikeScooterKmPerDay() > 0) {
            double kmYear = r.getBikeScooterKmPerDay() * commuteDaysYear;
            int mil = Math.max(1, r.getBikeScooterMileage());
            if ("electric".equals(r.getBikeScooterFuelType())) {
                double kwh = kmYear * 0.04;
                bikeCo2 = kwh * GRID_FACTOR;
                bikeFuelCost = kwh * ELEC_RATE / 12.0;
            } else {
                bikeCo2 = (kmYear / mil) * PETROL_CO2_PER_L;
                bikeFuelCost = (kmYear / mil) * PETROL_PRICE / 12.0;
            }
        }

        double busCo2 = r.getBusKmPerDay() * r.getBusDaysPerWeek() * 52.0 * BUS_FACTOR;
        double metroCo2 = r.getMetroKmPerDay() * r.getMetroDaysPerWeek() * 52.0 * METRO_FACTOR;
        double flightCo2 = r.getFlightsPerYear() * r.getAvgFlightDistanceKm() * FLIGHT_FACTOR;

        double totalTransportCo2 = carCo2 + bikeCo2 + busCo2 + metroCo2 + flightCo2;
        int fuelCostMonthly = (int) Math.round(carFuelCost + bikeFuelCost);
        int transportScore = Math.max(0, 100 - (int) Math.min(100, (totalTransportCo2 / 4000.0) * 100));

        result.setTransportation(new TransportationResult(
            (int) Math.round(totalTransportCo2), fuelCostMonthly, transportScore));

        // ── 2. Home Energy ──────────────────────────────────────────────
        double totalKwhMonth = 0;

        // AC
        double acWatts = r.getAcTonnage() * 1000.0 * STAR_MULTIPLIER.getOrDefault(r.getAcStarRating(), 1.0);
        totalKwhMonth += (acWatts * r.getAcHoursPerDay() * 30) / 1000.0;

        // Fridge (runs 24h but compressor ~8h effective)
        double fridgeW = "double".equals(r.getFridgeType()) ? 150 : ("single".equals(r.getFridgeType()) ? 80 : 0);
        fridgeW *= STAR_MULTIPLIER.getOrDefault(r.getFridgeStarRating(), 1.0);
        totalKwhMonth += (fridgeW * 8 * 30) / 1000.0; // effective 8h compressor

        // Washing
        double washKwh = r.getWashingLoadsPerWeek() * 0.5 * 4.33; // 500W × 1hr = 0.5kWh per load
        if (r.isWashingHotWater()) washKwh += r.getWashingLoadsPerWeek() * 2.0 * 4.33;
        totalKwhMonth += washKwh;

        // TV
        totalKwhMonth += (100 * r.getTvHoursPerDay() * 30) / 1000.0;

        // Laptop
        totalKwhMonth += (65 * r.getLaptopHoursPerDay() * 30) / 1000.0;

        // Lighting (5 rooms)
        double lightW = "led".equals(r.getLightingType()) ? 10 : ("cfl".equals(r.getLightingType()) ? 20 : 60);
        totalKwhMonth += (lightW * 5 * r.getLightingHoursPerDay() * 30) / 1000.0;

        // Geyser
        double geyserCo2Extra = 0;
        if ("electric".equals(r.getGeyserType())) {
            totalKwhMonth += (3000 * r.getGeyserHoursPerDay() * 30) / 1000.0;
        } else {
            geyserCo2Extra = r.getGeyserHoursPerDay() * 2.0 * 365; // gas geyser
        }

        // Cooking
        double cookingCo2 = 0;
        if ("lpg".equals(r.getCookingType())) {
            cookingCo2 = 42.0 * 12; // ~42 kg CO₂/month × 12
        } else {
            // Induction or electric
            totalKwhMonth += (1500 * r.getCookingHoursPerDay() * 30) / 1000.0;
        }

        // Solar offset
        double solarOffsetKwhYear = 0;
        if (r.isHasSolarPanels()) {
            solarOffsetKwhYear = r.getSolarCapacityKw() * 4.5 * 365;
        }

        double electricityCo2 = (totalKwhMonth * 12 - solarOffsetKwhYear) * GRID_FACTOR;
        if (electricityCo2 < 0) electricityCo2 = 0;
        double totalEnergyCo2 = electricityCo2 + geyserCo2Extra + cookingCo2;

        int billEstimate = (int) Math.round(totalKwhMonth * ELEC_RATE);
        int energyScore = Math.max(0, 100 - (int) Math.min(100, (totalEnergyCo2 / 5000.0) * 100));

        result.setEnergy(new EnergyResult(
            (int) Math.round(totalEnergyCo2),
            (int) Math.round(totalKwhMonth),
            billEstimate,
            energyScore));

        // ── 3. Food & Diet ──────────────────────────────────────────────
        double meatCo2Year = r.getRedMeatMealsPerWeek() * RED_MEAT_CO2 * 52;
        double chickenCo2Year = r.getChickenMealsPerWeek() * CHICKEN_CO2 * 52;
        double fishCo2Year = r.getFishMealsPerWeek() * FISH_CO2 * 52;
        double dairyCo2Year = r.getDairyServingsPerDay() * DAIRY_CO2 * 365;

        // Staple (3 meals/day × 365)
        double stapleCo2 = "rice".equals(r.getPrimaryStaple())
            ? RICE_CO2 * 3 * 365
            : ROTI_CO2 * 3 * 365;

        double fastFoodCo2 = r.getFastFoodOrdersPerWeek() * FAST_FOOD_CO2 * 52;
        double bottledCo2 = r.isBottledWater() ? BOTTLED_WATER_ANNUAL : 0;

        double totalFoodCo2 = meatCo2Year + chickenCo2Year + fishCo2Year + dairyCo2Year
            + stapleCo2 + fastFoodCo2 + bottledCo2;

        // Food waste multiplier
        double wasteMult = r.getFoodWaste() <= 33 ? 1.0 : (r.getFoodWaste() <= 66 ? 1.12 : 1.25);
        totalFoodCo2 *= wasteMult;

        // Local/organic
        if (r.isBuyLocal()) totalFoodCo2 *= 0.9;

        // Home cooked adjustment (outside food = 1.5× emissions)
        double outsideRatio = (100 - r.getHomeCookedPercent()) / 100.0;
        totalFoodCo2 *= (1 + outsideRatio * 0.5);

        // Water footprint
        int waterLitres = (int) Math.round(
            r.getRedMeatMealsPerWeek() * 0.25 * WATER_RED_MEAT * 52
            + r.getChickenMealsPerWeek() * 0.15 * WATER_CHICKEN * 52
            + ("rice".equals(r.getPrimaryStaple()) ? 0.15 * WATER_RICE * 3 * 365 : WATER_VEG * 3 * 365)
            + r.getDairyServingsPerDay() * WATER_VEG * 365
        );

        int foodScore = Math.max(0, 100 - (int) Math.min(100, (totalFoodCo2 / 3500.0) * 100));

        result.setFood(new FoodResult(
            (int) Math.round(totalFoodCo2), waterLitres, foodScore));

        // ── 4. Shopping ─────────────────────────────────────────────────
        double clothCo2 = (r.getClothingSpend() / 1000.0) * (r.isFastFashion() ? CLOTH_FAST : CLOTH_SUST) * 12;
        double elecCo2 = (r.getElectronicsSpend() / 1000.0) * (r.isBuyRefurbished() ? ELEC_REFURB : ELEC_NEW) * 12;
        double genCo2 = (r.getGeneralGoodsSpend() / 1000.0) * GENERAL_GOODS * 12;
        double plasticCo2 = (r.getPlasticBagsPerWeek() * PLASTIC_BAG_CO2
            + r.getPlasticBottlesPerWeek() * PLASTIC_BOTTLE_CO2) * 52;
        double onlineCo2 = r.getOnlineOrdersPerMonth() * ONLINE_PKG_CO2 * 12;

        double totalShoppingCo2 = clothCo2 + elecCo2 + genCo2 + plasticCo2 + onlineCo2;

        // Recycling & carry-bag factor
        double recycleF = "always".equals(r.getRecyclingHabit()) ? 0.7
            : ("sometimes".equals(r.getRecyclingHabit()) ? 0.85 : 1.0);
        totalShoppingCo2 *= recycleF;
        if (r.isCarryOwnBag()) {
            totalShoppingCo2 -= r.getPlasticBagsPerWeek() * PLASTIC_BAG_CO2 * 52 * recycleF;
            if (totalShoppingCo2 < 0) totalShoppingCo2 = 0;
        }

        int plasticWasteKg = (int) Math.round(
            (r.getPlasticBagsPerWeek() * 0.008 + r.getPlasticBottlesPerWeek() * 0.025) * 52
            + r.getOnlineOrdersPerMonth() * 0.15 * 12);

        int shopScore = Math.max(0, 100 - (int) Math.min(100, (totalShoppingCo2 / 2500.0) * 100));

        result.setShopping(new ShoppingResult(
            (int) Math.round(totalShoppingCo2), plasticWasteKg, shopScore));

        // ── Totals ──────────────────────────────────────────────────────
        int total = (int) Math.round(totalTransportCo2 + totalEnergyCo2 + totalFoodCo2 + totalShoppingCo2);
        result.setTotal(total);

        // Grade
        result.setOverallGrade(gradeFor(total));

        // Trees & offset
        result.setTreesNeeded((int) Math.ceil(total / 21.0));
        result.setOffsetCostMonthlyInr((int) Math.round((total / 1000.0) * 500 / 12.0));

        // Benchmarks
        result.setBenchmarks(new Benchmarks(BENCH_INDIA, BENCH_WORLD, BENCH_PARIS));

        // Badges
        result.setBadges(buildBadges(transportScore, energyScore, foodScore, shopScore, total));

        // AI Suggestions
        result.setSuggestions(buildSuggestions(r, result));

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  GRADING
    // ═══════════════════════════════════════════════════════════════════

    private String gradeFor(int total) {
        if (total < 1000) return "A+";
        if (total < 1500) return "A";
        if (total < 2000) return "B+";
        if (total < 3000) return "B";
        if (total < 4000) return "C+";
        if (total < 5500) return "C";
        if (total < 8000) return "D";
        return "F";
    }

    // ═══════════════════════════════════════════════════════════════════
    //  BADGES
    // ═══════════════════════════════════════════════════════════════════

    private List<Badge> buildBadges(int tScore, int eScore, int fScore, int sScore, int total) {
        List<Badge> badges = new ArrayList<>();
        badges.add(new Badge("green_commuter", "Green Commuter", "\uD83D\uDEB2",
            tScore > 70, "Transport score above 70"));
        badges.add(new Badge("energy_saver", "Energy Saver", "⚡",
            eScore > 70, "Energy score above 70"));
        badges.add(new Badge("eco_eater", "Eco Eater", "\uD83E\uDD57",
            fScore > 70, "Diet score above 70"));
        badges.add(new Badge("conscious_consumer", "Conscious Consumer", "♻\uFE0F",
            sScore > 70, "Shopping score above 70"));
        badges.add(new Badge("planet_champion", "Planet Champion", "\uD83C\uDF0D",
            total < BENCH_INDIA, "Below India average"));
        badges.add(new Badge("carbon_hero", "Carbon Neutral Hero", "\uD83C\uDFC6",
            total < BENCH_PARIS, "Below Paris climate goal"));
        return badges;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  AI SUGGESTIONS
    // ═══════════════════════════════════════════════════════════════════

    private List<Suggestion> buildSuggestions(FootprintRequest r, FootprintResult res) {
        List<Suggestion> suggestions = new ArrayList<>();

        // ── Transport suggestions ───────────────────────────────────────
        if (r.isUsesCar() && r.getCarKmPerDay() > 10 && !"electric".equals(r.getCarFuelType())) {
            int saveCo2 = (int)(res.getTransportation().getCo2() * 0.4);
            suggestions.add(new Suggestion(
                "Switching to metro/bus 3 days/week could save ~" + saveCo2 + " kg CO₂/year and ₹" + (res.getTransportation().getFuelCostMonthly() * 6) + " annually",
                saveCo2, res.getTransportation().getFuelCostMonthly() * 6, "transportation"));
        }
        if (r.isUsesCar() && r.getCarpoolPassengers() == 1) {
            int saveCo2 = (int)(res.getTransportation().getCo2() * 0.3);
            suggestions.add(new Suggestion(
                "Carpooling with just 1 colleague halves your car emissions — save " + saveCo2 + " kg CO₂/year",
                saveCo2, res.getTransportation().getFuelCostMonthly() * 6, "transportation"));
        }
        if (r.getWfhDaysPerWeek() == 0 && r.isUsesCar()) {
            suggestions.add(new Suggestion(
                "Working from home 2 days/week can reduce commute emissions by 40%",
                (int)(res.getTransportation().getCo2() * 0.4), 0, "transportation"));
        }
        if (r.getFlightsPerYear() > 4) {
            int saveCo2 = (int)((r.getFlightsPerYear() - 2) * r.getAvgFlightDistanceKm() * FLIGHT_FACTOR);
            suggestions.add(new Suggestion(
                "Reducing " + (r.getFlightsPerYear() - 2) + " flights/year saves ~" + saveCo2 + " kg CO₂",
                saveCo2, 0, "transportation"));
        }
        if (r.getBicycleKmPerDay() > 0) {
            suggestions.add(new Suggestion(
                "Great job cycling! Your bicycle usage is 100% emission-free 🌱",
                0, 0, "transportation"));
        }

        // ── Energy suggestions ──────────────────────────────────────────
        if (r.getAcHoursPerDay() > 4) {
            int saveKwh = (int)(r.getAcTonnage() * 1000 * 2 * 30 / 1000 * STAR_MULTIPLIER.getOrDefault(r.getAcStarRating(), 1.0));
            int saveCo2 = (int)(saveKwh * 12 * GRID_FACTOR);
            int saveInr = (int)(saveKwh * ELEC_RATE);
            suggestions.add(new Suggestion(
                "Reducing AC by 2 hours/day saves ₹" + saveInr + "/month and " + (saveCo2/12) + " kg CO₂/month",
                saveCo2, saveInr * 12, "energy"));
        }
        if (r.getAcStarRating() < 5) {
            suggestions.add(new Suggestion(
                "Upgrading to a 5-star AC uses 40% less energy than a 3-star — significant long-term savings",
                (int)(res.getEnergy().getCo2() * 0.15), 0, "energy"));
        }
        if (!r.isHasSolarPanels()) {
            int saveCo2 = (int)(3.0 * 4.5 * 365 * GRID_FACTOR);
            suggestions.add(new Suggestion(
                "Installing 3kW solar panels could offset ~" + saveCo2 + " kg CO₂/year (60% of electricity)",
                saveCo2, (int)(3 * 4.5 * 30 * ELEC_RATE), "energy"));
        }
        if ("incandescent".equals(r.getLightingType())) {
            suggestions.add(new Suggestion(
                "Switching to LED lighting uses 83% less electricity than incandescent bulbs",
                (int)(res.getEnergy().getCo2() * 0.08), (int)(50 * 5 * r.getLightingHoursPerDay() * 30 / 1000 * ELEC_RATE * 12), "energy"));
        }

        // ── Food suggestions ────────────────────────────────────────────
        if (r.getRedMeatMealsPerWeek() >= 2) {
            int saveCo2 = (int)(2 * RED_MEAT_CO2 * 52);
            suggestions.add(new Suggestion(
                "Replacing 2 red meat meals/week with dal/paneer saves " + saveCo2 + " kg CO₂/year",
                saveCo2, 0, "food"));
        }
        if (r.getFastFoodOrdersPerWeek() >= 3) {
            int saveCo2 = (int)(2 * FAST_FOOD_CO2 * 52);
            suggestions.add(new Suggestion(
                "Cutting 2 fast food orders/week saves " + saveCo2 + " kg CO₂ and reduces packaging waste",
                saveCo2, 500 * 12, "food"));
        }
        if (r.getHomeCookedPercent() < 50) {
            suggestions.add(new Suggestion(
                "Home cooking 5 days/week reduces food emissions by ~30% vs eating out",
                (int)(res.getFood().getCo2() * 0.2), 0, "food"));
        }
        if (r.getFoodWaste() > 50) {
            suggestions.add(new Suggestion(
                "Reducing food waste through meal planning can cut your diet footprint by 15%",
                (int)(res.getFood().getCo2() * 0.15), 0, "food"));
        }

        // ── Shopping suggestions ────────────────────────────────────────
        if (r.isFastFashion()) {
            int saveCo2 = (int)((r.getClothingSpend() / 1000.0) * (CLOTH_FAST - CLOTH_SUST) * 12);
            suggestions.add(new Suggestion(
                "Choosing sustainable brands over fast fashion saves ~" + saveCo2 + " kg CO₂/year",
                saveCo2, 0, "shopping"));
        }
        if (!r.isBuyRefurbished() && r.getElectronicsSpend() > 2000) {
            int saveCo2 = (int)((r.getElectronicsSpend() / 1000.0) * (ELEC_NEW - ELEC_REFURB) * 12);
            suggestions.add(new Suggestion(
                "Buying refurbished electronics saves ~" + saveCo2 + " kg CO₂/year and is budget-friendly",
                saveCo2, 0, "shopping"));
        }
        if (!r.isCarryOwnBag() && r.getPlasticBagsPerWeek() > 3) {
            suggestions.add(new Suggestion(
                "Carrying your own bag eliminates " + (r.getPlasticBagsPerWeek() * 52) + " plastic bags/year",
                (int)(r.getPlasticBagsPerWeek() * PLASTIC_BAG_CO2 * 52), 0, "shopping"));
        }
        if (r.getPlasticBottlesPerWeek() > 5) {
            suggestions.add(new Suggestion(
                "Using a reusable bottle eliminates " + (r.getPlasticBottlesPerWeek() * 52) + " plastic bottles/year",
                (int)(r.getPlasticBottlesPerWeek() * PLASTIC_BOTTLE_CO2 * 52), 0, "shopping"));
        }

        // Sort by CO₂ impact descending, take top 6
        suggestions.sort((a, b) -> b.getSavingsCo2() - a.getSavingsCo2());
        if (suggestions.size() > 6) {
            suggestions = new ArrayList<>(suggestions.subList(0, 6));
        }

        return suggestions;
    }
}
