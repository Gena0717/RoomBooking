package org.example.roombooking.records;


public record BookingRequest(String roomId, String date, Byte start, Byte end, String username) {

}