package com.retailer.rewards.exception;

/**
 * Thrown when an attempt is made to create a resource that already exists
 * (e.g. a customer with a duplicate name).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
