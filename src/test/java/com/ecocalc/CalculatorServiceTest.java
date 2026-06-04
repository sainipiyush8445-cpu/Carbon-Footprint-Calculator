package com.ecocalc;

import com.ecocalc.model.FootprintRequest;
import com.ecocalc.model.FootprintResult;
import com.ecocalc.service.CalculatorService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorServiceTest {

    private final CalculatorService service = new CalculatorService();

    @Test
    void defaultInputsShouldReturnValidResult() {
        FootprintRequest req = new FootprintRequest();
        FootprintResult result = service.calculate(req);

        assertTrue(result.getTotal() >= 0, "Total should be non-negative");
        assertNotNull(result.getTransportation());
        assertNotNull(result.getEnergy());
        assertNotNull(result.getFood());
        assertNotNull(result.getShopping());
        assertNotNull(result.getOverallGrade());
        assertNotNull(result.getBenchmarks());
        assertNotNull(result.getBadges());
        assertNotNull(result.getSuggestions());
        assertEquals(6, result.getBadges().size(), "Should always return 6 badges");
    }

    @Test
    void minimalLifestyleShouldScoreWell() {
        FootprintRequest req = new FootprintRequest();
        // No car, no bike, uses metro
        req.setUsesCar(false);
        req.setUsesBikeScooter(false);
        req.setMetroKmPerDay(10);
        req.setMetroDaysPerWeek(5);
        req.setFlightsPerYear(0);
        req.setBicycleKmPerDay(5);
        req.setWfhDaysPerWeek(2);

        // Minimal energy
        req.setAcHoursPerDay(0);
        req.setLightingType("led");
        req.setLightingHoursPerDay(4);
        req.setHasSolarPanels(true);
        req.setSolarCapacityKw(3);
        req.setCookingType("induction");
        req.setCookingHoursPerDay(1.5);

        // Vegan diet
        req.setDietType("vegan");
        req.setRedMeatMealsPerWeek(0);
        req.setChickenMealsPerWeek(0);
        req.setFishMealsPerWeek(0);
        req.setDairyServingsPerDay(0);
        req.setPrimaryStaple("roti");
        req.setFastFoodOrdersPerWeek(0);
        req.setFoodWaste(10);
        req.setBuyLocal(true);
        req.setHomeCookedPercent(90);
        req.setBottledWater(false);

        // Minimal shopping
        req.setClothingSpend(500);
        req.setFastFashion(false);
        req.setElectronicsSpend(0);
        req.setGeneralGoodsSpend(500);
        req.setPlasticBagsPerWeek(0);
        req.setPlasticBottlesPerWeek(0);
        req.setRecyclingHabit("always");
        req.setCarryOwnBag(true);

        FootprintResult result = service.calculate(req);

        assertTrue(result.getTotal() < 3000,
            "Minimal lifestyle should be under 3000 kg, got: " + result.getTotal());
        assertTrue(result.getTransportation().getScore() > 50);
        assertTrue(result.getFood().getScore() > 50);
    }

    @Test
    void heavyLifestyleShouldScorePoorly() {
        FootprintRequest req = new FootprintRequest();
        req.setUsesCar(true);
        req.setCarFuelType("diesel");
        req.setCarKmPerDay(100);
        req.setCarMileage(10);
        req.setFlightsPerYear(15);
        req.setAvgFlightDistanceKm(3000);

        req.setAcHoursPerDay(12);
        req.setAcStarRating(1);
        req.setAcTonnage(2.0);
        req.setTvHoursPerDay(6);
        req.setLaptopHoursPerDay(10);
        req.setLightingType("incandescent");
        req.setLightingHoursPerDay(10);
        req.setGeyserHoursPerDay(2);
        req.setCookingType("lpg");
        req.setCookingHoursPerDay(3);

        req.setDietType("heavy");
        req.setRedMeatMealsPerWeek(7);
        req.setChickenMealsPerWeek(7);
        req.setFishMealsPerWeek(3);
        req.setDairyServingsPerDay(4);
        req.setPrimaryStaple("rice");
        req.setFastFoodOrdersPerWeek(7);
        req.setFoodWaste(80);
        req.setHomeCookedPercent(20);
        req.setBottledWater(true);

        req.setClothingSpend(8000);
        req.setFastFashion(true);
        req.setElectronicsSpend(5000);
        req.setGeneralGoodsSpend(10000);
        req.setPlasticBagsPerWeek(15);
        req.setPlasticBottlesPerWeek(14);
        req.setRecyclingHabit("never");
        req.setOnlineOrdersPerMonth(20);

        FootprintResult result = service.calculate(req);

        assertTrue(result.getTotal() > 10000,
            "Heavy lifestyle should exceed 10000 kg, got: " + result.getTotal());
        assertEquals("F", result.getOverallGrade(),
            "Heavy lifestyle should get grade F");
    }

    @Test
    void badgesShouldReflectScores() {
        FootprintRequest req = new FootprintRequest();
        // Very minimal = high scores
        req.setDietType("vegan");
        req.setPrimaryStaple("roti");
        req.setHomeCookedPercent(100);
        req.setRecyclingHabit("always");
        req.setCarryOwnBag(true);

        FootprintResult result = service.calculate(req);

        long earnedCount = result.getBadges().stream().filter(b -> b.isEarned()).count();
        assertTrue(earnedCount >= 2,
            "Minimal lifestyle should earn at least 2 badges, got: " + earnedCount);

        // Verify benchmarks
        assertEquals(1900, result.getBenchmarks().getIndia());
        assertEquals(4800, result.getBenchmarks().getWorld());
        assertEquals(2300, result.getBenchmarks().getParis());
    }

    @Test
    void suggestionsAreContextual() {
        FootprintRequest req = new FootprintRequest();
        req.setUsesCar(true);
        req.setCarKmPerDay(50);
        req.setCarMileage(12);
        req.setCarFuelType("petrol");
        req.setCarpoolPassengers(1);
        req.setRedMeatMealsPerWeek(5);
        req.setFastFashion(true);
        req.setClothingSpend(5000);
        req.setAcHoursPerDay(8);

        FootprintResult result = service.calculate(req);

        assertFalse(result.getSuggestions().isEmpty(), "Should have suggestions");
        assertTrue(result.getSuggestions().size() <= 6, "Max 6 suggestions");
        // Should have transport suggestion since car is used heavily
        boolean hasTransport = result.getSuggestions().stream()
            .anyMatch(s -> "transportation".equals(s.getCategory()));
        assertTrue(hasTransport, "Should suggest transport improvements");
    }
}
