# VoltBill — Electric Bill Calculator (INR ₹)

Full-stack Java 17 Spring Boot web application for calculating itemized electricity bills in **Indian Rupees (₹)** across **6 progressive tariff slabs**, sanctioned load fixed charges, and electricity duty/tax.

## Tech Stack
- **Java 17**, **Maven**
- **Spring Boot 3.2.5** (`spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`)
- **Thymeleaf** + interactive range sliders & modern responsive CSS (`src/main/resources/static/css/style.css`)
- **JUnit 5** & **Spring MockMvc** (`spring-boot-starter-test`)

## Tariff Schedule (Indian Rupees ₹)
| Connection Type | Fixed Charge | 0–50 kWh | 51–100 kWh | 101–200 kWh | 201–300 kWh | 301–500 kWh | 501+ kWh |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **Residential** | ₹50.00 / kW | ₹3.50 | ₹4.50 | ₹6.00 | ₹7.50 | ₹9.00 | ₹10.50 |
| **Commercial** | ₹120.00 / kW | ₹6.50 | ₹7.50 | ₹8.50 | ₹9.50 | ₹11.00 | ₹12.50 |
| **Industrial** | ₹180.00 / kW | ₹7.00 | ₹8.00 | ₹9.00 | ₹10.00 | ₹11.50 | ₹13.00 |

## Run Tests
```powershell
mvn test
```

## Run the Web Application
```powershell
mvn spring-boot:run
```
Then open http://localhost:8080 in your browser.
