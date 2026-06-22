package com.retailer.rewards.exception;

/**
 * Thrown when a supplied date range is invalid, e.g. start date is after
 * end date.
 */
public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException(String message) {
        super(message);
    }
}
