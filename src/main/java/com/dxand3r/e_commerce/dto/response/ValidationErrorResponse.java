package com.dxand3r.e_commerce.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(int status, 
                                      String error, 
                                      String message, 
                                      Instant timestamp,
                                      Map<String,List<String>> validationErrors)
                                      {}
