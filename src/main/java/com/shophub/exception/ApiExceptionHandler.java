package com.shophub.exception;

import com.shophub.model.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleRequest(ApiRequestException exception) {
        return ResponseEntity.status(exception.getStatus())
                .body(ApiResponse.error(exception.getCode(), exception.getMessage()));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleProductNotFound(ProductNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("error.PRODUCT.notFound", exception.getMessage()));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String description = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> (error.getField().equals("stockWhole") ? "stock" : error.getField())
                        + ": " + error.getDefaultMessage())
                .distinct().sorted().collect(Collectors.joining("; "));
        return createResponseEntity(ApiResponse.error("error.VALIDATION.invalidInput", description),
                headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            LOGGER.error("Spring MVC request failed", exception);
        }
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String description = status.is5xxServerError() || knownStatus == null
                ? "Không thể xử lý yêu cầu." : knownStatus.getReasonPhrase();
        return super.handleExceptionInternal(exception,
                ApiResponse.error("error.HTTP." + status.value(), description), headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
        LOGGER.error("Unhandled API error", exception);
        return ResponseEntity.internalServerError()
                .body(ApiResponse.error("error.SYSTEM.internal", "Không thể xử lý yêu cầu."));
    }
}
