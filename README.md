# Smart RGB Table Lamp Server 💡

> 🇷🇺 **[Читать на русском](README_RU.md)**

Secure Java-based backend server for a smart 2-channel RGB lamp with a built-in web interface. The server manages real-time LED colors, fade transitions, and saved lighting presets, communicating directly with microcontroller-based hardware (ESP32/Arduino).

---

## ✨ Key Features

* **Dual-Channel RGB Control:** Independent control of two LED channels (`R`, `G`, `B` values and smooth fade transition duration in milliseconds) via a built-in responsive Web UI.
* **Saved Lighting Presets (Modes):** Save current two-channel color combinations to PostgreSQL, preview them as gradient buttons in the UI, apply presets in one click, or delete unused ones.
* **Hardware Integration:** Real-time communication with ESP32/Arduino controllers via HTTP client (`WebClient`) and status synchronization.
* **Role-Based Security:** Secured web interface and REST endpoints powered by Spring Security.
* **API Documentation & Validation:** Built-in OpenAPI/Swagger UI documentation and structured validation error responses.

---

<p style="text-align: center;">
  <img src="assets/demonstration.gif" width="600" alt="RGB Lamp Web UI Demo">
</p>

## 🛠 Tech Stack

| Category | Technologies |
| :--- | :--- |
| **Language** | Java 21 (Records, Stream API) |
| **Framework** | Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Security, Validation) |
| **Database & Migrations** | PostgreSQL 15, Flyway / Liquibase |
| **Mapping & Docs** | MapStruct, Lombok, Springdoc OpenAPI (Swagger) |
| **Testing** | JUnit 5, Mockito, MockMvc (`@WebMvcTest`), Testcontainers (PostgreSQL) |
| **DevOps** | Docker, Docker Compose |

---


## 🚀 Quick Start (Docker)

You don't need to install Java or Maven on your system. The entire infrastructure can be launched with a single command.

1. **Clone the repository** and navigate to the project root.
2. **Create a `.env` file** based on the template:
   ```bash
   cp .env.example .env
   ```
3. **Configure environment variables:** Open `.env` and fill in your database credentials and application password (`DEF_PASS`).
4. **Run the application** via Docker Compose:
   ```bash
   docker compose up --build -d
   ```
5. **Open your browser** and navigate to:
   * Web UI: `http://localhost:8080`
   * Swagger API Docs: `http://localhost:8080/swagger-ui.html`

---

## 📡 API Overview

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/lamp` | Render the main web control panel. |
| `POST` | `/api/lamp/{lampId}` | Update RGB color and fade time for channel `1` or `2`. |
| `GET` | `/api/lamp/status` | Fetch current hardware connection status and channel states. |
| `GET` | `/api/modes` | Retrieve all saved two-channel lighting presets. |
| `POST` | `/api/modes` | Save the current two-channel configuration as a new preset. |
| `DELETE` | `/api/modes/{id}` | Delete a saved preset by ID. |

---

## 🔌 Microcontroller Firmware (ESP32)

The firmware source code for the microcontroller is located in the [`firmware/iot-rgb-server-wifi-lamp-pet-doce`](firmware/iot-rgb-server-wifi-lamp-pet-doce) directory.

1. Open `iot-rgb-server-wifi-lamp-pet-doce.ino` in **Arduino IDE** (or PlatformIO).
2. Create a `secrets.h` file based on `secrets.example.h` in the same folder and fill in your Wi-Fi credentials (SSID and password).
3. Flash your **ESP32** board and make sure its IP address matches the target host configured in the server settings (`.env` / `application.yml`).


## 🧪 Running Tests

The project includes unit tests (service & controller layers) and integration tests using Testcontainers *(requires a running Docker daemon)*:

```bash
./mvnw test
```
