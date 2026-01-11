package org.example.roombooking;

import org.example.roombooking.rest.RestHandler;

/**
 * Application entry point for the Room Booking API
 */
public class Main {
    /**
     * Starts the REST API server
     */
    public static void main(String[] args) {
        RestHandler restHandler = new RestHandler();
    }
}