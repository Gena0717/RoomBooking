package org.example.roombooking.model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private int id;
    private String name;
    private int capacity;
    private List<Booking> bookingList;

    public Room() {}

    public Room(int id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        bookingList = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity (int capacity) {
        this.capacity = capacity;
    }

    public List<Booking> getBookingList() {
        return bookingList;
    }

    public void addBooking(Booking booking) {
        bookingList.add(booking);
    }
}
