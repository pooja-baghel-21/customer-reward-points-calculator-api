package com.retailer.rewards.exception;

/**
 * Thrown when a requested resource (e.g. customer or transaction) cannot be
 * found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
