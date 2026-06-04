$body = @{
    usesCar = $true; carFuelType = "petrol"; carKmPerDay = 30; carMileage = 15
    usesBikeScooter = $false; bikeScooterFuelType = "petrol"; bikeScooterKmPerDay = 0; bikeScooterMileage = 40
    busKmPerDay = 0; busDaysPerWeek = 0; metroKmPerDay = 0; metroDaysPerWeek = 0
    flightsPerYear = 2; avgFlightDistanceKm = 1500; bicycleKmPerDay = 0
    carpoolPassengers = 1; wfhDaysPerWeek = 0
    acHoursPerDay = 4; acStarRating = 3; acTonnage = 1.5
    fridgeType = "double"; fridgeStarRating = 3
    washingLoadsPerWeek = 3; washingHotWater = $false
    tvHoursPerDay = 3; laptopHoursPerDay = 6
    lightingType = "led"; lightingHoursPerDay = 6
    geyserHoursPerDay = 0.5; geyserType = "electric"
    cookingType = "lpg"; cookingHoursPerDay = 2
    hasSolarPanels = $false; solarCapacityKw = 0; monthlyElectricityBill = 2000
    dietType = "moderate"; redMeatMealsPerWeek = 1; chickenMealsPerWeek = 3
    fishMealsPerWeek = 1; dairyServingsPerDay = 2; primaryStaple = "rice"
    fastFoodOrdersPerWeek = 2; foodWaste = 30; buyLocal = $false
    homeCookedPercent = 70; bottledWater = $false
    clothingSpend = 2000; fastFashion = $true
    electronicsSpend = 1000; buyRefurbished = $false
    generalGoodsSpend = 3000; plasticBagsPerWeek = 5; plasticBottlesPerWeek = 7
    recyclingHabit = "sometimes"; onlineOrdersPerMonth = 5; carryOwnBag = $false
} | ConvertTo-Json -Depth 3

$result = Invoke-RestMethod -Uri 'http://localhost:8080/api/calculate' -Method Post -ContentType 'application/json' -Body $body
$result | ConvertTo-Json -Depth 3
