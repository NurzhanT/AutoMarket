package kz.automarket.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kz.automarket.model.InteractionType;
public record InteractionRequest(@NotBlank String carId, @NotNull InteractionType type) {}
