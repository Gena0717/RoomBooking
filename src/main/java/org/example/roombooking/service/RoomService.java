package org.example.roombooking.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.NotFoundResponse;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.example.roombooking.db.MongoDB;
import org.example.roombooking.model.Room;
import org.example.roombooking.rest.RoomRequest;

import java.util.ArrayList;
import java.util.List;

public class RoomService {

    private final MongoCollection<Room> collection;

    public RoomService() {
        MongoDB db = MongoDB.getInstance();
        this.collection = db.getRoomCollection();
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        collection.find().into(rooms);
        return rooms;
    }

    public Room getRoomById(String id){
        if (!ObjectId.isValid(id)) {
            throw new BadRequestResponse("Invalid room id");
        }

        Room room = collection
                .find(Filters.eq("_id", new ObjectId(id)))
                .first();

        if (room == null) {
            throw new NotFoundResponse();
        }
        return room;
    }

    public Room createRoomAndAddRoom(RoomRequest req) {
        if (roomExists(req)) {
            throw new ConflictResponse("Room already exists!");
        }
        Room room = new Room(req);
        collection.insertOne(room);
        return room;
    }

    public boolean roomExists(RoomRequest req) {
        Bson filter = Filters.eq("name", req.name());
        return collection.find(filter).first() != null;
    }
}
