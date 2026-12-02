package com.dxand3r.e_commerce.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;


public record CreateProductRequest(@NotBlank String category, 
                                   @NotBlank String name, 
                                   @NotBlank String description,
                                   @NotNull @Positive BigDecimal price, 
                                   @NotNull @PositiveOrZero Integer quantity)
                                   {}