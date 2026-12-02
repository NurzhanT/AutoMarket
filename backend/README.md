# AutoMarket — Java Spring Boot + MongoDB

Backend for a marketplace of new and used cars. Built for Assignment #6.

## Requirements
- Java 21
- Maven 3.9+
- MongoDB Community Server or MongoDB Atlas

## Run
1. Start MongoDB locally (`mongodb://localhost:27017`) or create an Atlas database.
2. Open this folder in IntelliJ IDEA.
3. Run `mvn spring-boot:run` from the project root, or run `AutoMarketApplication`.
4. Open Swagger UI: http://localhost:8080/swagger-ui/index.html

Environment variables:
- `MONGODB_URI` — MongoDB connection string (default: mongodb://localhost:27017/automarket)
- `JWT_SECRET` — secret key for JWT (use a private random value outside a classroom demo)

## API overview

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | /api/auth/register | Register user | No |
| POST | /api/auth/login | Login and receive JWT | No |
| GET | /api/auth/me | Current user profile | Yes |
| GET | /api/cars | List/search/filter cars | No |
| GET | /api/cars/{id} | Get car details | No |
| POST | /api/cars | Create car listing | Yes |
| PUT | /api/cars/{id} | Update listing | Yes |
| DELETE | /api/cars/{id} | Delete listing | Yes |
| POST | /api/interactions | Record VIEW or FAVORITE | Yes |
| GET | /api/interactions/history | User interaction history | Yes |
| DELETE | /api/interactions/favorites/{carId} | Remove favorite | Yes |
| GET | /api/recommendations | Get personalized car recommendations | Yes |

## Example requests

Register:
```json
POST /api/auth/register
{"name":"Demo User","email":"demo@example.com","password":"password123"}
```

Login:
```json
POST /api/auth/login
{"email":"demo@example.com","password":"password123"}
```
Use the returned token in the Authorization header:
`Authorization: Bearer <token>`

Create car:
```json
POST /api/cars
{
  "brand":"Honda","model":"Civic","year":2022,"mileage":25000,
  "fuelType":"Petrol","transmission":"Automatic","bodyType":"Sedan",
  "condition":"USED","price":12500000,"currency":"KZT",
  "description":"Clean car, service history available","location":"Astana",
  "imageUrls":[]
}
```

Search examples:
- `/api/cars?brand=Toyota`
- `/api/cars?condition=USED&minPrice=10000000&maxPrice=20000000`
- `/api/cars?q=Camry&minYear=2020`

Record a favorite:
```json
POST /api/interactions
{"carId":"<car-id-from-catalog>","type":"FAVORITE"}
```

## Data model
- `users`: account data, BCrypt password hash, optional preferred brands.
- `cars`: vehicle specifications, condition (NEW/USED), price and image URL list.
- `interactions`: user-to-car events (VIEW/FAVORITE), timestamp.

Indexes:
- unique index on `users.email`
- compound index on `cars(condition, brand, price)`
- compound index on `interactions(userId, carId, type)`

## Recommendation approach
A lightweight content-based baseline. The service identifies brands from the user's preferred brands and recent interactions, excludes cars already interacted with, then ranks matching brands first. This is a transparent demonstration algorithm, not a trained deep-learning model.

## Notes
- Public catalog endpoints are intentionally available without login.
- Listing management is authenticated; this classroom MVP does not implement admin roles or seller ownership.
- Demo data is inserted automatically when the `cars` collection is empty.
- For production, add role-based authorization, pagination, stricter validation, rate limiting, and external image storage.
