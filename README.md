# 🌿 FarmSense — Spring Boot Backend

**AI-Powered Crop Advisory Backend** built with Java Spring Boot.

This is a beginner-friendly Spring Boot project that provides REST APIs for:
- 🔐 User authentication (signup, login, JWT tokens)
- 🌾 Produce management (add, list, delete crops)
- 🔬 AI crop disease diagnosis (image analysis)
- 🌤️ Weather data (OpenWeatherMap)
- 🧪 AI soil analysis
- 📈 AI yield prediction
- 💡 AI farming advisory
- 📊 AI market insights
- 📋 AI 7-day task calendar

## 📁 Project Structure

```
src/main/java/com/farmsense/
├── FarmSenseApplication.java      ← Main class (starts the app)
├── config/
│   ├── WebConfig.java             ← CORS configuration
│   └── SecurityConfig.java        ← Security settings
├── security/
│   ├── JwtUtil.java               ← Create & verify JWT tokens
│   └── JwtFilter.java             ← Auth middleware (filter)
├── model/
│   ├── User.java                  ← User data class
│   ├── ProduceItem.java           ← Produce listing data
│   └── DiagnosisEntry.java        ← Diagnosis record data
├── service/
│   ├── JsonFileService.java       ← Read/write JSON files
│   ├── UserService.java           ← User signup/login logic
│   ├── ProduceService.java        ← Produce CRUD logic
│   ├── DiagnosisService.java      ← Diagnosis CRUD logic
│   ├── GroqAiService.java         ← Calls Groq AI API
│   └── WeatherService.java        ← Calls OpenWeatherMap API
└── controller/
    ├── AuthController.java        ← /auth endpoints
    ├── ProduceController.java     ← /produce endpoints
    ├── DiagnosisController.java   ← /diagnoses endpoints
    ├── HealthController.java      ← /health endpoint
    ├── WeatherController.java     ← /weather endpoint
    ├── SoilController.java        ← /soil/analyze
    ├── YieldController.java       ← /yield/predict
    ├── AdvisoryController.java    ← /advisory
    ├── MarketController.java      ← /market
    ├── TasksController.java       ← /tasks
    ├── ImageController.java       ← /image/analyze
    └── GeminiController.java      ← /gemini (AI proxy)
```

## 🚀 How to Run

### Prerequisites
- **Java 17+** installed ([Download](https://adoptium.net/))
- That's it! No database needed.

### Run the Server

```bash
# Windows
mvnw.cmd spring-boot:run

# Mac/Linux
./mvnw spring-boot:run
```

The server starts at: **http://localhost:3000**

### Build a JAR

```bash
mvnw.cmd clean package -DskipTests
java -jar target/farmsense-backend-1.0.0.jar
```

## ⚙️ Configuration

Edit `src/main/resources/application.properties`:

| Property | Description |
|---|---|
| `server.port` | Server port (default: 3000) |
| `groq.api.key` | Groq API key ([free](https://console.groq.com/keys)) |
| `openweather.api.key` | OpenWeatherMap key ([free](https://openweathermap.org/api)) |
| `jwt.secret` | Secret key for JWT tokens |

## 📡 API Endpoints

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/signup` | ❌ | Register new user |
| POST | `/auth/login` | ❌ | Login |
| GET | `/auth/me` | ✅ | Get current user |
| GET | `/auth/status` | ❌ | Auth system status |
| POST | `/auth/change-password` | ✅ | Change password |
| GET | `/produce` | ✅ | List user's produce |
| POST | `/produce` | ✅ | Add produce |
| DELETE | `/produce/{id}` | ✅ | Delete produce |
| GET | `/diagnoses` | ✅ | List diagnoses |
| POST | `/diagnoses` | ✅ | Save diagnosis |
| DELETE | `/diagnoses/{id}` | ✅ | Delete diagnosis |
| GET | `/health` | ❌ | Health check |
| GET | `/weather` | ❌ | Weather data |
| POST | `/soil/analyze` | ❌ | AI soil analysis |
| POST | `/yield/predict` | ❌ | AI yield prediction |
| POST | `/advisory` | ❌ | AI farming advice |
| POST | `/market` | ❌ | AI market insights |
| POST | `/tasks` | ❌ | AI task calendar |
| POST | `/image/analyze` | ❌ | AI image diagnosis |
| POST | `/gemini` | ❌ | AI proxy |

## 🔑 Key Spring Boot Concepts Used

| Concept | What it does |
|---|---|
| `@SpringBootApplication` | Starts the app, scans for components |
| `@RestController` | Marks a class as a REST API handler |
| `@Service` | Marks a class as business logic |
| `@Component` | Generic Spring-managed class |
| `@RequestMapping` | Sets the base URL path |
| `@GetMapping` / `@PostMapping` | Handles GET/POST requests |
| `@RequestBody` | Parses JSON request body |
| `@PathVariable` | Reads URL path variables |
| `@RequestParam` | Reads query parameters |
| `@Value` | Reads config from properties file |
| `@Bean` | Creates a Spring-managed object |
| `@Autowired` / Constructor Injection | Dependency injection |
