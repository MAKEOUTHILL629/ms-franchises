package co.com.pragma.api.common;

import reactor.core.publisher.Mono;

public class ValidationUtils {

    public static Mono<Void> validateFranchiseName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise name is required"));
        }
        if (name.length() > 50) {
            return Mono.error(new IllegalArgumentException("Franchise name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    public static Mono<Void> validateBranchName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch name is required"));
        }
        if (name.length() > 50) {
            return Mono.error(new IllegalArgumentException("Branch name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    public static Mono<Void> validateProductName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product name is required"));
        }
        if (name.length() > 50) {
            return Mono.error(new IllegalArgumentException("Product name cannot exceed 50 characters"));
        }
        return Mono.empty();
    }

    public static Mono<Void> validateStock(Integer stock) {
        if (stock == null || stock < 0) {
            return Mono.error(new IllegalArgumentException("Stock must be a non-negative number"));
        }
        return Mono.empty();
    }
}