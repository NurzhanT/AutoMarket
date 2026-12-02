# Final Project report — suggested structure

1. **Project title and objectives** — AutoMarket, marketplace scope and project goals.
2. **Continuation of Assignment #6** — unchanged domain, MongoDB database and core collections.
3. **System architecture** — React client, Spring Boot REST API, JWT security and MongoDB.
4. **Data model** — users, cars and interactions; explain each compound index.
5. **Collaborative-filtering method** — implicit feedback weights, user similarity, candidate scoring, top-N ranking and cold-start fallback. Include a small worked example using actual test accounts and interaction records.
6. **Frontend implementation** — authentication, catalogue, search, favourites, history and recommendations.
7. **API implementation and integration** — screenshots of Swagger and the React application.
8. **Performance methodology** — machine specifications, MongoDB setup, dataset sizes, concurrency, number of requests, repetitions and cache warm/cold state.
9. **Performance results** — insert measured CSV values, tables and charts; compare baseline and optimized runs.
10. **Optimization discussion** — indexes, batched neighbour retrieval and Caffeine cache; discuss trade-offs and cache invalidation.
11. **Limitations and future work** — implicit feedback quality, sparse data/cold start, image hosting, pagination and deployment hardening.
12. **Conclusion**
13. **References**

## Evidence checklist
- [ ] Registration and login in React
- [ ] Catalogue search and filtering
- [ ] MongoDB users/cars/interactions documents
- [ ] Two or more users with overlapping interaction histories
- [ ] Recommendation response showing score and explanation
- [ ] Recommendations page in React
- [ ] MongoDB indexes
- [ ] Benchmark measurements at multiple data sizes
- [ ] Before/after optimization comparison

Do not mark test cases as passed or insert performance values until they have been run on the target machine.
