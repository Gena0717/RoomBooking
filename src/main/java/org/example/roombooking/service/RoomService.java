package org.example.roombooking.service;

import io.javalin.http.NotFoundResponse;
import org.example.roombooking.model.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class RoomService {

    private List<Room> roomList;

    public RoomService(){
        this.roomList = new ArrayList<>();
        this.roomList.addAll(List.of(
                new Room(1, "Room 1", 4),
                new Room(2,"Room 2", 6)
        ));
    }

    public List<Room> getAllRooms() {
        return roomList;
    }

    public Room getRoomById(int id){
        Optional<Room> foundRoom = roomList.stream().filter(room -> {
            return Objects.equals(id, room.getId());
        }).findFirst();
        return foundRoom.orElseThrow(NotFoundResponse::new);

    }
}
