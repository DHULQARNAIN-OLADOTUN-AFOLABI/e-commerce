package com.dxand3r.e_commerce.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record PatchProductRequest(@Pattern(regexp = ".*\\S.*") String category, 
                                  @Pattern(regexp = ".*\\S.*") String name, 
                                  @Pattern(regexp = ".*\\S.*") String description,
                                  @Positive BigDecimal price, 
                                  @PositiveOrZero Integer quantity)
                                  {}
