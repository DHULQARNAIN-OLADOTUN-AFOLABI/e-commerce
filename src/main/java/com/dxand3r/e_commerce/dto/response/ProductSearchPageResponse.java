package com.dxand3r.e_commerce.dto.response;

import java.util.List;

import com.dxand3r.e_commerce.model.Product;

public record ProductSearchPageResponse(List<Product> matchedProductOnPage,
                                        int page,
                                        int numberOfElementsOnPage,
                                        Long totalMatchedElements,
                                        Integer totalPages,
                                        Boolean hasNextPage,
                                        Boolean hasPreviousPage,
                                        Boolean firstPage,
                                        Boolean lastPage){}
