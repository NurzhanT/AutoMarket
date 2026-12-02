package kz.automarket.dto;
import kz.automarket.model.Car;
public record RecommendationItem(Car car, double score, String reason) {}
