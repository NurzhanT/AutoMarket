# Demonstration scenario for the instructor

## Prepare collaborative-filtering evidence
The recommender needs multiple users with overlapping interactions. Use the synthetic-data script for a larger test set, or create a small controlled example manually:

1. Register User A and User B.
2. Sign in as User A and record a `VIEW` or `FAVORITE` interaction with Car 1.
3. Sign in as User B and interact with Car 1 and Car 2.
4. Sign in as User A and request `GET /api/recommendations`.
5. Car 1 should be excluded because User A already interacted with it; Car 2 can be recommended because a similar user interacted with it.
6. Repeat with a different overlap pattern and capture the recommendation response.

Use actual car IDs returned by `GET /api/cars`. Do not copy sample IDs from an old report or another database.

## Suggested screenshots
1. React login/registration screen.
2. Car catalogue and search/filter controls.
3. MongoDB Compass collections (`users`, `cars`, `interactions`).
4. Two users' overlapping interaction records in MongoDB Compass.
5. Personalized recommendations page in React.
6. Swagger `GET /api/recommendations` response with `car`, `score`, and `reason`.
7. MongoDB index list for `cars` and `interactions`.
8. Benchmark CSV results / terminal output for `/api/cars` and `/api/recommendations`.

Hide JWT tokens and personal data in screenshots.
