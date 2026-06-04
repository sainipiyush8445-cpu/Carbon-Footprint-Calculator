<<<<<<< HEAD
# 🌿 EcoCalc — Carbon Footprint Calculator for India

A **Spring Boot** web application that calculates your annual carbon footprint based on your lifestyle — transportation, home energy, food habits, and shopping. Built with **India-specific emission factors** from IPCC, BEE India, CEA, and MoEFCC.

---

## 📸 Features

- 🚗 **Transportation** — Car, Bike/Scooter, Bus, Metro, Flight, Bicycle
- 🏠 **Home Energy** — AC, Fridge, Geyser, Cooking, Solar Panels, Electricity Bill
- 🍽️ **Food & Diet** — Vegan to Meat Lover, meal tracking, food waste
- 🛍️ **Shopping & Lifestyle** — Clothing, Electronics, Plastic usage, Recycling
- 📊 **Results Dashboard** — CO₂ breakdown, grade badge, trees needed, offset cost
- 🏆 **Achievements & Badges** — Personalized eco-recommendations
- 🇮🇳 **India-Localized** — Grid factor 0.82 kg CO₂/kWh, INR pricing, local fuel rates

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3.5 |
| REST API | Spring Web (MVC) |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Charts | Canvas API (custom donut + score rings) |
| Build Tool | Maven |

---

## 📁 Project Structure

```
carbonfootprint/
├── pom.xml                          # Maven dependencies & build config
├── mvnw / mvnw.cmd                  # Maven wrapper scripts
├── src/
│   ├── main/
│   │   ├── java/com/ecocalc/
│   │   │   ├── EcoCalcApplication.java          # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   └── CalculatorController.java    # REST API endpoint
│   │   │   ├── model/
│   │   │   │   ├── FootprintRequest.java        # Input POJO (all form fields)
│   │   │   │   └── FootprintResult.java         # Output POJO (scores, badges)
│   │   │   └── service/
│   │   │       └── CalculatorService.java       # Core calculation logic
│   │   └── resources/
│   │       ├── application.properties           # Server config (port 8080)
│   │       └── static/
│   │           ├── index.html                   # Single-page frontend (4-step wizard)
│   │           ├── css/style.css                # All styling
│   │           └── js/
│   │               ├── app.js                   # Form logic & API calls
│   │               └── charts.js                # Donut chart & score rings
│   └── test/
│       └── java/com/ecocalc/
│           └── CalculatorServiceTest.java       # Unit tests
└── test-api.ps1                     # PowerShell script to test the API
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven (or use the included `mvnw` wrapper — no install needed)

### Run the Application

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/carbonfootprint.git
cd carbonfootprint

# Run with Maven wrapper (no Maven install needed)
./mvnw spring-boot:run          # Mac/Linux
mvnw.cmd spring-boot:run        # Windows
```

Open your browser and go to: **http://localhost:8080**

### Build a JAR

```bash
./mvnw clean package
java -jar target/carbon-footprint-calculator-1.0.0.jar
```

---

## 🔌 API

### POST `/api/calculate`

**Request Body (JSON):**
```json
{
  "carFuelType": "petrol",
  "carKmPerDay": 30,
  "carMileage": 15,
  "usesCar": true,
  "dietType": "vegetarian",
  "acHoursPerDay": 6,
  "acStarRating": 3,
  "monthlyElectricityBill": 1500
}
```

**Response:**
```json
{
  "totalCo2": 2840.5,
  "grade": "B",
  "treesNeeded": 142,
  "transportation": { "co2": 1200.0, "score": 65 },
  "energy": { "co2": 980.5, "score": 72 },
  "food": { "co2": 460.0, "score": 80 },
  "shopping": { "co2": 200.0, "score": 88 },
  "badges": [...],
  "suggestions": [...]
}
```

You can also test the API using the included PowerShell script:
```powershell
.\test-api.ps1
```

---

## 🇮🇳 India-Specific Emission Factors

| Factor | Value | Source |
|---|---|---|
| Grid Emission | 0.82 kg CO₂/kWh | CEA India |
| Petrol | 2.3 kg CO₂/litre | IPCC |
| Diesel | 2.68 kg CO₂/litre | IPCC |
| CNG | 1.5 kg CO₂/kg | MoEFCC |
| Bus | 0.027 kg CO₂/km | BEE India |
| Metro | 0.018 kg CO₂/km | BEE India |
| Flight | 0.255 kg CO₂/km | IPCC |

---

## 🧪 Running Tests

```bash
./mvnw test
```

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

> Made with 💚 for a greener India
=======
# Carbon-Footprint-Calculator
India-localized carbon footprint calculator built with Spring Boot. Track your transport, energy, food &amp; shopping habits across a 4-step wizard and get your CO₂ score, grade badge, and personalized eco-tips to reduce your impact.
>>>>>>> f29befc0e3d7d2745b4addb9acaa80fb61c6507c
