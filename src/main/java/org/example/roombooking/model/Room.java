package org.example.roombooking.model;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonRepresentation;
import org.bson.BsonType;
import org.example.roombooking.records.RoomRequest;

/**
 * Room entity representing a bookable room with capacity
 */
public class Room {
    @BsonId
    @BsonRepresentation(BsonType.OBJECT_ID)
    private String id;
    private String name;
    private int capacity;

    public Room() {}

    public Room(RoomRequest req) {
        this.name = req.name();
        this.capacity = req.capacity();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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
}
