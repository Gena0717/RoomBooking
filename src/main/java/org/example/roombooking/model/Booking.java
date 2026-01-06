package org.example.roombooking.model;

import org.example.roombooking.rest.BookingRequest;

import java.time.LocalDate;

public class Booking {
    private int id;
    private Room room;
    private int room_id;
    private LocalDate date;
    private Byte start;
    private Byte end;
    private String username;

    public Booking(Room room, LocalDate date, Byte start, Byte end) {
        this.room = room;
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public Booking(BookingRequest req, Room room) {
        this.room_id = req.roomId();
        this.username = req.username();
        this.date = LocalDate.parse(req.date());
        this.start = req.start();
        this.end = req.end();
        this.room = room;
    }

    public int getId() {
        return id;
    }

    public void setId() {
        this.id = id;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public int getRoom_id() {
        return room_id;
    }

    public void setRoom_id(int room_id) {
        room.setId(room_id);
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Byte getStart() {
        return start;
    }

    public void setStart(Byte start) {
        this.start = start;
    }

    public Byte getEnd() {
        return end;
    }

    public void setEnd(Byte end) {
        this.end = end;
    }
}
