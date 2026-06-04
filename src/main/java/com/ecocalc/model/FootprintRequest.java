package com.ecocalc.model;

/**
 * Request POJO for the EcoCalc v2 Carbon Footprint Calculator.
 * All fields map 1:1 to the frontend form with sensible defaults.
 */
public class FootprintRequest {

    // ── Transportation ──────────────────────────────────────────────────
    private String carFuelType = "petrol";          // petrol|diesel|cng|electric|hybrid
    private int carKmPerDay = 0;                    // 0-200
    private int carMileage = 15;                    // 5-30 km/L
    private boolean usesCar = false;

    private String bikeScooterFuelType = "petrol";  // petrol|electric
    private int bikeScooterKmPerDay = 0;
    private int bikeScooterMileage = 40;            // 20-60
    private boolean usesBikeScooter = false;

    private int busKmPerDay = 0;
    private int busDaysPerWeek = 0;                 // 0-7
    private int metroKmPerDay = 0;
    private int metroDaysPerWeek = 0;               // 0-7

    private int flightsPerYear = 0;                 // 0-20
    private int avgFlightDistanceKm = 1000;         // 500-5000

    private int bicycleKmPerDay = 0;
    private int carpoolPassengers = 1;              // 1-5, 1 = no carpool
    private int wfhDaysPerWeek = 0;                 // 0-5

    // ── Energy ──────────────────────────────────────────────────────────
    private double acHoursPerDay = 0;               // 0-24
    private int acStarRating = 3;                   // 1-5
    private double acTonnage = 1.5;                 // 1.0 / 1.5 / 2.0

    private String fridgeType = "single";           // single|double|none
    private int fridgeStarRating = 3;               // 1-5

    private int washingLoadsPerWeek = 0;            // 0-14
    private boolean washingHotWater = false;

    private double tvHoursPerDay = 0;
    private double laptopHoursPerDay = 0;

    private String lightingType = "led";            // led|cfl|incandescent
    private double lightingHoursPerDay = 0;

    private double geyserHoursPerDay = 0;
    private String geyserType = "electric";         // electric|gas

    private String cookingType = "lpg";             // lpg|induction|electric
    private double cookingHoursPerDay = 0;

    private boolean hasSolarPanels = false;
    private double solarCapacityKw = 0;             // 0-10
    private int monthlyElectricityBill = 0;         // ₹ 0-20000

    // ── Food ────────────────────────────────────────────────────────────
    private String dietType = "moderate";           // vegan|vegetarian|moderate|heavy
    private int redMeatMealsPerWeek = 0;            // 0-14
    private int chickenMealsPerWeek = 0;            // 0-14
    private int fishMealsPerWeek = 0;               // 0-14
    private int dairyServingsPerDay = 2;            // 0-6
    private String primaryStaple = "roti";          // rice|roti
    private int fastFoodOrdersPerWeek = 0;          // 0-14
    private int foodWaste = 33;                     // 0-100 slider
    private boolean buyLocal = false;
    private int homeCookedPercent = 80;              // 0-100
    private boolean bottledWater = false;

    // ── Shopping ────────────────────────────────────────────────────────
    private int clothingSpend = 0;                  // ₹/month
    private boolean fastFashion = false;
    private int electronicsSpend = 0;               // ₹/month
    private boolean buyRefurbished = false;
    private int generalGoodsSpend = 0;              // ₹/month
    private int plasticBagsPerWeek = 0;             // 0-20
    private int plasticBottlesPerWeek = 0;          // 0-20
    private String recyclingHabit = "sometimes";    // never|sometimes|always
    private int onlineOrdersPerMonth = 0;           // 0-30
    private boolean carryOwnBag = false;

    // ── Getters & Setters ───────────────────────────────────────────────

    public String getCarFuelType() { return carFuelType; }
    public void setCarFuelType(String carFuelType) { this.carFuelType = carFuelType; }

    public int getCarKmPerDay() { return carKmPerDay; }
    public void setCarKmPerDay(int carKmPerDay) { this.carKmPerDay = carKmPerDay; }

    public int getCarMileage() { return carMileage; }
    public void setCarMileage(int carMileage) { this.carMileage = carMileage; }

    public boolean isUsesCar() { return usesCar; }
    public void setUsesCar(boolean usesCar) { this.usesCar = usesCar; }

    public String getBikeScooterFuelType() { return bikeScooterFuelType; }
    public void setBikeScooterFuelType(String bikeScooterFuelType) { this.bikeScooterFuelType = bikeScooterFuelType; }

    public int getBikeScooterKmPerDay() { return bikeScooterKmPerDay; }
    public void setBikeScooterKmPerDay(int bikeScooterKmPerDay) { this.bikeScooterKmPerDay = bikeScooterKmPerDay; }

    public int getBikeScooterMileage() { return bikeScooterMileage; }
    public void setBikeScooterMileage(int bikeScooterMileage) { this.bikeScooterMileage = bikeScooterMileage; }

    public boolean isUsesBikeScooter() { return usesBikeScooter; }
    public void setUsesBikeScooter(boolean usesBikeScooter) { this.usesBikeScooter = usesBikeScooter; }

    public int getBusKmPerDay() { return busKmPerDay; }
    public void setBusKmPerDay(int busKmPerDay) { this.busKmPerDay = busKmPerDay; }

    public int getBusDaysPerWeek() { return busDaysPerWeek; }
    public void setBusDaysPerWeek(int busDaysPerWeek) { this.busDaysPerWeek = busDaysPerWeek; }

    public int getMetroKmPerDay() { return metroKmPerDay; }
    public void setMetroKmPerDay(int metroKmPerDay) { this.metroKmPerDay = metroKmPerDay; }

    public int getMetroDaysPerWeek() { return metroDaysPerWeek; }
    public void setMetroDaysPerWeek(int metroDaysPerWeek) { this.metroDaysPerWeek = metroDaysPerWeek; }

    public int getFlightsPerYear() { return flightsPerYear; }
    public void setFlightsPerYear(int flightsPerYear) { this.flightsPerYear = flightsPerYear; }

    public int getAvgFlightDistanceKm() { return avgFlightDistanceKm; }
    public void setAvgFlightDistanceKm(int avgFlightDistanceKm) { this.avgFlightDistanceKm = avgFlightDistanceKm; }

    public int getBicycleKmPerDay() { return bicycleKmPerDay; }
    public void setBicycleKmPerDay(int bicycleKmPerDay) { this.bicycleKmPerDay = bicycleKmPerDay; }

    public int getCarpoolPassengers() { return carpoolPassengers; }
    public void setCarpoolPassengers(int carpoolPassengers) { this.carpoolPassengers = carpoolPassengers; }

    public int getWfhDaysPerWeek() { return wfhDaysPerWeek; }
    public void setWfhDaysPerWeek(int wfhDaysPerWeek) { this.wfhDaysPerWeek = wfhDaysPerWeek; }

    public double getAcHoursPerDay() { return acHoursPerDay; }
    public void setAcHoursPerDay(double acHoursPerDay) { this.acHoursPerDay = acHoursPerDay; }

    public int getAcStarRating() { return acStarRating; }
    public void setAcStarRating(int acStarRating) { this.acStarRating = acStarRating; }

    public double getAcTonnage() { return acTonnage; }
    public void setAcTonnage(double acTonnage) { this.acTonnage = acTonnage; }

    public String getFridgeType() { return fridgeType; }
    public void setFridgeType(String fridgeType) { this.fridgeType = fridgeType; }

    public int getFridgeStarRating() { return fridgeStarRating; }
    public void setFridgeStarRating(int fridgeStarRating) { this.fridgeStarRating = fridgeStarRating; }

    public int getWashingLoadsPerWeek() { return washingLoadsPerWeek; }
    public void setWashingLoadsPerWeek(int washingLoadsPerWeek) { this.washingLoadsPerWeek = washingLoadsPerWeek; }

    public boolean isWashingHotWater() { return washingHotWater; }
    public void setWashingHotWater(boolean washingHotWater) { this.washingHotWater = washingHotWater; }

    public double getTvHoursPerDay() { return tvHoursPerDay; }
    public void setTvHoursPerDay(double tvHoursPerDay) { this.tvHoursPerDay = tvHoursPerDay; }

    public double getLaptopHoursPerDay() { return laptopHoursPerDay; }
    public void setLaptopHoursPerDay(double laptopHoursPerDay) { this.laptopHoursPerDay = laptopHoursPerDay; }

    public String getLightingType() { return lightingType; }
    public void setLightingType(String lightingType) { this.lightingType = lightingType; }

    public double getLightingHoursPerDay() { return lightingHoursPerDay; }
    public void setLightingHoursPerDay(double lightingHoursPerDay) { this.lightingHoursPerDay = lightingHoursPerDay; }

    public double getGeyserHoursPerDay() { return geyserHoursPerDay; }
    public void setGeyserHoursPerDay(double geyserHoursPerDay) { this.geyserHoursPerDay = geyserHoursPerDay; }

    public String getGeyserType() { return geyserType; }
    public void setGeyserType(String geyserType) { this.geyserType = geyserType; }

    public String getCookingType() { return cookingType; }
    public void setCookingType(String cookingType) { this.cookingType = cookingType; }

    public double getCookingHoursPerDay() { return cookingHoursPerDay; }
    public void setCookingHoursPerDay(double cookingHoursPerDay) { this.cookingHoursPerDay = cookingHoursPerDay; }

    public boolean isHasSolarPanels() { return hasSolarPanels; }
    public void setHasSolarPanels(boolean hasSolarPanels) { this.hasSolarPanels = hasSolarPanels; }

    public double getSolarCapacityKw() { return solarCapacityKw; }
    public void setSolarCapacityKw(double solarCapacityKw) { this.solarCapacityKw = solarCapacityKw; }

    public int getMonthlyElectricityBill() { return monthlyElectricityBill; }
    public void setMonthlyElectricityBill(int monthlyElectricityBill) { this.monthlyElectricityBill = monthlyElectricityBill; }

    public String getDietType() { return dietType; }
    public void setDietType(String dietType) { this.dietType = dietType; }

    public int getRedMeatMealsPerWeek() { return redMeatMealsPerWeek; }
    public void setRedMeatMealsPerWeek(int redMeatMealsPerWeek) { this.redMeatMealsPerWeek = redMeatMealsPerWeek; }

    public int getChickenMealsPerWeek() { return chickenMealsPerWeek; }
    public void setChickenMealsPerWeek(int chickenMealsPerWeek) { this.chickenMealsPerWeek = chickenMealsPerWeek; }

    public int getFishMealsPerWeek() { return fishMealsPerWeek; }
    public void setFishMealsPerWeek(int fishMealsPerWeek) { this.fishMealsPerWeek = fishMealsPerWeek; }

    public int getDairyServingsPerDay() { return dairyServingsPerDay; }
    public void setDairyServingsPerDay(int dairyServingsPerDay) { this.dairyServingsPerDay = dairyServingsPerDay; }

    public String getPrimaryStaple() { return primaryStaple; }
    public void setPrimaryStaple(String primaryStaple) { this.primaryStaple = primaryStaple; }

    public int getFastFoodOrdersPerWeek() { return fastFoodOrdersPerWeek; }
    public void setFastFoodOrdersPerWeek(int fastFoodOrdersPerWeek) { this.fastFoodOrdersPerWeek = fastFoodOrdersPerWeek; }

    public int getFoodWaste() { return foodWaste; }
    public void setFoodWaste(int foodWaste) { this.foodWaste = foodWaste; }

    public boolean isBuyLocal() { return buyLocal; }
    public void setBuyLocal(boolean buyLocal) { this.buyLocal = buyLocal; }

    public int getHomeCookedPercent() { return homeCookedPercent; }
    public void setHomeCookedPercent(int homeCookedPercent) { this.homeCookedPercent = homeCookedPercent; }

    public boolean isBottledWater() { return bottledWater; }
    public void setBottledWater(boolean bottledWater) { this.bottledWater = bottledWater; }

    public int getClothingSpend() { return clothingSpend; }
    public void setClothingSpend(int clothingSpend) { this.clothingSpend = clothingSpend; }

    public boolean isFastFashion() { return fastFashion; }
    public void setFastFashion(boolean fastFashion) { this.fastFashion = fastFashion; }

    public int getElectronicsSpend() { return electronicsSpend; }
    public void setElectronicsSpend(int electronicsSpend) { this.electronicsSpend = electronicsSpend; }

    public boolean isBuyRefurbished() { return buyRefurbished; }
    public void setBuyRefurbished(boolean buyRefurbished) { this.buyRefurbished = buyRefurbished; }

    public int getGeneralGoodsSpend() { return generalGoodsSpend; }
    public void setGeneralGoodsSpend(int generalGoodsSpend) { this.generalGoodsSpend = generalGoodsSpend; }

    public int getPlasticBagsPerWeek() { return plasticBagsPerWeek; }
    public void setPlasticBagsPerWeek(int plasticBagsPerWeek) { this.plasticBagsPerWeek = plasticBagsPerWeek; }

    public int getPlasticBottlesPerWeek() { return plasticBottlesPerWeek; }
    public void setPlasticBottlesPerWeek(int plasticBottlesPerWeek) { this.plasticBottlesPerWeek = plasticBottlesPerWeek; }

    public String getRecyclingHabit() { return recyclingHabit; }
    public void setRecyclingHabit(String recyclingHabit) { this.recyclingHabit = recyclingHabit; }

    public int getOnlineOrdersPerMonth() { return onlineOrdersPerMonth; }
    public void setOnlineOrdersPerMonth(int onlineOrdersPerMonth) { this.onlineOrdersPerMonth = onlineOrdersPerMonth; }

    public boolean isCarryOwnBag() { return carryOwnBag; }
    public void setCarryOwnBag(boolean carryOwnBag) { this.carryOwnBag = carryOwnBag; }
}
