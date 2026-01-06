package org.example.roombooking.rest;


public record BookingRequest(Integer roomId, String date, Byte start, Byte end, String username) {

}