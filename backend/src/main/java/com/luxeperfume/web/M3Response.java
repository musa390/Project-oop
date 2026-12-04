package com.luxeperfume.web;
import java.time.Instant;
import java.util.List;
/** Same JSON shape as the API contract. Swap for Member 2's common ApiResponse once that class exists. */
public record M3Response<T>(boolean success, String message, T data, String code, List<String> errors, Instant timestamp) {
    public static <T> M3Response<T> ok(String message, T data) { return new M3Response<>(true, message, data, null, null, Instant.now()); }
    public static M3Response<Void> error(String code, String message) { return new M3Response<>(false, message, null, code, List.of(), Instant.now()); }
}
