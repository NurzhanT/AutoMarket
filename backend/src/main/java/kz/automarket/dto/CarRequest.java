package kz.automarket.dto;
import jakarta.validation.constraints.*;
import kz.automarket.model.CarCondition;
import java.util.List;
public record CarRequest(@NotBlank String brand, @NotBlank String model, @Min(1950) @Max(2035) int year,
 @Min(0) int mileage, String fuelType, String transmission, String bodyType,
 @NotNull CarCondition condition, @Positive double price, String currency,
 String description, String location, List<String> imageUrls) {}
