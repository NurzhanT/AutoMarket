package kz.automarket.service;

import kz.automarket.dto.RecommendationItem;
import kz.automarket.model.*;
import kz.automarket.repository.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {
 private final UserRepository users;
 private final InteractionRepository interactions;
 private final CarRepository cars;
 public RecommendationService(UserRepository u, InteractionRepository i, CarRepository c) {
  users=u; interactions=i; cars=c;
 }

 @Cacheable(cacheNames="recommendations", key="#email")
 public List<RecommendationItem> recommend(String email) {
  User user=users.findByEmail(email).orElseThrow();
  List<Interaction> own=interactions.findByUserIdOrderByCreatedAtDesc(user.getId());
  LinkedHashMap<String,Double> seedWeights=new LinkedHashMap<>();
  for (Interaction event: own) {
   double weight=event.getType()==InteractionType.FAVORITE ? 3.0 : 1.0;
   seedWeights.merge(event.getCarId(), weight, Math::max);
  }
  Set<String> excluded=new HashSet<>(seedWeights.keySet());

  // Cold-start fallback: use preferred brands, then newest catalogue entries.
  if (seedWeights.isEmpty()) {
   List<Car> fallback=cars.findAll().stream()
    .filter(c -> user.getPreferredBrands()!=null && user.getPreferredBrands().contains(c.getBrand()))
    .limit(10).toList();
   if (fallback.isEmpty()) fallback=cars.findAll().stream()
    .sorted(Comparator.comparing(Car::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
    .limit(10).toList();
   return fallback.stream().map(c -> new RecommendationItem(c, 0.0,
     "Cold-start fallback: preferred brand or newest listing")).toList();
  }

  List<String> seedIds=new ArrayList<>(seedWeights.keySet());
  List<Interaction> coEvents=interactions.findByCarIdIn(seedIds);
  Map<String,Set<String>> userSeedItems=new HashMap<>();
  for (Interaction event: coEvents) {
   if (!event.getUserId().equals(user.getId())) {
    userSeedItems.computeIfAbsent(event.getUserId(), k -> new HashSet<>()).add(event.getCarId());
   }
  }
  List<String> neighborIds=new ArrayList<>(userSeedItems.keySet());
  List<Interaction> allNeighborEvents=neighborIds.isEmpty()?List.of():interactions.findByUserIdIn(neighborIds);
  Map<String,Set<String>> allItemsByNeighbor=new HashMap<>();
  for(Interaction event:allNeighborEvents) allItemsByNeighbor.computeIfAbsent(event.getUserId(),k->new HashSet<>()).add(event.getCarId());
  Map<String,Double> neighborSimilarity=new HashMap<>();
  userSeedItems.forEach((neighborId, sharedItems) -> {
   double dot=sharedItems.stream().mapToDouble(id -> seedWeights.getOrDefault(id,0.0)).sum();
   double denominator=Math.sqrt(seedWeights.values().stream().mapToDouble(v->v*v).sum())
     * Math.sqrt(Math.max(1, allItemsByNeighbor.getOrDefault(neighborId,Set.of()).size()));
   if (denominator>0) neighborSimilarity.put(neighborId,dot/denominator);
  });
  if (neighborSimilarity.isEmpty()) return fallbackFromBrands(user, excluded);

  List<Interaction> neighborEvents=allNeighborEvents.stream()
    .filter(event -> !excluded.contains(event.getCarId())).toList();
  Map<String,Double> scores=new HashMap<>();
  Map<String,Integer> support=new HashMap<>();
  for (Interaction event: neighborEvents) {
   double eventWeight=event.getType()==InteractionType.FAVORITE ? 3.0 : 1.0;
   scores.merge(event.getCarId(), neighborSimilarity.getOrDefault(event.getUserId(),0.0)*eventWeight, Double::sum);
   support.merge(event.getCarId(),1,Integer::sum);
  }
  List<String> rankedIds=scores.entrySet().stream()
   .sorted(Map.Entry.<String,Double>comparingByValue().reversed())
   .limit(10).map(Map.Entry::getKey).toList();
  Map<String,Car> byId=cars.findAllById(rankedIds).stream().collect(Collectors.toMap(Car::getId,c->c));
  List<RecommendationItem> result=new ArrayList<>();
  for(String id:rankedIds) {
   Car car=byId.get(id);
   if(car!=null) result.add(new RecommendationItem(car, round(scores.get(id)),
     "Collaborative filtering: similar users interacted with this car ("+support.get(id)+" events)"));
  }
  return result.isEmpty()?fallbackFromBrands(user,excluded):result;
 }

 private List<RecommendationItem> fallbackFromBrands(User user, Set<String> excluded) {
  return cars.findAll().stream().filter(c->!excluded.contains(c.getId()))
   .sorted(Comparator.comparingInt((Car c)->user.getPreferredBrands()!=null && user.getPreferredBrands().contains(c.getBrand())?1:0).reversed()
    .thenComparing(Car::getCreatedAt,Comparator.nullsLast(Comparator.reverseOrder())))
   .limit(10).map(c->new RecommendationItem(c,0.0,"Fallback: preferred brand or newest listing")).toList();
 }
 private double round(double value){return Math.round(value*10000.0)/10000.0;}
}
