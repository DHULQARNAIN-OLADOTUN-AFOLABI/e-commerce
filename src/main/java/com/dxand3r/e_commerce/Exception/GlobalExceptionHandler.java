package com.dxand3r.e_commerce.exception;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.dxand3r.e_commerce.dto.response.ErrorResponse;
import com.dxand3r.e_commerce.dto.response.ValidationErrorResponse;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity <ErrorResponse> productNotFoundHandler(ProductNotFoundException exception){
        logger.info("Product Not Found: {} ", exception.getMessage());
        return ResponseEntity
               .status(HttpStatus.NOT_FOUND)
               .body(new ErrorResponse (HttpStatus.NOT_FOUND.value(),
                                        HttpStatus.NOT_FOUND.getReasonPhrase(), 
                                        exception.getMessage(), 
                                        Instant.now())
                                        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity <ValidationErrorResponse> validationErrorHandler(MethodArgumentNotValidException exception){
        logger.warn(exception.getMessage());
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
        Map<String,List<String>> validationErrors = new HashMap<>();
        for(FieldError fieldError : fieldErrors){
            validationErrors.computeIfAbsent(fieldError.getField(), key -> new ArrayList<>()).add(fieldError.getDefaultMessage());
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                                  HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                                  "One or more Input is Invalid",
                                                  Instant.now(),
                                                  validationErrors)
                                                  );
    }

    @ExceptionHandler(ProductCreationFailedException.class)
    public ResponseEntity<ErrorResponse> productCreationFailedHandler(ProductCreationFailedException exception){
        logger.error(exception.getMessage(), exception);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                        exception.getMessage(), 
                                        Instant.now())
                                        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> httpMessageNotReadableHandler(HttpMessageNotReadableException exception){
        logger.warn(exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                        "Request body contains Invalid or unreadable data",
                                        Instant.now())
                                        ); 
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> illegalArguementExceptionHandler(IllegalArgumentException exception){
        logger.error(exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
                                                     HttpStatus.BAD_REQUEST.getReasonPhrase(),
                                                     exception.getMessage(),
                                                     Instant.now())
                                                     );  
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> methodArgumentTypeMismatchExceptionHandler(MethodArgumentTypeMismatchException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                                     HttpStatus.BAD_REQUEST.getReasonPhrase(), 
                                                     "Invalid URL PathVariable or Endpoint", 
                                                     Instant.now())
                             );
    }

    @ExceptionHandler(EmptySearchParameterException.class)
    public ResponseEntity<ErrorResponse> emptySearchResponseExceptionHandler(EmptySearchParameterException exception){
         return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                                     HttpStatus.BAD_REQUEST.getReasonPhrase(), 
                                                     exception.getMessage(), 
                                                     Instant.now())
                             );
    }

    @ExceptionHandler(ProductQuantityException.class)
    public ResponseEntity<ErrorResponse> productQuantityExceptionHandler(ProductQuantityException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                                     HttpStatus.BAD_REQUEST.getReasonPhrase(), 
                                                     exception.getMessage(),
                                                     Instant.now())
                                  );
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handlerMethodValidtionExceptionHandler(HandlerMethodValidationException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                                     HttpStatus.BAD_REQUEST.getReasonPhrase(), 
                                                     "One or more input is invalid",
                                                     Instant.now())
                                  );
    }

    

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> generalExceptionHandler(Exception exception){
        logger.error(exception.getMessage(), exception);
        return ResponseEntity
               .status(HttpStatus.INTERNAL_SERVER_ERROR)
               .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                       HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                       "An Unexpected Error has Occured",
                                       Instant.now())
                                        );
    }
}
