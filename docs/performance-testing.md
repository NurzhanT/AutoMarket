# Performance testing and optimization

## Objective
Measure response time and throughput for the catalogue and personalized recommendation endpoints under increasing request concurrency. Run the same workload before and after each optimization; do not compare runs made with different data volumes or machine conditions.

## Test procedure
1. Start MongoDB and the Spring Boot backend.
2. Register a demo user and obtain a JWT from `POST /api/auth/login`.
3. Populate the database with representative cars and interactions. Keep the dataset size and interaction distribution recorded.
4. Run the benchmark from the repository root:
   `python scripts/benchmark.py --path /api/cars --requests 100 --concurrency 5`
5. For recommendations, pass a current token:
   `python scripts/benchmark.py --path /api/recommendations --token YOUR_JWT --requests 100 --concurrency 5`
6. Repeat with concurrency 10 and 20. Run each scenario at least three times and report the median run.
7. Inspect MongoDB indexes in Compass or with `db.interactions.getIndexes()` and `db.cars.getIndexes()`.
8. Compare p50, p95, throughput and HTTP error counts before/after an optimization.

## Implemented optimizations
- Compound indexes support user interaction history, car-to-user collaborative lookups, and catalogue filtering.
- Caffeine caches recommendation results for up to 60 seconds (maximum 2,000 user keys).
- Interaction writes evict the affected user's cached recommendations.
- Recommendation computation fetches interactions for candidate neighbours in batched repository calls rather than querying once per neighbour.

## Results table
Fill this table with measurements from your own machine. The repository intentionally contains no fabricated performance results.

| Dataset (cars / interactions) | Endpoint | Concurrency | Requests | Mean (ms) | p50 (ms) | p95 (ms) | Throughput (req/s) | Errors |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| To be measured | `/api/cars` | 5 | 100 | — | — | — | — | — |
| To be measured | `/api/recommendations` | 5 | 100 | — | — | — | — | — |

## Interpretation
Explain whether the p95 latency and throughput change as concurrency and data volume grow. Mention machine specifications, MongoDB deployment (local/Atlas), dataset size, cache warm/cold state, and any errors. A cache hit and cache miss should be measured separately if the report discusses caching benefits.
