package com.luxeperfume.web;

import com.luxeperfume.application.common.*;
import com.luxeperfume.domain.coupon.CouponException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** If Member 2 already has a global @RestControllerAdvice, merge these mappings into it instead. */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    @ExceptionHandler(BusinessException.class)
    ResponseEntity<M3Response<Void>> business(BusinessException e) {
        HttpStatus s = switch (e.code()) {
            case ORDER_NOT_FOUND, VARIANT_NOT_FOUND, INVENTORY_NOT_FOUND, COUPON_UNKNOWN -> HttpStatus.NOT_FOUND;
            case INSUFFICIENT_STOCK, INVALID_TRANSITION -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(s).body(M3Response.error(e.code().name(), e.getMessage()));
    }
    @ExceptionHandler(CouponException.class)
    ResponseEntity<M3Response<Void>> coupon(CouponException e) {
        return ResponseEntity.unprocessableEntity().body(M3Response.error("COUPON_" + e.reason().name(), e.getMessage()));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<M3Response<Void>> unexpected(Exception e) {
        log.error("Unhandled API exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(M3Response.error("INTERNAL_ERROR", "An unexpected error occurred"));
    }
}
