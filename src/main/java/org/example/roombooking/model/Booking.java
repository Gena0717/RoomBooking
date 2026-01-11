package org.example.roombooking.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonRepresentation;
import org.bson.BsonType;
import org.example.roombooking.records.BookingRequest;

import java.time.LocalDate;

/**
 * Booking entity representing a room reservation with time slot
 */
public class Booking {
    @BsonId
    @BsonRepresentation(BsonType.OBJECT_ID)
    private String id;
    private String room_id;
    private LocalDate date;
    private Byte start;
    private Byte end;
    private String username;

    public Booking() {}

    public Booking(BookingRequest req) {
        this.room_id = req.roomId();
        this.username = req.username();
        this.date = LocalDate.parse(req.date());
        this.start = req.start();
        this.end = req.end();
    }

    public int getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoom_id() {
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
