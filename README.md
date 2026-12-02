# AutoMarket — Final Project

AutoMarket is a full-stack used/new car marketplace built as a continuation of Assignment #6.

## Stack
- Backend: Java 21, Spring Boot 3.5.6, Spring Web, Spring Security, JWT, Spring Data MongoDB
- Database: MongoDB
- Frontend: React + Vite
- API documentation: Swagger UI / OpenAPI
- Recommendation engine: user-based collaborative filtering over implicit interaction events
- Optimization: MongoDB compound indexes and Caffeine recommendation cache

## Project structure
```text
AutoMarket_Final/
├── backend/                 # Spring Boot REST API
├── frontend/                # React + Vite web client
├── scripts/
│   └── benchmark.py         # HTTP load/latency benchmark (Python standard library)
└── docs/
    └── performance-testing.md
```

## Requirements
- JDK 21
- Maven 3.9+
- MongoDB Community Server or MongoDB Atlas
- Node.js 20.19+ (Node 24 is suitable) and npm
- Python 3.9+ only for the benchmark script

## Run locally

### 1. Start MongoDB
Use local MongoDB at `mongodb://localhost:27017` or provide an Atlas connection string.
Default database: `automarket`.

### 2. Start the backend
Open a terminal in `backend/`:
```bash
mvn spring-boot:run
```
Backend: `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui/index.html`

The backend seeds six demonstration cars only when the `cars` collection is empty.

Optional environment variables:
- `MONGODB_URI` — MongoDB connection URI. Default: `mongodb://localhost:27017/automarket`
- `JWT_SECRET` — private JWT signing secret (at least 32 bytes). The default is for local classroom development only.

### 3. Start the frontend
Open a second terminal in `frontend/`:
```bash
npm install
npm run dev
```
Frontend: `http://localhost:5173`

The Vite client calls the backend at `http://localhost:8080/api`. To change it, create `frontend/.env`:
```env
VITE_API_URL=http://localhost:8080/api
```
Keep both terminals running while using the application.

## Main user flow
1. Register a user or sign in.
2. Browse the car catalogue and search by make/model or filter by brand and condition.
3. Open a car card. An authenticated view is recorded as a `VIEW` interaction.
4. Add cars to favorites. This records a `FAVORITE` interaction.
5. Open **For you** to receive recommendations generated from the interaction histories of similar users.
6. Open **Favorites** and **Recently viewed** to review personal activity.

The recommendation algorithm needs interaction data from more than one account to produce collaborative matches. With no similar users or insufficient interaction data, the API uses a documented cold-start fallback (preferred brands, then newest listings). For a convincing demo, register at least two or three test accounts and create overlapping but not identical car interactions.

## API overview
| Method | Endpoint | Authentication | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register and receive JWT |
| POST | `/api/auth/login` | Public | Login and receive JWT |
| GET | `/api/auth/me` | Bearer JWT | Current profile |
| GET | `/api/cars` | Public | List/search/filter cars |
| GET | `/api/cars/{id}` | Public | Get car details |
| POST | `/api/cars` | Bearer JWT | Create a listing |
| PUT | `/api/cars/{id}` | Bearer JWT | Update a listing |
| DELETE | `/api/cars/{id}` | Bearer JWT | Delete a listing |
| POST | `/api/interactions` | Bearer JWT | Record `VIEW` or `FAVORITE` |
| GET | `/api/interactions/history` | Bearer JWT | Current user's interaction history |
| DELETE | `/api/interactions/favorites/{carId}` | Bearer JWT | Remove favorite |
| GET | `/api/recommendations` | Bearer JWT | Personalized recommendations |

Swagger declares the `bearerAuth` security scheme. Use the Authorize button and paste the token returned by login (without manually adding the word `Bearer` if Swagger's HTTP Bearer dialog is used).

## Collaborative filtering design
The recommendation service implements a user-based collaborative-filtering baseline using implicit feedback:
- `VIEW` has weight 1.
- `FAVORITE` has weight 3.
- The current user's interacted car IDs form the preference profile.
- Other users who interacted with one or more of those cars become candidate neighbours.
- Neighbour similarity is calculated using a cosine-style weighted overlap.
- Candidate cars are scored using neighbour similarity multiplied by the event weight.
- Cars already interacted with by the current user are excluded.
- The top 10 candidates are returned with a score and human-readable reason.

This is a classical neighbourhood baseline, not a deep-learning model. Its quality depends on interaction density and diversity. A cold-start fallback is used for users without sufficient collaborative data.

## Data model
- `users`: name, unique email, BCrypt password hash, preferred brands, creation time.
- `cars`: make/model, year, mileage, fuel, transmission, body type, condition, price, location, description and image URL list.
- `interactions`: user ID, car ID, event type (`VIEW` / `FAVORITE`) and timestamp.

## Performance and optimization
Implemented:
- Catalogue compound index on `(condition, brand, price)`.
- Interaction compound indexes for `(userId, carId, type)`, `(carId, userId, type)` and `(userId, createdAt)`.
- Caffeine cache for recommendation results (60-second expiry, maximum 2,000 keys).
- Recommendation cache eviction when the current user records or removes an interaction.
- Batched neighbour interaction retrieval to avoid one database request per neighbour.

For a larger synthetic dataset in a disposable/local database, register a fresh benchmark dataset and generate cars/users/interactions:
```bash
python scripts/generate_dataset.py --cars 500 --users 30 --events 3000
```
The script creates unique demo accounts on each run. Use a clean test database if you want repeatable dataset sizes; it does not delete existing data.

Run the benchmark from the repository root after starting the backend:
```bash
python scripts/benchmark.py --path /api/cars --requests 100 --concurrency 5
python scripts/benchmark.py --path /api/recommendations --token YOUR_JWT --requests 100 --concurrency 5
```
The script appends measurements to `benchmark-results.csv` in the current directory. Repeat at multiple concurrency levels and dataset sizes. Record actual results in `docs/performance-testing.md`; do not use invented values. A benchmark with the recommendation cache should include cold-cache and warm-cache runs.

## Important scope notes
- This is an academic MVP. It does not implement payments, seller ownership/roles, image upload/storage, or production-grade moderation.
- The UI uses a generic car illustration; listing image URLs are stored by the backend but are not currently rendered as uploaded images.
- CORS is configured for the local Vite origin `http://localhost:5173`.
- JWT development secret is not suitable for deployment.
- Performance measurements depend on the local machine, MongoDB setup, data volume and cache state. Fill the report with measurements from your environment.

## Final Project deliverables checklist
- [x] Same topic, database and data model as Assignment #6
- [x] Collaborative-filtering recommendation baseline
- [x] Personalized recommendations API
- [x] Web user interface
- [x] Index and caching optimizations in code
- [x] Repeatable performance benchmark script
- [ ] Run the application and capture real screenshots
- [ ] Execute performance tests on at least two dataset sizes and record actual results
- [ ] Prepare final presentation and complete report with real results
  Git practice: my first update.
- Feature branch: favorites functionality.
- Main branch: update project documentation.
- Feature branch: car search.
- Feature branch: car price filter.

