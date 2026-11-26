# ⚡ VoltBill — Electric Bill Calculator (INR ₹)

[![Java](https://img.shields.io/badge/Java-17-orange?logo=java)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?logo=spring-boot)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apache-maven)](https://maven.apache.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Render](https://img.shields.io/badge/Deployed%20on-Render-46E3B7?logo=render)](https://voltbill-electric-calculator.onrender.com)

> **GitHub Repository:** https://github.com/vvce25cse0742-rgb/java-electrical-bill-calculator
>
> **🌐 Live Web App (Render):** https://voltbill-electric-calculator.onrender.com
>
> **Local Web App:** http://localhost:8080 _(run `mvn spring-boot:run` to start locally)_

---

A full-stack Java web application that calculates itemized monthly electricity bills in **Indian Rupees (₹)** across **6 progressive tariff slabs**, sanctioned load fixed charges, and electricity duty/tax — with interactive range sliders and 4 quick sample presets.

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web | Spring Web (MVC) |
| Templating | Thymeleaf |
| Validation | Spring Bean Validation (Jakarta) |
| Testing | JUnit 5 + Spring MockMvc |
| Build | Apache Maven 3.9 |

## 📊 Tariff Schedule (Indian Rupees ₹)

| Connection Type | Fixed Charge / kW | 0–50 kWh | 51–100 kWh | 101–200 kWh | 201–300 kWh | 301–500 kWh | 501+ kWh |
|---|---|---|---|---|---|---|---|
| **Residential** | ₹50.00 | ₹3.50 | ₹4.50 | ₹6.00 | ₹7.50 | ₹9.00 | ₹10.50 |
| **Commercial** | ₹120.00 | ₹6.50 | ₹7.50 | ₹8.50 | ₹9.50 | ₹11.00 | ₹12.50 |
| **Industrial** | ₹180.00 | ₹7.00 | ₹8.00 | ₹9.00 | ₹10.00 | ₹11.50 | ₹13.00 |

## 🗂️ Project Structure

```
java-electrical-bill-calculator/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/electricbill/
    │   │   ├── ElectricBillApplication.java       # Entry point
    │   │   ├── controller/BillController.java      # Spring MVC controller
    │   │   ├── model/
    │   │   │   ├── BillRequest.java               # Validated input model
    │   │   │   ├── BillBreakdown.java             # Full itemized result
    │   │   │   ├── SlabBreakdown.java             # Per-slab line item
    │   │   │   └── ConnectionType.java            # RESIDENTIAL / COMMERCIAL / INDUSTRIAL
    │   │   └── service/BillCalculatorService.java # 6-slab INR tariff engine
    │   └── resources/
    │       ├── application.properties
    │       ├── templates/index.html               # Thymeleaf UI + sliders
    │       └── static/css/style.css               # Responsive modern CSS
    └── test/
        └── java/com/electricbill/
            ├── controller/BillControllerTest.java  # 4 MockMvc tests
            └── service/BillCalculatorServiceTest.java # 5 unit tests
```

## ▶️ Run the Application

```powershell
# 1. Clone the repository
git clone https://github.com/vvce25cse0742-rgb/java-electrical-bill-calculator.git
cd java-electrical-bill-calculator

# 2. Build & run (requires Java 17 + Maven)
mvn spring-boot:run

# 3. Open in browser
start http://localhost:8080
```

## 🧪 Run Tests

```powershell
mvn test
```

> **9/9 tests pass** — `BillCalculatorServiceTest` (5 tests) + `BillControllerTest` (4 tests)

## ☁️ Deploy to the Cloud (Free)

| Platform | Steps |
|---|---|
| **Render** | New Web Service → connect this repo → Runtime: Docker or Java → Start command: `java -jar target/electric-bill-calculator-1.0.0.jar` |
| **Railway** | New Project → Deploy from GitHub Repo → auto-detected as Java/Maven |
| **Fly.io** | `flyctl launch` → `flyctl deploy` |

## 📄 License

MIT © 2026 vvce25cse0742-rgb
