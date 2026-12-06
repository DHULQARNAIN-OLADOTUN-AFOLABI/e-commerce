package com.dxand3r.e_commerce.dto.request;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BatchProductUpdateRequest(@Positive @NotNull Long id,
                                          @NotNull Integer quantity
                                        ){}
